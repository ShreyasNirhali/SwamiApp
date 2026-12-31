package com.example.utils

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import androidx.lifecycle.AndroidViewModel
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/** [current] is the passage being read, or null when nothing has been started. */
data class ReadAloudState(
    val current: Int? = null,
    val isPlaying: Boolean = false,
    /** The phone could not read the text, usually because it has no Marathi voice yet. */
    val needsVoice: Boolean = false
)

/**
 * Reads the passages of one page aloud, one after the other, with the phone's own Marathi voice.
 * It stops while the page is not visible, so it needs no background service.
 */
class ReadAloud(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(ReadAloudState())
    val state: StateFlow<ReadAloudState> = _state.asStateFlow()

    private val settings = SettingsManager.getInstance(application)
    private val audio = application.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    private val main = Handler(Looper.getMainLooper())

    private var passages: List<String> = emptyList()

    /** The chapter whose place is remembered, or null on the other pages. */
    private var chapter: Int? = null

    /** The current passage as it is spoken, and the letter in it to begin from. */
    private var text = ""
    private var from = 0

    /** The last letter the voice was known to be at, and when that was; 0 while it is silent. */
    private var heard = 0
    private var heardAt = 0L

    /** Not every voice tells which word it is at. For the others the place is reckoned from the time. */
    private var tellsWords = false
    private var speech: TextToSpeech? = null
    private var isReady = false

    /** Names the passage being spoken, so that late answers about an earlier one are ignored. */
    private var utterance = 0

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) pause()
    }

    /** Pass the index of the [chapter] to remember where listening to it is paused. */
    fun start(passages: List<String>, place: ListenPlace = ListenPlace(0), chapter: Int? = null) {
        if (passages.isEmpty()) return
        this.passages = passages
        this.chapter = chapter
        play(place.passage.coerceIn(passages.indices), place.letter)
    }

    /** Goes on from the word where it was paused. */
    fun resume() {
        _state.value.current?.let { play(it, from) }
    }

    fun pause() {
        silence()
        _state.update { it.copy(isPlaying = false) }
    }

    fun close() {
        silence()
        _state.value = ReadAloudState()
    }

    /** Whether these passages are being read or are paused. */
    fun has(passages: List<String>) = _state.value.current != null && this.passages == passages

    /** How far the voice is in the current passage, from 0 to 1. */
    fun progress(): Float =
        if (_state.value.current == null || text.isEmpty()) 0f
        else ((if (_state.value.isPlaying) position() else from).toFloat() / text.length).coerceIn(0f, 1f)

    /** Moves the voice within the current passage, to the word at [progress]. It stays paused if it was paused. */
    fun seek(progress: Float) {
        val current = _state.value.current ?: return
        val letter = wordAt((text.length * progress).toInt())
        if (_state.value.isPlaying) {
            play(current, letter)
        } else {
            from = letter
            savePlace()
        }
    }

    /** Moves to the next or the previous passage, and stays paused if it was paused. */
    fun skip(by: Int) {
        val current = _state.value.current ?: return
        val target = (current + by).coerceIn(passages.indices)
        if (_state.value.isPlaying) {
            play(target, 0)
        } else {
            from = 0
            text = spokenText(passages[target])
            _state.update { it.copy(current = target) }
            savePlace()
        }
    }

    fun setSpeed(speed: Float) {
        settings.setSpeechSpeed(speed)
        val current = _state.value.current ?: return
        if (_state.value.isPlaying) play(current, position())
    }

    fun dismissVoiceMessage() = _state.update { it.copy(needsVoice = false) }

    private fun play(index: Int, letter: Int) {
        text = spokenText(passages[index])
        from = letter.coerceIn(0, text.length)
        heard = from
        heardAt = 0
        @Suppress("DEPRECATION") // its replacement needs Android 8
        val focus = audio.requestAudioFocus(
            focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN
        )
        if (focus != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) { // such as during a call
            _state.update { it.copy(isPlaying = false) }
            return
        }
        _state.value = ReadAloudState(current = index, isPlaying = true)
        savePlace()
        when {
            isReady -> speakCurrent()
            speech == null -> connect(engine = null)
            // Otherwise the voice is still loading, and speaks as soon as it is ready.
        }
    }

    private fun speakCurrent() {
        val state = _state.value
        val speech = speech ?: return
        if (!state.isPlaying) return

        val id = ++utterance
        // A phone refuses a text that is longer than its limit, so a long one goes in pieces.
        val pieces = text.pieces(from, TextToSpeech.getMaxSpeechInputLength() - 1)
        if (pieces.isEmpty()) return finished("$id 0 last")
        speech.setSpeechRate(settings.speechSpeed.value)
        pieces.forEachIndexed { i, piece ->
            val result = speech.speak(
                text.substring(piece),
                if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                // Tells which reading this is, where the piece starts in the passage, and whether it is the last.
                "$id ${piece.first} ${if (i == pieces.lastIndex) "last" else "part"}"
            )
            if (result != TextToSpeech.SUCCESS) return failed()
        }
    }

    private fun finished(id: String) {
        val state = _state.value
        if (id.substringBefore(' ') != utterance.toString() || !id.endsWith("last") || !state.isPlaying) return
        learnPace()
        val next = (state.current ?: return) + 1
        if (next in passages.indices) {
            text = spokenText(passages[next])
            from = 0
            heard = 0
            heardAt = 0
            _state.update { it.copy(current = next) }
            savePlace()
            speakCurrent()
        } else {
            close()
            chapter?.let { settings.setListenPlace(it, null) }
        }
    }

    private fun failed() {
        disconnect()
        silence()
        _state.update { it.copy(isPlaying = false, needsVoice = true) }
    }

    /** Uses the phone's chosen voice app, or Google's when the chosen one does not know Marathi. */
    private fun connect(engine: String?) {
        var connected: TextToSpeech? = null
        connected = TextToSpeech(getApplication(), { status ->
            main.post {
                val candidate = connected
                if (candidate == null || candidate !== speech) return@post
                when {
                    status == TextToSpeech.SUCCESS && prepare(candidate) -> {
                        isReady = true
                        speakCurrent()
                    }
                    engine == null && candidate.defaultEngine != GOOGLE_VOICE -> {
                        disconnect()
                        connect(GOOGLE_VOICE)
                    }
                    else -> failed()
                }
            }
        }, engine)
        speech = connected
    }

    /** Returns false when the voice app has no Marathi. */
    private fun prepare(speech: TextToSpeech): Boolean {
        if (speech.setLanguage(MARATHI) < TextToSpeech.LANG_AVAILABLE) return false
        // Prefer a voice that is already on the phone, so that listening works without internet.
        if (speech.voice?.isNetworkConnectionRequired == true) {
            speech.voices
                ?.filter {
                    it.locale.isO3Language == MARATHI.isO3Language && !it.isNetworkConnectionRequired &&
                        TextToSpeech.Engine.KEY_FEATURE_NOT_INSTALLED !in it.features
                }
                ?.maxByOrNull { it.quality }
                ?.let { speech.voice = it }
        }
        speech.setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                .build()
        )
        speech.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String) {
                main.post { voiceIsAt(utteranceId, 0) }
            }

            override fun onDone(utteranceId: String) {
                main.post { finished(utteranceId) }
            }

            override fun onRangeStart(utteranceId: String, start: Int, end: Int, frame: Int) {
                main.post {
                    tellsWords = true
                    voiceIsAt(utteranceId, start)
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String) {
                main.post {
                    if (utteranceId.substringBefore(' ') == utterance.toString() && _state.value.isPlaying) failed()
                }
            }
        })
        return true
    }

    private fun voiceIsAt(utteranceId: String, letter: Int) {
        val (id, offset) = utteranceId.split(' ')
        if (id != utterance.toString() || !_state.value.isPlaying) return
        heard = offset.toInt() + letter
        heardAt = SystemClock.elapsedRealtime()
    }

    private fun lettersSince(time: Long) =
        (SystemClock.elapsedRealtime() - time) / 1000f * lettersPerSecond * settings.speechSpeed.value

    /** The letter the voice is at now, always the first of a word. */
    private fun position(): Int = when {
        tellsWords || heardAt == 0L -> heard
        else -> maxOf(heard, wordAt(heard + lettersSince(heardAt).toInt()))
    }

    private fun wordAt(letter: Int): Int = text.lastIndexOf(' ', letter.coerceIn(0, text.length) - 1) + 1

    /** Makes the reckoning fit the voice of this phone, each time it has finished a passage. */
    private fun learnPace() {
        if (tellsWords || heardAt == 0L) return
        val seconds = (SystemClock.elapsedRealtime() - heardAt) / 1000f
        val letters = text.length - heard
        if (letters >= 20 && seconds >= 1) {
            lettersPerSecond = (letters / seconds / settings.speechSpeed.value).coerceIn(5f, 30f)
        }
    }

    private fun savePlace() {
        val chapter = chapter ?: return
        val current = _state.value.current ?: return
        settings.setListenPlace(chapter, ListenPlace(current, from).takeIf { it != ListenPlace(0) })
    }

    private fun silence() {
        if (_state.value.isPlaying) {
            from = position()
            savePlace()
        }
        heardAt = 0
        utterance++
        speech?.stop()
        @Suppress("DEPRECATION")
        audio.abandonAudioFocus(focusListener)
    }

    private fun disconnect() {
        speech?.shutdown()
        speech = null
        isReady = false
    }

    override fun onCleared() {
        silence()
        disconnect()
    }

    companion object {
        const val GOOGLE_VOICE = "com.google.android.tts"
        /** How fast a Marathi voice reads at normal speed, vowel signs counted; a guess until [learnPace]. */
        private var lettersPerSecond = 13f
        private val MARATHI = Locale.forLanguageTag("mr-IN")
    }
}

/** The rest of a text from [start], cut at spaces into ranges of at most [limit] letters. */
private fun String.pieces(start: Int, limit: Int): List<IntRange> {
    val pieces = mutableListOf<IntRange>()
    var next = start
    while (next < length) {
        val end = if (length - next <= limit) length else lastIndexOf(' ', next + limit).takeIf { it > next } ?: (next + limit)
        pieces += next until end
        next = end
    }
    return pieces
}

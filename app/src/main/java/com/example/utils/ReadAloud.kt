package com.example.utils

import android.app.Application
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioManager
import android.os.Handler
import android.os.Looper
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
    private var speech: TextToSpeech? = null
    private var isReady = false

    /** Names the passage being spoken, so that late answers about an earlier one are ignored. */
    private var utterance = 0

    private val focusListener = AudioManager.OnAudioFocusChangeListener { change ->
        if (change == AudioManager.AUDIOFOCUS_LOSS || change == AudioManager.AUDIOFOCUS_LOSS_TRANSIENT) pause()
    }

    fun start(passages: List<String>, from: Int = 0) {
        if (passages.isEmpty()) return
        this.passages = passages
        play(from.coerceIn(passages.indices))
    }

    fun resume() {
        _state.value.current?.let(::play)
    }

    fun pause() {
        silence()
        _state.update { it.copy(isPlaying = false) }
    }

    fun close() {
        silence()
        _state.value = ReadAloudState()
    }

    /** Moves to the next or the previous passage, and stays paused if it was paused. */
    fun skip(by: Int) {
        val current = _state.value.current ?: return
        val target = (current + by).coerceIn(passages.indices)
        if (_state.value.isPlaying) play(target) else _state.update { it.copy(current = target) }
    }

    fun setSpeed(speed: Float) {
        settings.setSpeechSpeed(speed)
        if (_state.value.isPlaying) resume()
    }

    fun dismissVoiceMessage() = _state.update { it.copy(needsVoice = false) }

    private fun play(index: Int) {
        @Suppress("DEPRECATION") // its replacement needs Android 8
        val focus = audio.requestAudioFocus(
            focusListener, AudioManager.STREAM_MUSIC, AudioManager.AUDIOFOCUS_GAIN
        )
        if (focus != AudioManager.AUDIOFOCUS_REQUEST_GRANTED) return pause() // such as during a call
        _state.value = ReadAloudState(current = index, isPlaying = true)
        when {
            isReady -> speakCurrent()
            speech == null -> connect(engine = null)
            // Otherwise the voice is still loading, and speaks as soon as it is ready.
        }
    }

    private fun speakCurrent() {
        val state = _state.value
        val index = state.current ?: return
        val speech = speech ?: return
        if (!state.isPlaying) return

        val id = (++utterance).toString()
        val text = spokenText(passages[index])
        if (text.isEmpty()) return finished(id)
        speech.setSpeechRate(settings.speechSpeed.value)
        // A phone refuses a text that is longer than its limit, so a long one goes in pieces.
        val pieces = text.chunkedAtSpaces(TextToSpeech.getMaxSpeechInputLength() - 1)
        pieces.forEachIndexed { i, piece ->
            val result = speech.speak(
                piece,
                if (i == 0) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD,
                null,
                if (i == pieces.lastIndex) id else "$id part"
            )
            if (result != TextToSpeech.SUCCESS) return failed()
        }
    }

    private fun finished(id: String) {
        val state = _state.value
        if (id != utterance.toString() || !state.isPlaying) return
        val next = (state.current ?: return) + 1
        if (next in passages.indices) {
            _state.update { it.copy(current = next) }
            speakCurrent()
        } else {
            close()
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
            override fun onStart(utteranceId: String) = Unit

            override fun onDone(utteranceId: String) {
                main.post { finished(utteranceId) }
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

    private fun silence() {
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
        private val MARATHI = Locale.forLanguageTag("mr-IN")
    }
}

private fun String.chunkedAtSpaces(limit: Int): List<String> {
    val pieces = mutableListOf<String>()
    var rest = this
    while (rest.length > limit) {
        val end = rest.lastIndexOf(' ', limit).takeIf { it > 0 } ?: limit
        pieces += rest.substring(0, end)
        rest = rest.substring(end).trimStart()
    }
    return pieces + rest
}

package com.example.ui.components

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.speech.tts.TextToSpeech
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.utils.ReadAloud
import com.example.utils.SettingsManager

/** Strength of the mark behind the passage being read; the text on it has to stay readable. */
internal const val SPOKEN_ALPHA = 0.5f

private val speeds = listOf(1f to "सामान्य", 0.75f to "संथ", 1.25f to "जलद")

/**
 * The listen button at the bottom of a reading page. It turns into the player while [passages] are
 * read aloud. [startAt] is the passage to begin with.
 */
@Composable
fun ListenBar(readAloud: ReadAloud, passages: List<String>, startAt: () -> Int = { 0 }) {
    val state by readAloud.state.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val settings = remember { SettingsManager.getInstance(context) }
    val speed by settings.speechSpeed.collectAsStateWithLifecycle()

    LifecycleEventEffect(Lifecycle.Event.ON_STOP) { readAloud.pause() }
    val view = LocalView.current
    DisposableEffect(state.isPlaying) {
        view.keepScreenOn = state.isPlaying
        onDispose { view.keepScreenOn = false }
    }

    Surface(color = MaterialTheme.colorScheme.surfaceContainer, shadowElevation = 8.dp) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (state.current == null) {
                Button(
                    onClick = { readAloud.start(passages, startAt()) },
                    modifier = Modifier.weight(1f).padding(horizontal = 8.dp).heightIn(min = 56.dp)
                ) {
                    Icon(Icons.AutoMirrored.Filled.VolumeUp, contentDescription = null)
                    Spacer(Modifier.width(12.dp))
                    Text("ऐका", style = MaterialTheme.typography.titleLarge)
                }
            } else {
                val speedIndex = speeds.indexOfFirst { it.first == speed }.coerceAtLeast(0)
                TextButton(
                    onClick = { readAloud.setSpeed(speeds[(speedIndex + 1) % speeds.size].first) },
                    modifier = Modifier.widthIn(min = 88.dp).heightIn(min = 56.dp)
                ) { Text(speeds[speedIndex].second, maxLines = 1) }
                IconButton(onClick = { readAloud.skip(-1) }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.SkipPrevious, contentDescription = "मागे", modifier = Modifier.size(32.dp))
                }
                FilledIconButton(
                    onClick = { if (state.isPlaying) readAloud.pause() else readAloud.resume() },
                    modifier = Modifier.size(64.dp)
                ) {
                    Icon(
                        if (state.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (state.isPlaying) "थांबवा" else "पुढे ऐका",
                        modifier = Modifier.size(36.dp)
                    )
                }
                IconButton(onClick = { readAloud.skip(1) }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.SkipNext, contentDescription = "पुढे", modifier = Modifier.size(32.dp))
                }
                IconButton(onClick = { readAloud.close() }, modifier = Modifier.size(56.dp)) {
                    Icon(Icons.Default.Close, contentDescription = "ऐकणे बंद करा")
                }
            }
        }
    }

    if (state.needsVoice) {
        AlertDialog(
            onDismissRequest = { readAloud.dismissVoiceMessage() },
            title = { Text("मराठी आवाज सुरू झाला नाही") },
            text = {
                Text(
                    "ऐकण्यासाठी फोनमध्ये मराठी आवाज लागतो. इंटरनेट चालू करून तो एकदा डाउनलोड करा. " +
                        "त्यानंतर इंटरनेटशिवायही ऐकता येईल."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    readAloud.dismissVoiceMessage()
                    openVoiceDownload(context)
                }) { Text("आवाज डाउनलोड करा") }
            },
            dismissButton = {
                TextButton(onClick = { readAloud.dismissVoiceMessage() }) { Text("नंतर") }
            }
        )
    }
}

/** Opens the first of these pages that the phone has. */
private fun openVoiceDownload(context: Context) {
    val pages = listOf(
        Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).setPackage(ReadAloud.GOOGLE_VOICE),
        Intent(Intent.ACTION_VIEW, "market://details?id=${ReadAloud.GOOGLE_VOICE}".toUri()),
        Intent("com.android.settings.TTS_SETTINGS")
    )
    for (page in pages) {
        try {
            return context.startActivity(page)
        } catch (_: ActivityNotFoundException) {
        } catch (_: SecurityException) {
        }
    }
}

/** Marks the passage that is being read aloud, and scrolls to it when its page can scroll. */
@OptIn(ExperimentalFoundationApi::class)
fun Modifier.spokenPassage(isCurrent: Boolean): Modifier = composed {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(isCurrent) { if (isCurrent) requester.bringIntoView() }
    val color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = SPOKEN_ALPHA)
    bringIntoViewRequester(requester)
        .then(if (isCurrent) Modifier.background(color, RoundedCornerShape(12.dp)) else Modifier)
}

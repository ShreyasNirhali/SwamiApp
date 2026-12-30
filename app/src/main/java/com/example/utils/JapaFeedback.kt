package com.example.utils

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.R

/** The sound and vibration of a counted bead. Call [release] when the japamala closes. */
class JapaFeedback(context: Context) {
    private val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
    private val sounds = SoundPool.Builder()
        .setMaxStreams(2)
        .setAudioAttributes(
            AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_MEDIA)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
        )
        .build()
    private val bead = sounds.load(context, R.raw.japa_bead, 1)
    private val bell = sounds.load(context, R.raw.japa_bell, 1)

    fun play(malaCompleted: Boolean, settings: JapaSettings) {
        if (settings.sound) sounds.play(if (malaCompleted) bell else bead, 1f, 1f, 1, 0, 1f)
        if (settings.vibration) vibrate(if (malaCompleted) 500 else 50)
    }

    private fun vibrate(milliseconds: Long) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(milliseconds)
        }
    }

    fun release() = sounds.release()
}

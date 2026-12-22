package com.example.util

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object SoundEffectsHelper {

    private val scope = CoroutineScope(Dispatchers.IO)

    /**
     * Plays a short, crisp wooden-bead click sound for Tasbeeh taps.
     */
    fun playTasbeehClick() {
        scope.launch {
            playPcm(sampleRate = 44100, durationMs = 28) { t ->
                val env = exp(-t * 140.0)
                val body = sin(2.0 * PI * 1150.0 * t) * 0.65 + sin(2.0 * PI * 2400.0 * t) * 0.35
                (body * env * 0.45).toFloat()
            }
        }
    }

    /**
     * Plays a soft warm harmonic chime when aligned with the Qibla direction.
     */
    fun playQiblaDing() {
        scope.launch {
            playPcm(sampleRate = 44100, durationMs = 420) { t ->
                val env = exp(-t * 6.5) * (1.0 - exp(-t * 220.0))
                val bell = sin(2.0 * PI * 880.0 * t) * 0.6 +
                    sin(2.0 * PI * 1320.0 * t) * 0.25 +
                    sin(2.0 * PI * 1760.0 * t) * 0.15
                (bell * env * 0.42).toFloat()
            }
        }
    }

    fun vibrateLight(context: Context) {
        triggerVibration(context, durationMs = 18L, amplitude = 90)
    }

    fun vibrateHeavy(context: Context) {
        triggerVibration(context, durationMs = 65L, amplitude = 220)
    }

    private fun triggerVibration(context: Context, durationMs: Long, amplitude: Int) {
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            } ?: return
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(durationMs)
            }
        } catch (_: Exception) {
            // Safe fallback if vibration service unavailable
        }
    }

    private fun playPcm(sampleRate: Int, durationMs: Int, generator: (Double) -> Float) {
        try {
            val numSamples = (sampleRate * durationMs) / 1000
            val pcm = ShortArray(numSamples)
            for (i in 0 until numSamples) {
                val t = i.toDouble() / sampleRate.toDouble()
                val sample = generator(t).coerceIn(-1f, 1f)
                pcm[i] = (sample * Short.MAX_VALUE).toInt().toShort()
            }
            val bufferBytes = pcm.size * 2
            val attrs = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            val format = AudioFormat.Builder()
                .setSampleRate(sampleRate)
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            val track = AudioTrack.Builder()
                .setAudioAttributes(attrs)
                .setAudioFormat(format)
                .setBufferSizeInBytes(bufferBytes)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcm, 0, pcm.size)
            track.play()
            Thread.sleep((durationMs + 80).toLong())
            track.stop()
            track.release()
        } catch (_: Exception) {
            // Safe fallback on headless devices without audio output
        }
    }
}

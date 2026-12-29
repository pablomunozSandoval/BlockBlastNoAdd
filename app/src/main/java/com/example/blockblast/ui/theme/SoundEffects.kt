package com.example.blockblast.ui.theme

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

object SoundEffects {
    private val scope = CoroutineScope(Dispatchers.IO)

    fun place() = playTone(freqHz = 520.0, durationMs = 45, volume = 0.25f)
    fun clearLine() = playTone(freqHz = 780.0, durationMs = 110, volume = 0.32f)
    fun win() {
        scope.launch {
            playToneSync(587.33, 90, 0.3f)
            playToneSync(783.99, 90, 0.3f)
            playToneSync(1046.5, 180, 0.35f)
        }
    }
    fun gameOver() {
        scope.launch {
            playToneSync(392.0, 140, 0.28f)
            playToneSync(293.66, 220, 0.28f)
        }
    }

    private fun playTone(freqHz: Double, durationMs: Int, volume: Float) {
        scope.launch { playToneSync(freqHz, durationMs, volume) }
    }

    private fun playToneSync(freqHz: Double, durationMs: Int, volume: Float) {
        val sampleRate = 22050
        val numSamples = (sampleRate * durationMs) / 1000
        val samples = ShortArray(numSamples)
        for (i in 0 until numSamples) {
            val env = 1.0 - (i.toDouble() / numSamples)
            val wave = sin(2.0 * PI * freqHz * i / sampleRate)
            samples[i] = (wave * env * volume * Short.MAX_VALUE).toInt().toShort()
        }

        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(samples.size * 2)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep(durationMs.toLong() + 20)
        track.release()
    }
}
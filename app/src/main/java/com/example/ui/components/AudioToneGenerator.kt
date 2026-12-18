package com.example.ui.components

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.sin

object AudioToneGenerator {
    private const val SAMPLE_RATE = 44100
    private const val FREQUENCY = 750.0 // 750 Hz cyber beep

    suspend fun playTone(durationMs: Long, volume: Float = 0.5f) {
        if (durationMs <= 0L) return
        withContext(Dispatchers.IO) {
            var audioTrack: AudioTrack? = null
            try {
                val numSamples = (SAMPLE_RATE * (durationMs / 1000.0)).toInt().coerceAtLeast(1)
                val samples = ShortArray(numSamples)
                for (i in 0 until numSamples) {
                    val angle = 2.0 * Math.PI * i / (SAMPLE_RATE / FREQUENCY)
                    // Apply smooth envelope to avoid audio clicks at start/end
                    val envelope = when {
                        i < 200 -> i / 200.0
                        i > numSamples - 200 -> (numSamples - i) / 200.0
                        else -> 1.0
                    }.coerceIn(0.0, 1.0)
                    samples[i] = (sin(angle) * Short.MAX_VALUE * volume * envelope).toInt().toShort()
                }

                val bufferSize = AudioTrack.getMinBufferSize(
                    SAMPLE_RATE,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                ).coerceAtLeast(samples.size * 2)

                audioTrack = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(SAMPLE_RATE)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(bufferSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                audioTrack.write(samples, 0, samples.size)
                audioTrack.play()
                delay(durationMs)
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                // Graceful fallback if audio is not supported in environment
            } finally {
                runCatching { audioTrack?.stop() }
                runCatching { audioTrack?.release() }
            }
        }
    }
}

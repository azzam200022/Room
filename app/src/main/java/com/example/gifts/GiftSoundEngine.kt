package com.example.gifts

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.util.Log
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

interface GiftSoundPlayer {
    fun playGiftSound(soundType: GiftSoundType, muted: Boolean, reduced: Boolean)
    fun playComboTick(comboCount: Int, muted: Boolean)
    fun release()
}

/**
 * Zero-dependency synthesized SFX engine using Android AudioTrack PCM synthesis.
 * Plays distinct harmonic sound cues synchronized to each gift's animation peak.
 */
class GiftSoundEngine : GiftSoundPlayer {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var currentJob: Job? = null

    override fun playGiftSound(soundType: GiftSoundType, muted: Boolean, reduced: Boolean) {
        if (muted) return
        currentJob?.cancel()
        currentJob = scope.launch {
            try {
                val gain = if (reduced) 0.25 else 0.55
                val samples = when (soundType) {
                    GiftSoundType.CHIME_SOFT -> synthesizeArpeggio(
                        freqs = doubleArrayOf(587.33, 880.0),
                        noteMs = 130,
                        gain = gain
                    )
                    GiftSoundType.HEART_BELL -> synthesizeArpeggio(
                        freqs = doubleArrayOf(523.25, 659.25, 783.99),
                        noteMs = 115,
                        gain = gain
                    )
                    GiftSoundType.ROYAL_SPARKLE -> synthesizeArpeggio(
                        freqs = doubleArrayOf(523.25, 659.25, 783.99, 1046.5),
                        noteMs = 105,
                        gain = gain
                    )
                    GiftSoundType.DIAMOND_GLINT -> synthesizeArpeggio(
                        freqs = doubleArrayOf(783.99, 987.77, 1174.66, 1567.98),
                        noteMs = 95,
                        gain = gain
                    )
                    GiftSoundType.TROPHY_FANFARE -> synthesizeArpeggio(
                        freqs = doubleArrayOf(392.0, 523.25, 659.25, 783.99, 1046.5),
                        noteMs = 120,
                        gain = gain * 1.1
                    )
                    GiftSoundType.ROCKET_BOOM -> synthesizeRocketFanfare(gain = gain * 1.15)
                    GiftSoundType.ENGINE_REV -> synthesizeEngineRev(gain = gain * 1.15)
                    GiftSoundType.LION_ROAR -> synthesizeLionRoar(gain = gain * 1.2)
                    GiftSoundType.JET_FLYBY -> synthesizeJetFlyby(gain = gain * 1.15)
                    GiftSoundType.PALACE_CHORD -> synthesizeArpeggio(
                        freqs = doubleArrayOf(261.63, 329.63, 392.0, 523.25, 659.25, 783.99, 1046.5),
                        noteMs = 110,
                        gain = gain * 1.15
                    )
                }
                playPcmSamples(samples)
            } catch (e: Exception) {
                Log.w(TAG, "SFX playback skipped: ${e.message}")
            }
        }
    }

    override fun playComboTick(comboCount: Int, muted: Boolean) {
        if (muted) return
        scope.launch {
            try {
                val pitchBoost = (comboCount.coerceAtMost(12) * 35.0)
                val samples = synthesizeArpeggio(
                    freqs = doubleArrayOf(660.0 + pitchBoost, 880.0 + pitchBoost),
                    noteMs = 65,
                    gain = 0.42
                )
                playPcmSamples(samples)
            } catch (e: Exception) {
                Log.w(TAG, "Combo tick skipped: ${e.message}")
            }
        }
    }

    override fun release() {
        currentJob?.cancel()
        scope.cancel()
    }

    private fun synthesizeArpeggio(
        freqs: DoubleArray,
        noteMs: Int,
        gain: Double
    ): ShortArray {
        val sampleRate = SAMPLE_RATE
        val samplesPerNote = (sampleRate * noteMs) / 1000
        val tailSamples = (sampleRate * 260) / 1000
        val total = freqs.size * samplesPerNote + tailSamples
        val buffer = ShortArray(total)

        freqs.forEachIndexed { idx, freq ->
            val start = idx * samplesPerNote
            val duration = samplesPerNote + tailSamples
            for (i in 0 until duration) {
                val pos = start + i
                if (pos >= total) break
                val t = i.toDouble() / sampleRate
                val env = exp(-t * 7.5) * (1.0 - exp(-t * 95.0))
                val wave = sin(2.0 * PI * freq * t) * 0.72 +
                    sin(2.0 * PI * (freq * 2.0) * t) * 0.28
                val mixed = (buffer[pos] / 32767.0) + (wave * env * gain)
                buffer[pos] = (mixed.coerceIn(-0.98, 0.98) * 32767.0).toInt().toShort()
            }
        }
        return buffer
    }

    private fun synthesizeRocketFanfare(gain: Double): ShortArray {
        val sampleRate = SAMPLE_RATE
        val total = (sampleRate * 720) / 1000
        val buffer = ShortArray(total)
        for (i in 0 until total) {
            val t = i.toDouble() / sampleRate
            // Rising synth sweep + sparkling fifth chord
            val sweepFreq = 180.0 + (t / 0.72) * 740.0
            val env = exp(-t * 2.8) * (1.0 - exp(-t * 60.0))
            val sweep = sin(2.0 * PI * sweepFreq * t) * 0.5
            val chord = (sin(2.0 * PI * 523.25 * t) + sin(2.0 * PI * 783.99 * t) + sin(2.0 * PI * 1046.5 * t)) * 0.22
            val mixed = (sweep + chord) * env * gain
            buffer[i] = (mixed.coerceIn(-0.98, 0.98) * 32767.0).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeEngineRev(gain: Double): ShortArray {
        val sampleRate = SAMPLE_RATE
        val total = (sampleRate * 820) / 1000
        val buffer = ShortArray(total)
        var phase = 0.0
        for (i in 0 until total) {
            val t = i.toDouble() / sampleRate
            val revCurve = if (t < 0.45) 95.0 + (t / 0.45) * 210.0 else 305.0 - ((t - 0.45) / 0.37) * 110.0
            phase += 2.0 * PI * revCurve / sampleRate
            val env = exp(-t * 1.9) * (1.0 - exp(-t * 45.0))
            val growl = sin(phase) * 0.52 + sin(phase * 2.0) * 0.32 + sin(phase * 3.0) * 0.16
            val chime = if (t > 0.38) sin(2.0 * PI * 880.0 * t) * exp(-(t - 0.38) * 8.0) * 0.28 else 0.0
            val mixed = (growl * env + chime) * gain
            buffer[i] = (mixed.coerceIn(-0.98, 0.98) * 32767.0).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeLionRoar(gain: Double): ShortArray {
        val sampleRate = SAMPLE_RATE
        val total = (sampleRate * 900) / 1000
        val buffer = ShortArray(total)
        var phase = 0.0
        for (i in 0 until total) {
            val t = i.toDouble() / sampleRate
            val f = 140.0 - (t / 0.9) * 65.0
            phase += 2.0 * PI * f / sampleRate
            val env = exp(-t * 2.2) * (1.0 - exp(-t * 35.0))
            val rumble = sin(phase) * 0.55 + sin(phase * 1.5) * 0.25 + sin(phase * 2.7) * 0.20
            val brass = (sin(2.0 * PI * 261.63 * t) + sin(2.0 * PI * 392.0 * t)) * exp(-t * 3.5) * 0.25
            val mixed = (rumble * env + brass) * gain
            buffer[i] = (mixed.coerceIn(-0.98, 0.98) * 32767.0).toInt().toShort()
        }
        return buffer
    }

    private fun synthesizeJetFlyby(gain: Double): ShortArray {
        val sampleRate = SAMPLE_RATE
        val total = (sampleRate * 860) / 1000
        val buffer = ShortArray(total)
        var phase = 0.0
        for (i in 0 until total) {
            val t = i.toDouble() / sampleRate
            val doppler = 480.0 - (t / 0.86) * 290.0
            phase += 2.0 * PI * doppler / sampleRate
            val env = sin(PI * (t / 0.86).coerceIn(0.0, 1.0))
            val shimmer = (sin(2.0 * PI * 1046.5 * t) + sin(2.0 * PI * 1318.5 * t)) * 0.22 * exp(-t * 2.4)
            val mixed = (sin(phase) * 0.45 * env + shimmer) * gain
            buffer[i] = (mixed.coerceIn(-0.98, 0.98) * 32767.0).toInt().toShort()
        }
        return buffer
    }

    private fun playPcmSamples(samples: ShortArray) {
        if (samples.isEmpty()) return
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(samples.size * 2)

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
                    .setSampleRate(SAMPLE_RATE)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setTransferMode(AudioTrack.MODE_STATIC)
            .setBufferSizeInBytes(maxOf(minBuf, samples.size * 2))
            .build()

        try {
            track.write(samples, 0, samples.size)
            track.play()
            val playDurationMs = ((samples.size * 1000L) / SAMPLE_RATE) + 60L
            Thread.sleep(playDurationMs)
        } finally {
            try {
                track.stop()
            } catch (_: Exception) {
            }
            track.release()
        }
    }

    private companion object {
        const val TAG = "GiftSoundEngine"
        const val SAMPLE_RATE = 22050
    }
}

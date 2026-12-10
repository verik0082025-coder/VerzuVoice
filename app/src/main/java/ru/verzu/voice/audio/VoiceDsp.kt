package ru.verzu.voice.audio

import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Small allocation-free PCM16 effects processor.
 *
 * This processes audio buffers supplied by the app's own audio pipeline.
 * It does not replace Android's microphone input for other applications.
 */
class VoiceDsp(sampleRate: Int = 48_000) {
    private val rate = sampleRate.coerceAtLeast(8_000)
    private var phase = 0.0

    /**
     * Processes signed 16-bit mono PCM in place.
     * robotMix: 0.0 = clean, 1.0 = strong ring-modulated robot effect.
     * drive: 0.0..1.0 controls soft saturation.
     */
    fun processPcm16(buffer: ShortArray, robotMix: Float, drive: Float) {
        val mix = robotMix.coerceIn(0f, 1f)
        val gain = 1.0 + drive.coerceIn(0f, 1f) * 5.0
        val step = 2.0 * PI *  seventyHz / rate
        for (i in buffer.indices) {
            val input = buffer[i].toDouble() / 32768.0
            val carrier = sin(phase)
            phase += step
            if (phase >= 2.0 * PI) phase -= 2.0 * PI
            val robotic = input * carrier
            val mixed = input * (1.0 - mix) + robotic * mix
            val shaped = tanh(mixed * gain) / tanh(gain)
            buffer[i] = (shaped.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
        }
    }

    companion object {
        private const val seventyHz = 70.0
    }
}

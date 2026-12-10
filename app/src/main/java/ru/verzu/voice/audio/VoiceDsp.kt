package ru.verzu.voice.audio

import kotlin.math.PI
import kotlin.math.sin
import kotlin.math.tanh

/**
 * Allocation-free PCM16 effects processor for mono audio buffers.
 * Effects are applied to audio captured by VERZU VOICE itself.
 */
class VoiceDsp(sampleRate: Int = 48_000) {
    private val rate = sampleRate.coerceAtLeast(8_000)
    private var phase = 0.0

    enum class Preset { CLEAN, ROBOT, DONKEY, MINECRAFT, MONSTER, CARTOON }

    fun processPcm16(buffer: ShortArray, robotMix: Float, drive: Float) {
        processPcm16(buffer, buffer.size, if (robotMix > 0.5f) Preset.ROBOT else Preset.CLEAN, drive)
    }

    fun processPcm16(buffer: ShortArray, length: Int, preset: Preset, drive: Float = 0.35f) {
        val mix: Float
        val carrierHz: Double
        val saturation: Double
        when (preset) {
            Preset.CLEAN -> { mix = 0f; carrierHz = 70.0; saturation = 1.0 }
            Preset.ROBOT -> { mix = 0.82f; carrierHz = 48.0; saturation = 2.8 }
            Preset.DONKEY -> { mix = 0.18f; carrierHz = 115.0; saturation = 4.2 }
            Preset.MINECRAFT -> { mix = 0.48f; carrierHz = 32.0; saturation = 2.2 }
            Preset.MONSTER -> { mix = 0.30f; carrierHz = 24.0; saturation = 6.0 }
            // Bright, buzzy cartoon-style coloration. This is a lightweight DSP
            // effect, not a studio-grade formant/pitch-shifting engine.
            Preset.CARTOON -> { mix = 0.24f; carrierHz = 165.0; saturation = 1.9 }
        }
        val step = 2.0 * PI * carrierHz / rate
        val gain = saturation + drive.coerceIn(0f, 1f) * 2.0
        val norm = tanh(gain)
        for (i in 0 until length.coerceIn(0, buffer.size)) {
            val input = buffer[i].toDouble() / 32768.0
            val carrier = sin(phase)
            phase += step
            if (phase >= 2.0 * PI) phase -= 2.0 * PI
            val ringModulated = input * carrier
            val mixed = input * (1.0 - mix) + ringModulated * mix
            val shaped = tanh(mixed * gain) / norm
            buffer[i] = (shaped.coerceIn(-1.0, 1.0) * 32767.0).toInt().toShort()
        }
    }
}

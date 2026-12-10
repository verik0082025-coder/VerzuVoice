package ru.verzu.voice.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.AudioManager
import android.os.Process
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Low-latency in-app microphone monitor.
 *
 * Important: Android does not expose a public API for injecting this output
 * as the microphone input of Roblox or another unrelated app. This engine
 * validates capture + DSP + playback inside VERZU VOICE only.
 */
class AudioEngine {
    private val running = AtomicBoolean(false)
    @Volatile private var worker: Thread? = null
    @Volatile var preset: VoiceDsp.Preset = VoiceDsp.Preset.ROBOT
    @Volatile var drive: Float = 0.35f

    fun start(): Boolean {
        if (running.get()) return true
        val sampleRate = 48_000
        val minIn = AudioRecord.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_IN_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        val minOut = AudioTrack.getMinBufferSize(
            sampleRate, AudioFormat.CHANNEL_OUT_MONO, AudioFormat.ENCODING_PCM_16BIT
        )
        if (minIn <= 0 || minOut <= 0) return false

        val bufferBytes = maxOf(minIn, minOut, 4096)
        val input = try {
            AudioRecord.Builder()
                .setAudioSource(MediaRecorder.AudioSource.VOICE_COMMUNICATION)
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_IN_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build()
                )
                .setBufferSizeInBytes(bufferBytes * 2)
                .build()
        } catch (_: Exception) {
            return false
        }

        val output = try {
            AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_VOICE_COMMUNICATION)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .build()
                )
                .setTransferMode(AudioTrack.MODE_STREAM)
                .setBufferSizeInBytes(bufferBytes * 2)
                .build()
        } catch (_: Exception) {
            input.release()
            return false
        }

        return try {
            input.startRecording()
            output.play()
            running.set(true)
            worker = Thread {
                Process.setThreadPriority(Process.THREAD_PRIORITY_AUDIO)
                val dsp = VoiceDsp(sampleRate)
                val pcm = ShortArray(1024)
                try {
                    while (running.get()) {
                        val count = input.read(pcm, 0, pcm.size, AudioRecord.READ_BLOCKING)
                        if (count > 0) {
                            dsp.processPcm16(pcm, count, preset, drive)
                            var offset = 0
                            while (offset < count && running.get()) {
                                val written = output.write(
                                    pcm, offset, count - offset, AudioTrack.WRITE_BLOCKING
                                )
                                if (written <= 0) break
                                offset += written
                            }
                        }
                    }
                } catch (_: Exception) {
                    // The UI can stop/restart the engine if the audio route changes.
                } finally {
                    running.set(false)
                    try { input.stop() } catch (_: Exception) {}
                    try { output.pause() } catch (_: Exception) {}
                    input.release()
                    output.release()
                }
            }.also { it.name = "VerzuVoiceAudio"; it.start() }
            true
        } catch (_: Exception) {
            running.set(false)
            try { input.release() } catch (_: Exception) {}
            try { output.release() } catch (_: Exception) {}
            false
        }
    }

    fun stop() {
        running.set(false)
        try { worker?.join(350) } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
        worker = null
    }

    fun isRunning(): Boolean = running.get()
}

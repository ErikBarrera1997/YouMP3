package com.dev.yoump3.services

import java.io.ByteArrayInputStream
import java.io.File
import javax.sound.sampled.AudioSystem

class DesktopAudioPlayer : AudioPlayer {

    override val state = AudioPlayerState()

    private var clip: javax.sound.sampled.Clip? = null
    private var loadedAudio: ExtractedAudio? = null
    private var updateThread: Thread? = null
    private var running = false

    override fun load(audio: ExtractedAudio, title: String) {
        if (audio === loadedAudio) return

        release()

        val path = audio.filePath
        val stream = if (path != null) {
            AudioSystem.getAudioInputStream(File(path))
        } else {
            AudioSystem.getAudioInputStream(ByteArrayInputStream(audio.bytes ?: error("La extracción no contiene audio.")))
        }
        val loaded = AudioSystem.getClip()
        loaded.open(stream)
        loaded.addLineListener { lineEvent ->
            if (lineEvent.type == javax.sound.sampled.LineEvent.Type.STOP) {
                state.isPlaying = false
                state.positionMs = 0L
                try {
                    loaded.microsecondPosition = 0L
                } catch (_: Exception) {
                }
            }
        }
        clip = loaded
        loadedAudio = audio
        state.durationMs = loaded.microsecondLength / 1000L
        state.positionMs = 0L
        state.isPlaying = false
    }

    override fun toggle() {
        val c = clip ?: return
        if (state.isPlaying) {
            c.stop()
            state.isPlaying = false
            stopPolling()
        } else {
            c.start()
            state.isPlaying = true
            startPolling()
        }
    }

    override fun seekTo(positionMs: Long) {
        val c = clip ?: return
        val target = positionMs.coerceIn(0L, state.durationMs)
        c.microsecondPosition = target * 1000L
        state.positionMs = target
    }

    override fun stop() {
        clip?.let { c ->
            c.stop()
            c.microsecondPosition = 0L
        }
        state.isPlaying = false
        state.positionMs = 0L
        stopPolling()
    }

    override fun release() {
        stopPolling()
        running = false
        clip?.close()
        clip = null
        loadedAudio = null
        state.isPlaying = false
        state.positionMs = 0L
        state.durationMs = 0L
    }

    private fun startPolling() {
        stopPolling()
        running = true
        updateThread = Thread {
            while (running) {
                val c = clip
                if (state.isPlaying && c != null) {
                    state.positionMs = c.microsecondPosition / 1000L
                    if (state.positionMs >= state.durationMs && state.durationMs > 0L) {
                        state.isPlaying = false
                    }
                }
                try {
                    Thread.sleep(200)
                } catch (_: InterruptedException) {
                    running = false
                }
            }
        }.apply {
            isDaemon = true
            start()
        }
    }

    private fun stopPolling() {
        running = false
        val thread = updateThread ?: return
        updateThread = null
        thread.interrupt()
        // El `Clip` tampoco es thread-safe: sin esta espera, el hilo de sondeo puede estar leyendo
        // `microsecondPosition` mientras `release()` lo cierra. El plazo evita que un sondeo atascado
        // bloquee el hilo de la UI.
        try {
            thread.join(POLLING_JOIN_TIMEOUT_MS)
        } catch (_: InterruptedException) {
            Thread.currentThread().interrupt()
        }
    }

    private companion object {
        const val POLLING_JOIN_TIMEOUT_MS = 500L
    }
}

actual fun createAudioPlayer(): AudioPlayer = DesktopAudioPlayer()
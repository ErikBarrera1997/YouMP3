package com.dev.yoump3.services

import java.io.File
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Test

/**
 * El endpoint binario entrega un archivo en cacheDir en lugar de un ByteArray con el MP3 entero.
 * Estos tests cubren que el ciclo de vida (wipe y descarga) sigue funcionando con esa forma.
 */
class ExtractedAudioTest {

    @Test
    fun `a file backed extraction deletes its temp file on wipe`() {
        val file = File.createTempFile("yoump3_test", ".mp3")
        val audio = ExtractedAudio.fromFile(file.absolutePath, 3L)

        audio.wipe()

        assertFalse(file.exists())
        assertEquals(3L, audio.sizeBytes)
    }

    @Test
    fun `a byte backed extraction is still zeroed on wipe`() {
        val bytes = byteArrayOf(1, 2, 3)
        val audio = ExtractedAudio(bytes)

        audio.wipe()

        assertArrayEquals(byteArrayOf(0, 0, 0), bytes)
    }

    @Test
    fun `the saver default reads a file backed extraction`() = runBlocking {
        val file = File.createTempFile("yoump3_test", ".mp3")
        file.writeBytes(byteArrayOf(9, 8, 7))
        var saved: ByteArray? = null
        val saver = object : AudioSaver {
            override suspend fun save(fileName: String, contentType: String, audio: ByteArray): String {
                saved = audio
                return "Descargas/$fileName"
            }
        }

        val path = saver.save("song.mp3", "audio/mpeg", ExtractedAudio.fromFile(file.absolutePath, 3L))

        assertEquals("Descargas/song.mp3", path)
        assertArrayEquals(byteArrayOf(9, 8, 7), saved)
        file.delete()
        Unit
    }
}

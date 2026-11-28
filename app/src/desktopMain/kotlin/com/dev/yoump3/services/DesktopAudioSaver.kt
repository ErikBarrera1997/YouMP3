package com.dev.yoump3.services

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlin.coroutines.coroutineContext
import java.io.File

class DesktopAudioSaver : AudioSaver {

    override suspend fun save(fileName: String, contentType: String, audio: ByteArray): String {
        return withContext(Dispatchers.IO) {
            coroutineContext.ensureActive()
            val file = downloadsFile(fileName)
            coroutineContext.ensureActive()
            file.writeBytes(audio)
            file.absolutePath
        }
    }

    override suspend fun saveFile(fileName: String, contentType: String, sourcePath: String): String {
        return withContext(Dispatchers.IO) {
            coroutineContext.ensureActive()
            val file = downloadsFile(fileName)
            coroutineContext.ensureActive()
            File(sourcePath).copyTo(file, overwrite = true)
            file.absolutePath
        }
    }

    private fun downloadsFile(fileName: String): File {
        val downloads = File(System.getProperty("user.home"), "Downloads")
        if (!downloads.exists() && !downloads.mkdirs()) {
            error("No se pudo crear la carpeta Descargas")
        }
        return File(downloads, fileName)
    }
}

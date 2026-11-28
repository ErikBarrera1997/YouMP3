package com.dev.yoump3.services

import com.dev.yoump3.YouMp3Application
import java.io.File
import java.io.FileOutputStream
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

actual fun createAudioTempFile(): String =
    File.createTempFile(AUDIO_TEMP_PREFIX, ".mp3", YouMp3Application.appContext.cacheDir).absolutePath

actual fun openAudioSink(path: String): AudioFileSink {
    val output = FileOutputStream(path)
    return object : AudioFileSink {
        override suspend fun write(buffer: ByteArray, length: Int) {
            coroutineContext.ensureActive()
            output.write(buffer, 0, length)
        }

        override fun close() {
            output.close()
        }
    }
}

actual suspend fun readAudioFile(path: String): ByteArray = withContext(Dispatchers.IO) {
    coroutineContext.ensureActive()
    File(path).readBytes()
}

actual fun deleteAudioFile(path: String) {
    runCatching { File(path).delete() }
}

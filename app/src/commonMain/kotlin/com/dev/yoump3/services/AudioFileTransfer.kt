package com.dev.yoump3.services

/**
 * E/S de archivos para el endpoint binario.
 *
 * La respuesta del backend se escribe en disco a trozos: el `ByteArray` que se mantiene vivo es
 * solo este búfer de 64 KiB, en lugar de la cadena base64 completa más su copia decodificada. La
 * plataforma decide dónde vive el temporal (cacheDir en Android) y cómo se abre el stream.
 */
const val AUDIO_TEMP_PREFIX = "yoump3_preview"
const val AUDIO_STREAM_CHUNK_BYTES = 64 * 1024

interface AudioFileSink {
    suspend fun write(buffer: ByteArray, length: Int)
    fun close()
}

/** Crea un archivo vacío en el directorio temporal de la app y devuelve su ruta absoluta. */
expect fun createAudioTempFile(): String

/** Abre el archivo temporal para escribir el MP3 que llega del backend. */
expect fun openAudioSink(path: String): AudioFileSink

/** Lee un archivo ya descargado. Solo se usa en el camino de compatibilidad con AudioSaver. */
expect suspend fun readAudioFile(path: String): ByteArray

/** Borra un temporal. Es sincrónico porque [ExtractedAudio.wipe] también se llama desde la UI. */
expect fun deleteAudioFile(path: String)

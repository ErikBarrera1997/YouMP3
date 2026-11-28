package com.dev.yoump3.services

interface AudioSaver {
    suspend fun save(fileName: String, contentType: String, audio: ByteArray): String

    /**
     * Guarda directamente el MP3 descargado. La implementación por defecto mantiene compatibles a
     * los `AudioSaver` escritos a mano en los tests; las implementaciones reales copian el archivo
     * a trozos, sin volver a cargarlo en memoria.
     */
    suspend fun saveFile(fileName: String, contentType: String, sourcePath: String): String =
        save(fileName, contentType, readAudioFile(sourcePath))

    suspend fun save(fileName: String, contentType: String, audio: ExtractedAudio): String {
        val path = audio.filePath
        return if (path != null) {
            saveFile(fileName, contentType, path)
        } else {
            save(fileName, contentType, audio.bytes ?: error("La extracción no contiene audio."))
        }
    }
}

package com.dev.yoump3.services

/**
 * Extracción terminada, en memoria o en disco.
 *
 * El endpoint binario escribe el MP3 en `cacheDir` y guarda solo su ruta aquí: ni el reproductor ni
 * el guardador necesitan volver a traer el audio al heap. El constructor con `ByteArray` se conserva
 * para el endpoint base64 legado y para los tests que construyen el audio a mano.
 *
 * [wipe] limpia el buffer en el primer caso y borra el temporal en el segundo. Se invoca en cuanto
 * se sale de la pantalla del reproductor.
 */
class ExtractedAudio(
    val bytes: ByteArray? = null,
    val filePath: String? = null,
    val sizeBytes: Long = bytes?.size?.toLong() ?: 0L
) {
    private var wiped = false

    companion object {
        fun fromFile(path: String, sizeBytes: Long): ExtractedAudio =
            ExtractedAudio(filePath = path, sizeBytes = sizeBytes)
    }

    fun wipe() {
        if (wiped) return
        bytes?.fill(0)
        filePath?.let(::deleteAudioFile)
        wiped = true
    }
}

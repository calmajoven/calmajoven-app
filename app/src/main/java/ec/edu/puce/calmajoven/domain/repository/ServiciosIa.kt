package ec.edu.puce.calmajoven.domain.repository

/*
 * Contratos de la IA en el dispositivo. El dominio no sabe que detrás está ML Kit:
 * en las pruebas se sustituyen por implementaciones falsas.
 */

interface TraductorTexto {
    /** Traduce del inglés al español en el teléfono. Null si el modelo aún no está disponible. */
    suspend fun traducirAlEspanol(texto: String): String?
}

interface SugeridorRespuestas {
    /** Respuestas cortas sugeridas para un mensaje recibido en inglés, ya traducidas al español. */
    suspend fun sugerir(mensajeRecibido: String): List<String>
}

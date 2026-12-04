package ec.edu.puce.calmajoven.domain.model

/** Objeto que el modelo en el dispositivo encontró en una foto, con su nombre ya en español. */
data class ObjetoReconocido(val nombre: String, val confianza: Float)

sealed interface ResultadoReconocimiento {
    data class Exito(val objetos: List<ObjetoReconocido>) : ResultadoReconocimiento
    /** La imagen no se pudo leer (archivo borrado, formato no soportado). */
    data object ImagenIlegible : ResultadoReconocimiento
    /** El modelo falló al procesar la imagen. */
    data object ErrorModelo : ResultadoReconocimiento
}

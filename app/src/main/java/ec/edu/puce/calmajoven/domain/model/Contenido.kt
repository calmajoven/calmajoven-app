package ec.edu.puce.calmajoven.domain.model

/** Pregunta corta sobre el día; responder «sí» suma un punto al test. Llega del servidor de contenido. */
data class PreguntaDia(val id: Long, val texto: String)

/** Consejo de bienestar publicado en inglés; la traducción se hace y se guarda en el teléfono. */
data class Consejo(val id: Long, val textoOriginal: String, val textoTraducido: String?)

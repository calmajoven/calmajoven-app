package ec.edu.puce.calmajoven.domain.model

/**
 * Modelos de negocio puros e inmutables. No dependen de Android, Room ni Retrofit:
 * la capa de datos los traduce desde y hacia entidades y DTOs.
 */

/** Resultado de un test. `id = 0` mientras no se haya guardado en la base local. */
data class EvaluacionEmocional(
    val id: Long = 0,
    val apodo: String,
    val edad: Int?,
    val puntaje: Int,
    val diagnostico: NivelEstres,
    val fechaRegistro: Long,
    /** Horas dormidas la noche anterior; null si el usuario no respondió. */
    val horasSueno: Double? = null,
    /** Puntos que sumaron las preguntas del día (ya incluidos en [puntaje]). */
    val puntosDia: Int = 0
) {
    val suenoInsuficiente: Boolean get() = horasSueno != null && horasSueno < UMBRAL_SUENO_BAJO

    companion object {
        val RANGO_SUENO = 0.0..24.0
        const val UMBRAL_SUENO_BAJO = 6.0
    }
}

data class EjercicioRespiracion(
    val id: Long,
    val titulo: String,
    val descripcion: String,
    val pasos: String,
    val duracionMinutos: Int,
    val nivelRecomendado: NivelEstres?
)

/** Ejercicios ordenados para el usuario según su último diagnóstico (null si aún no hizo el test). */
data class EjerciciosParaTi(
    val ultimoNivel: NivelEstres?,
    val ejercicios: List<EjercicioRespiracion>
)

data class LineaAyuda(
    val id: Long,
    val nombre: String,
    val telefono: String,
    val descripcion: String,
    val esPrincipal: Boolean
)

data class PsicologoVoluntario(
    val id: Long,
    val nombre: String,
    val especialidad: String,
    val horario: String,
    val modalidad: String,
    val ciudad: String,
    val descripcion: String,
    val disponible: Boolean,
    /** Enlace https del chat externo del voluntario; null si no tiene. */
    val enlaceChat: String? = null
)

/** Detalle de un voluntario indicando si viene fresco del servidor o de la copia local. */
data class DetallePsicologo(
    val psicologo: PsicologoVoluntario,
    val actualizadoDesdeServidor: Boolean
)

data class SolicitudChat(
    val id: String? = null,
    val psicologoId: Long,
    val apodo: String,
    val mensaje: String,
    val estado: EstadoSolicitud = EstadoSolicitud.PENDIENTE,
    val fechaCreacion: Long
)

enum class EstadoSolicitud { PENDIENTE, ACEPTADA, CANCELADA }

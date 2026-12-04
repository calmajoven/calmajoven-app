package ec.edu.puce.calmajoven.data.remote.dto

import kotlinx.serialization.Serializable

/*
 * DTOs inmutables del JSON del servidor. Los campos usan camelCase y el id es texto porque
 * así responde MockAPI; el mapper lo convierte a Long. Los valores por defecto evitan que un
 * campo ausente rompa el parseo.
 */

@Serializable
data class PsicologoDto(
    val id: String,
    val nombre: String,
    val especialidad: String = "",
    val horario: String = "",
    val modalidad: String = "",
    val ciudad: String = "",
    val descripcion: String = "",
    val disponible: Boolean = true,
    val enlaceChat: String? = null
)

@Serializable
data class SolicitudChatDto(
    val id: String? = null,
    val psicologoId: String,
    val apodo: String = "",
    val mensaje: String,
    val estado: String = "PENDIENTE",
    val fechaCreacion: Long = 0
)

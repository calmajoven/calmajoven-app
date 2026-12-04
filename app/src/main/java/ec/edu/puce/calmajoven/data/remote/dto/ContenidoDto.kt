package ec.edu.puce.calmajoven.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class PreguntaDiaDto(
    val id: Long,
    val texto: String,
    val orden: Int = 0,
    val activa: Boolean = true
)

@Serializable
data class ConsejoDto(
    val id: Long,
    val texto: String,
    val idioma: String = "en"
)

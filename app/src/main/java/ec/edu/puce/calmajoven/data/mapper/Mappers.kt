package ec.edu.puce.calmajoven.data.mapper

import ec.edu.puce.calmajoven.data.local.entity.ConsejoEntity
import ec.edu.puce.calmajoven.data.local.entity.EjercicioEntity
import ec.edu.puce.calmajoven.data.local.entity.EvaluacionEntity
import ec.edu.puce.calmajoven.data.local.entity.LineaAyudaEntity
import ec.edu.puce.calmajoven.data.local.entity.PreguntaDiaEntity
import ec.edu.puce.calmajoven.data.local.entity.PsicologoEntity
import ec.edu.puce.calmajoven.data.remote.dto.ConsejoDto
import ec.edu.puce.calmajoven.data.remote.dto.PreguntaDiaDto
import ec.edu.puce.calmajoven.data.remote.dto.PsicologoDto
import ec.edu.puce.calmajoven.data.remote.dto.SolicitudChatDto
import ec.edu.puce.calmajoven.domain.model.Consejo
import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EstadoSolicitud
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.domain.model.PreguntaDia
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.model.SolicitudChat

// Traducciones entre capas. Un código desconocido nunca lanza excepción: se usa un valor seguro.

fun EvaluacionEntity.aDominio() = EvaluacionEmocional(
    id = id,
    apodo = apodo,
    edad = edad,
    puntaje = puntaje,
    diagnostico = NivelEstres.desdeCodigo(diagnostico) ?: NivelEstres.desdePuntaje(puntaje),
    fechaRegistro = fechaRegistro,
    horasSueno = horasSueno,
    puntosDia = puntosDia
)

fun EvaluacionEmocional.aEntidad() = EvaluacionEntity(
    id = id,
    apodo = apodo,
    edad = edad,
    puntaje = puntaje,
    diagnostico = diagnostico.codigo,
    recomendacion = diagnostico.codigo,
    fechaRegistro = fechaRegistro,
    horasSueno = horasSueno,
    puntosDia = puntosDia
)

fun EjercicioEntity.aDominio() = EjercicioRespiracion(
    id = id,
    titulo = titulo,
    descripcion = descripcion,
    pasos = pasos,
    duracionMinutos = duracionMinutos,
    nivelRecomendado = NivelEstres.desdeCodigo(nivelRecomendado)
)

fun LineaAyudaEntity.aDominio() = LineaAyuda(
    id = id,
    nombre = nombre,
    telefono = telefono,
    descripcion = descripcion,
    esPrincipal = esPrincipal
)

fun PsicologoEntity.aDominio() = PsicologoVoluntario(
    id = id,
    nombre = nombre,
    especialidad = especialidad,
    horario = horario,
    modalidad = modalidad,
    ciudad = ciudad,
    descripcion = descripcion,
    disponible = disponible,
    enlaceChat = enlaceChat
)

/** Devuelve null si el servidor envía un id no numérico: ese registro se descarta. */
fun PsicologoDto.aEntidad(sincronizadoEn: Long): PsicologoEntity? {
    val idNumerico = id.trim().toLongOrNull() ?: return null
    return PsicologoEntity(
        id = idNumerico,
        nombre = nombre.trim(),
        especialidad = especialidad.trim(),
        horario = horario.trim(),
        modalidad = modalidad.trim(),
        ciudad = ciudad.trim(),
        descripcion = descripcion.trim(),
        disponible = disponible,
        sincronizadoEn = sincronizadoEn,
        enlaceChat = enlaceSeguro(enlaceChat)
    )
}

/** Solo se aceptan enlaces https: un http o un esquema raro (javascript:, intent:) se descarta. */
internal fun enlaceSeguro(enlace: String?): String? =
    enlace?.trim()?.takeIf { it.startsWith("https://") && it.length > "https://".length }

fun PreguntaDiaEntity.aDominio() = PreguntaDia(id = id, texto = texto)

fun ConsejoEntity.aDominio() = Consejo(id = id, textoOriginal = textoOriginal, textoTraducido = textoTraducido)

/** Las preguntas desactivadas en el servidor no llegan a la app. */
fun List<PreguntaDiaDto>.aEntidadesActivas() = filter { it.activa && it.texto.isNotBlank() }
    .map { PreguntaDiaEntity(id = it.id, texto = it.texto.trim(), orden = it.orden) }

fun ConsejoDto.aEntidad() = ConsejoEntity(
    id = id,
    textoOriginal = texto.trim(),
    // Un consejo publicado ya en español no necesita traducción.
    textoTraducido = if (idioma.equals("es", ignoreCase = true)) texto.trim() else null
)

fun SolicitudChat.aDto() = SolicitudChatDto(
    id = id,
    psicologoId = psicologoId.toString(),
    apodo = apodo,
    mensaje = mensaje,
    estado = estado.name,
    fechaCreacion = fechaCreacion
)

fun SolicitudChatDto.aDominio() = SolicitudChat(
    id = id,
    psicologoId = psicologoId.toLongOrNull() ?: 0,
    apodo = apodo,
    mensaje = mensaje,
    estado = EstadoSolicitud.entries.firstOrNull { it.name == estado } ?: EstadoSolicitud.PENDIENTE,
    fechaCreacion = fechaCreacion
)

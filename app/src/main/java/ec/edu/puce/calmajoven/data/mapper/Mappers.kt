package ec.edu.puce.calmajoven.data.mapper

import ec.edu.puce.calmajoven.data.local.entity.EjercicioEntity
import ec.edu.puce.calmajoven.data.local.entity.EvaluacionEntity
import ec.edu.puce.calmajoven.data.local.entity.LineaAyudaEntity
import ec.edu.puce.calmajoven.data.local.entity.PsicologoEntity
import ec.edu.puce.calmajoven.data.remote.dto.PsicologoDto
import ec.edu.puce.calmajoven.data.remote.dto.SolicitudChatDto
import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EstadoSolicitud
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.model.NivelEstres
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
    horasSueno = horasSueno
)

fun EvaluacionEmocional.aEntidad() = EvaluacionEntity(
    id = id,
    apodo = apodo,
    edad = edad,
    puntaje = puntaje,
    diagnostico = diagnostico.codigo,
    recomendacion = diagnostico.codigo,
    fechaRegistro = fechaRegistro,
    horasSueno = horasSueno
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
    disponible = disponible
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
        sincronizadoEn = sincronizadoEn
    )
}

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

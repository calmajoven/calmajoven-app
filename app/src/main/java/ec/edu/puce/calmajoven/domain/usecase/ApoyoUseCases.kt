package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.DetallePsicologo
import ec.edu.puce.calmajoven.domain.model.ErrorValidacion
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.model.SolicitudChat
import ec.edu.puce.calmajoven.domain.repository.LineaAyudaRepository
import ec.edu.puce.calmajoven.domain.repository.PsicologoRepository
import kotlinx.coroutines.flow.Flow

class ObtenerLineasAyudaUseCase(private val repositorio: LineaAyudaRepository) {
    operator fun invoke(): Flow<List<LineaAyuda>> = repositorio.observarLineas()
}

class ObtenerPsicologosUseCase(private val repositorio: PsicologoRepository) {
    operator fun invoke(soloDisponibles: Boolean = false): Flow<List<PsicologoVoluntario>> =
        repositorio.observarPsicologos(soloDisponibles)
}

class SincronizarPsicologosUseCase(private val repositorio: PsicologoRepository) {
    suspend operator fun invoke(): Resultado<Int> = repositorio.sincronizar()
}

class ObtenerDetallePsicologoUseCase(private val repositorio: PsicologoRepository) {
    suspend operator fun invoke(id: Long): Resultado<DetallePsicologo> = repositorio.obtenerDetalle(id)
}

sealed interface ResultadoSolicitud {
    data class Enviada(val solicitud: SolicitudChat) : ResultadoSolicitud
    data class Invalida(val error: ErrorValidacion) : ResultadoSolicitud
    data class Fallida(val resultado: Resultado.Fallo) : ResultadoSolicitud
}

class SolicitarChatUseCase(
    private val repositorio: PsicologoRepository,
    private val reloj: () -> Long = System::currentTimeMillis
) {
    suspend operator fun invoke(psicologoId: Long, apodo: String, mensaje: String): ResultadoSolicitud {
        val texto = mensaje.trim()
        if (texto.isEmpty()) return ResultadoSolicitud.Invalida(ErrorValidacion.MENSAJE_REQUERIDO)
        val solicitud = SolicitudChat(
            psicologoId = psicologoId,
            apodo = apodo.trim().take(EvaluarEstresUseCase.MAX_APODO),
            mensaje = texto.take(MAX_MENSAJE),
            fechaCreacion = reloj()
        )
        return when (val resultado = repositorio.solicitarChat(solicitud)) {
            is Resultado.Exito -> ResultadoSolicitud.Enviada(resultado.datos)
            is Resultado.Fallo -> ResultadoSolicitud.Fallida(resultado)
        }
    }

    companion object {
        const val MAX_MENSAJE = 280
    }
}

class CancelarSolicitudUseCase(private val repositorio: PsicologoRepository) {
    suspend operator fun invoke(id: String): Resultado<Unit> = repositorio.cancelarSolicitud(id)
}

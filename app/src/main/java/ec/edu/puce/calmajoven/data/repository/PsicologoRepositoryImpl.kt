package ec.edu.puce.calmajoven.data.repository

import ec.edu.puce.calmajoven.data.local.dao.PsicologoDao
import ec.edu.puce.calmajoven.data.mapper.aDominio
import ec.edu.puce.calmajoven.data.mapper.aDto
import ec.edu.puce.calmajoven.data.mapper.aEntidad
import ec.edu.puce.calmajoven.data.remote.CalmaJovenApiService
import ec.edu.puce.calmajoven.data.remote.llamadaSegura
import ec.edu.puce.calmajoven.domain.model.DetallePsicologo
import ec.edu.puce.calmajoven.domain.model.ErrorRed
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.model.SolicitudChat
import ec.edu.puce.calmajoven.domain.repository.PsicologoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/**
 * Offline-first: la UI solo observa Room. La red (Retrofit) actualiza Room de forma
 * asíncrona; si falla, la copia local sigue visible y el error se informa como dato.
 */
class PsicologoRepositoryImpl(
    private val api: CalmaJovenApiService,
    private val dao: PsicologoDao,
    private val io: CoroutineDispatcher,
    private val reloj: () -> Long = System::currentTimeMillis
) : PsicologoRepository {

    override fun observarPsicologos(soloDisponibles: Boolean): Flow<List<PsicologoVoluntario>> =
        (if (soloDisponibles) dao.observarDisponibles() else dao.observarTodos())
            .map { lista -> lista.map { it.aDominio() } }
            .flowOn(io)

    override suspend fun sincronizar(): Resultado<Int> {
        val dtos = when (val respuesta = llamadaSegura(io) { api.obtenerPsicologos() }) {
            is Resultado.Exito -> respuesta.datos
            is Resultado.Fallo -> return respuesta
        }
        val ahora = reloj()
        val entidades = dtos.mapNotNull { it.aEntidad(ahora) }
        withContext(io) { dao.reemplazarTodos(entidades) }
        return Resultado.Exito(entidades.size)
    }

    override suspend fun obtenerDetalle(id: Long): Resultado<DetallePsicologo> {
        return when (val respuesta = llamadaSegura(io) { api.obtenerPsicologo(id.toString()) }) {
            is Resultado.Exito -> {
                val entidad = respuesta.datos.aEntidad(reloj())
                    ?: return Resultado.Fallo(ErrorRed.Desconocido)
                withContext(io) { dao.guardar(entidad) }
                Resultado.Exito(DetallePsicologo(entidad.aDominio(), actualizadoDesdeServidor = true))
            }
            is Resultado.Fallo -> {
                val enCache = withContext(io) { dao.obtenerPorId(id) }
                if (enCache != null && respuesta.error != ErrorRed.NoEncontrado) {
                    Resultado.Exito(DetallePsicologo(enCache.aDominio(), actualizadoDesdeServidor = false))
                } else {
                    respuesta
                }
            }
        }
    }

    override suspend fun solicitarChat(solicitud: SolicitudChat): Resultado<SolicitudChat> =
        when (val respuesta = llamadaSegura(io) { api.crearSolicitud(solicitud.aDto()) }) {
            is Resultado.Exito -> Resultado.Exito(respuesta.datos.aDominio())
            is Resultado.Fallo -> respuesta
        }

    /** DELETE idempotente: si el servidor ya no tiene la solicitud (404), queda cancelada igual. */
    override suspend fun cancelarSolicitud(id: String): Resultado<Unit> =
        when (val respuesta = llamadaSegura(io) { api.eliminarSolicitud(id) }) {
            is Resultado.Exito -> Resultado.Exito(Unit)
            is Resultado.Fallo ->
                if (respuesta.error == ErrorRed.NoEncontrado) Resultado.Exito(Unit) else respuesta
        }
}

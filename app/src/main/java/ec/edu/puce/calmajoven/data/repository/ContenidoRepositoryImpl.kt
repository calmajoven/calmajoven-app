package ec.edu.puce.calmajoven.data.repository

import ec.edu.puce.calmajoven.data.local.dao.ContenidoDao
import ec.edu.puce.calmajoven.data.mapper.aDominio
import ec.edu.puce.calmajoven.data.mapper.aEntidad
import ec.edu.puce.calmajoven.data.mapper.aEntidadesActivas
import ec.edu.puce.calmajoven.data.remote.ContenidoApiService
import ec.edu.puce.calmajoven.data.remote.llamadaSegura
import ec.edu.puce.calmajoven.domain.model.Consejo
import ec.edu.puce.calmajoven.domain.model.PreguntaDia
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.repository.ContenidoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

/** Offline-first, igual que el directorio: la UI observa Room y la red solo actualiza la copia. */
class ContenidoRepositoryImpl(
    private val api: ContenidoApiService,
    private val dao: ContenidoDao,
    private val io: CoroutineDispatcher
) : ContenidoRepository {

    override fun observarPreguntas(): Flow<List<PreguntaDia>> =
        dao.observarPreguntas().map { lista -> lista.map { it.aDominio() } }.flowOn(io)

    override fun observarConsejos(): Flow<List<Consejo>> =
        dao.observarConsejos().map { lista -> lista.map { it.aDominio() } }.flowOn(io)

    override suspend fun sincronizar(): Resultado<Unit> {
        val preguntas = when (val r = llamadaSegura(io) { api.obtenerPreguntas() }) {
            is Resultado.Exito -> r.datos.aEntidadesActivas()
            is Resultado.Fallo -> return r
        }
        val consejos = when (val r = llamadaSegura(io) { api.obtenerConsejos() }) {
            is Resultado.Exito -> r.datos.filter { it.texto.isNotBlank() }.map { it.aEntidad() }
            is Resultado.Fallo -> return r
        }
        // Una respuesta vacía no borra la copia local: la app nunca se queda sin contenido.
        if (preguntas.isEmpty() || consejos.isEmpty()) return Resultado.Exito(Unit)
        withContext(io) { dao.reemplazar(preguntas, consejos) }
        return Resultado.Exito(Unit)
    }

    override suspend fun guardarTraduccion(consejoId: Long, texto: String) =
        withContext(io) { dao.guardarTraduccion(consejoId, texto) }
}

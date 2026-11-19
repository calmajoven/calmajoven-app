package ec.edu.puce.calmajoven.data.repository

import ec.edu.puce.calmajoven.data.local.dao.EjercicioDao
import ec.edu.puce.calmajoven.data.local.dao.EvaluacionDao
import ec.edu.puce.calmajoven.data.local.dao.LineaAyudaDao
import ec.edu.puce.calmajoven.data.mapper.aDominio
import ec.edu.puce.calmajoven.data.mapper.aEntidad
import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.repository.EjercicioRepository
import ec.edu.puce.calmajoven.domain.repository.EvaluacionRepository
import ec.edu.puce.calmajoven.domain.repository.LineaAyudaRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class EvaluacionRepositoryImpl(
    private val dao: EvaluacionDao,
    private val io: CoroutineDispatcher
) : EvaluacionRepository {

    override fun observarHistorial(): Flow<List<EvaluacionEmocional>> =
        dao.observarTodas().map { lista -> lista.map { it.aDominio() } }.flowOn(io)

    override fun observarUltima(): Flow<EvaluacionEmocional?> =
        dao.observarUltima().map { it?.aDominio() }.flowOn(io)

    override suspend fun obtenerPorId(id: Long): EvaluacionEmocional? =
        withContext(io) { dao.obtenerPorId(id)?.aDominio() }

    override suspend fun guardar(evaluacion: EvaluacionEmocional): Long =
        withContext(io) { dao.insertar(evaluacion.copy(id = 0).aEntidad()) }

    override suspend fun eliminar(id: Long) = withContext(io) { dao.eliminar(id) }
}

class EjercicioRepositoryImpl(
    private val dao: EjercicioDao,
    private val io: CoroutineDispatcher
) : EjercicioRepository {
    override fun observarEjercicios(): Flow<List<EjercicioRespiracion>> =
        dao.observarTodos().map { lista -> lista.map { it.aDominio() } }.flowOn(io)
}

class LineaAyudaRepositoryImpl(
    private val dao: LineaAyudaDao,
    private val io: CoroutineDispatcher
) : LineaAyudaRepository {
    override fun observarLineas(): Flow<List<LineaAyuda>> =
        dao.observarTodas().map { lista -> lista.map { it.aDominio() } }.flowOn(io)
}

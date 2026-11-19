package ec.edu.puce.calmajoven.fakes

import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.repository.EjercicioRepository
import ec.edu.puce.calmajoven.domain.repository.EvaluacionRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Sustituye Dispatchers.Main (Looper de Android) por un dispatcher de pruebas. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = kotlinx.coroutines.Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = kotlinx.coroutines.Dispatchers.resetMain()
}

/** Repositorio en memoria que imita a Room: autogenera ids y emite cambios por Flow. */
class EvaluacionRepositoryFake : EvaluacionRepository {
    private val datos = MutableStateFlow<List<EvaluacionEmocional>>(emptyList())
    private var siguienteId = 1L

    override fun observarHistorial(): Flow<List<EvaluacionEmocional>> =
        datos.map { lista -> lista.sortedByDescending { it.fechaRegistro } }

    override fun observarUltima(): Flow<EvaluacionEmocional?> =
        datos.map { lista -> lista.maxByOrNull { it.fechaRegistro } }

    override suspend fun obtenerPorId(id: Long) = datos.value.firstOrNull { it.id == id }

    override suspend fun guardar(evaluacion: EvaluacionEmocional): Long {
        val id = siguienteId++
        datos.value = datos.value + evaluacion.copy(id = id)
        return id
    }

    override suspend fun eliminar(id: Long) {
        datos.value = datos.value.filterNot { it.id == id }
    }
}

class EjercicioRepositoryFake(lista: List<EjercicioRespiracion>) : EjercicioRepository {
    private val datos = MutableStateFlow(lista)
    override fun observarEjercicios(): Flow<List<EjercicioRespiracion>> = datos
}

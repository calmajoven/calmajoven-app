package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.domain.usecase.EliminarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.FiltrarHistorialUseCase
import ec.edu.puce.calmajoven.domain.usecase.GuardarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerConsejoDelDiaUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerEjerciciosRecomendadosUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerHistorialUseCase
import ec.edu.puce.calmajoven.domain.usecase.TraducirConsejoUseCase
import ec.edu.puce.calmajoven.fakes.ContenidoRepositoryFake
import ec.edu.puce.calmajoven.fakes.EjercicioRepositoryFake
import ec.edu.puce.calmajoven.fakes.EvaluacionRepositoryFake
import ec.edu.puce.calmajoven.fakes.MainDispatcherRule
import ec.edu.puce.calmajoven.fakes.TraductorFake
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class GuiasViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val evaluaciones = EvaluacionRepositoryFake()
    private val ejercicios = EjercicioRepositoryFake(
        listOf(
            EjercicioRespiracion(1, "Respirar 4 Tiempos", "", "", 2, NivelEstres.MODERADO),
            EjercicioRespiracion(2, "Anclaje", "", "", 3, NivelEstres.ALTO)
        )
    )

    private fun crear(handle: SavedStateHandle = SavedStateHandle()): GuiasViewModel {
        val contenido = ContenidoRepositoryFake()
        val dispatcher = mainDispatcherRule.dispatcher
        return GuiasViewModel(
            savedStateHandle = handle,
            obtenerEjercicios = ObtenerEjerciciosRecomendadosUseCase(ejercicios, evaluaciones, dispatcher),
            obtenerHistorial = ObtenerHistorialUseCase(evaluaciones),
            filtrarHistorial = FiltrarHistorialUseCase(dispatcher),
            eliminarEvaluacion = EliminarEvaluacionUseCase(evaluaciones),
            guardarEvaluacion = GuardarEvaluacionUseCase(evaluaciones),
            obtenerConsejo = ObtenerConsejoDelDiaUseCase(contenido),
            traducirConsejo = TraducirConsejoUseCase(contenido, TraductorFake()),
            computo = dispatcher
        )
    }

    private suspend fun guardar(fecha: Long, nivel: NivelEstres) = evaluaciones.guardar(
        EvaluacionEmocional(apodo = "", edad = null, puntaje = 5, diagnostico = nivel, fechaRegistro = fecha)
    )

    @Test
    fun elFiltroLlegaProcesadoAlEstadoYSobreviveAlProceso() = runTest {
        guardar(1, NivelEstres.CALMA)
        guardar(2, NivelEstres.ALTO)
        guardar(3, NivelEstres.ALTO)
        val handle = SavedStateHandle()
        val vm = crear(handle)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }

        vm.onFiltroNivelChange(NivelEstres.ALTO)
        val estado = vm.uiState.value
        assertEquals(NivelEstres.ALTO, estado.filtroNivel)
        assertEquals(listOf(3L, 2L), estado.historial.map { it.fechaRegistro })
        assertEquals(3, estado.totalHistorial)
        assertEquals(2, estado.conteoPorNivel[NivelEstres.ALTO])

        val restaurado = crear(handle)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { restaurado.uiState.collect() }
        assertEquals(NivelEstres.ALTO, restaurado.uiState.value.filtroNivel)

        vm.onFiltroNivelChange(null)
        assertNull(vm.uiState.value.filtroNivel)
        assertEquals(3, vm.uiState.value.historial.size)
    }

    @Test
    fun losRecomendadosSeCalculanEnElViewModel() = runTest {
        guardar(1, NivelEstres.ALTO)
        val vm = crear()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals(setOf(2L), vm.uiState.value.idsRecomendados)
    }
}

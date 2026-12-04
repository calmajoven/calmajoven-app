package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.usecase.ObtenerLineasAyudaUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerPsicologosUseCase
import ec.edu.puce.calmajoven.domain.usecase.SincronizarPsicologosUseCase
import ec.edu.puce.calmajoven.fakes.LineaAyudaRepositoryFake
import ec.edu.puce.calmajoven.fakes.MainDispatcherRule
import ec.edu.puce.calmajoven.fakes.PsicologoRepositoryFake
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class ApoyoViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = PsicologoRepositoryFake(
        listOf(psicologo(1, disponible = true), psicologo(2, disponible = false), psicologo(3, disponible = true))
    )

    private fun crear(handle: SavedStateHandle = SavedStateHandle()) = ApoyoViewModel(
        savedStateHandle = handle,
        obtenerLineas = ObtenerLineasAyudaUseCase(LineaAyudaRepositoryFake()),
        obtenerPsicologos = ObtenerPsicologosUseCase(repositorio),
        sincronizarPsicologos = SincronizarPsicologosUseCase(repositorio),
        computo = mainDispatcherRule.dispatcher
    )

    @Test
    fun switchFiltraSoloLosDisponibles() = runTest {
        val vm = crear()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect() }
        assertEquals(3, vm.uiState.value.psicologos.size)

        vm.onSoloDisponiblesChange(true)
        assertTrue(vm.uiState.value.soloDisponibles)
        assertEquals(listOf(1L, 3L), vm.uiState.value.psicologos.map { it.id })

        vm.onSoloDisponiblesChange(false)
        assertEquals(3, vm.uiState.value.psicologos.size)
    }

    @Test
    fun filtroSobreviveALaMuerteDelProceso() = runTest {
        val handle = SavedStateHandle()
        crear(handle).onSoloDisponiblesChange(true)

        // El sistema restaura el mismo SavedStateHandle en el ViewModel nuevo.
        val restaurado = crear(handle)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { restaurado.uiState.collect() }
        assertTrue(restaurado.uiState.value.soloDisponibles)
        assertEquals(2, restaurado.uiState.value.psicologos.size)
    }

    private fun psicologo(id: Long, disponible: Boolean) = PsicologoVoluntario(
        id = id,
        nombre = "Voluntario $id",
        especialidad = "Ansiedad",
        horario = "Lun-Vie",
        modalidad = "Virtual",
        ciudad = "Quito",
        descripcion = "",
        disponible = disponible
    )
}

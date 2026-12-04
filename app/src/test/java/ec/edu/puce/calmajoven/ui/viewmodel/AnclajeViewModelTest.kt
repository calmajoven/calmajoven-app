package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.ObjetoReconocido
import ec.edu.puce.calmajoven.domain.model.ResultadoReconocimiento
import ec.edu.puce.calmajoven.domain.usecase.ReconocerObjetosUseCase
import ec.edu.puce.calmajoven.fakes.MainDispatcherRule
import ec.edu.puce.calmajoven.fakes.ReconocedorFake
import ec.edu.puce.calmajoven.ui.state.EstadoReconocimiento
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AnclajeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val objetos = listOf("Mesa", "Planta", "Ventana").map { ObjetoReconocido(it, 0.9f) }
    private val reconocedor = ReconocedorFake(ResultadoReconocimiento.Exito(objetos))

    private fun crear(handle: SavedStateHandle = SavedStateHandle()) =
        AnclajeViewModel(handle, ReconocerObjetosUseCase(reconocedor))

    @Test
    fun alElegirFotoMuestraLosObjetosYCuentaLosNombrados() {
        val vm = crear()
        vm.onImagenSeleccionada("content://foto")
        assertEquals(EstadoReconocimiento.Listo(listOf("Mesa", "Planta", "Ventana")), vm.uiState.value.reconocimiento)
        assertEquals(3, vm.uiState.value.meta)

        listOf("Mesa", "Planta", "Ventana").forEach(vm::onObjetoNombrado)
        assertTrue(vm.uiState.value.pasoCompletado)

        vm.onObjetoNombrado("Mesa")
        assertEquals(setOf("Planta", "Ventana"), vm.uiState.value.nombrados)
    }

    @Test
    fun resultadoYMarcasSobrevivenALaMuerteDelProceso() {
        val handle = SavedStateHandle()
        crear(handle).apply {
            onImagenSeleccionada("content://foto")
            onObjetoNombrado("Planta")
        }
        reconocedor.llamadas = 0

        val restaurado = crear(handle)
        assertEquals(setOf("Planta"), restaurado.uiState.value.nombrados)
        assertTrue(restaurado.uiState.value.reconocimiento is EstadoReconocimiento.Listo)
        // No vuelve a ejecutar el modelo: el resultado ya estaba guardado.
        assertEquals(0, reconocedor.llamadas)
    }

    @Test
    fun siMurioDuranteElAnalisisLoRepiteAlVolver() {
        val handle = SavedStateHandle(mapOf(AnclajeViewModel.KEY_URI to "content://foto"))
        val vm = crear(handle)
        assertEquals(1, reconocedor.llamadas)
        assertTrue(vm.uiState.value.reconocimiento is EstadoReconocimiento.Listo)
    }

    @Test
    fun imagenIlegibleMuestraErrorAmigable() {
        val vm = AnclajeViewModel(
            SavedStateHandle(),
            ReconocerObjetosUseCase(ReconocedorFake(ResultadoReconocimiento.ImagenIlegible))
        )
        vm.onImagenSeleccionada("content://borrada")
        assertEquals(EstadoReconocimiento.Error(R.string.anclaje_error_imagen), vm.uiState.value.reconocimiento)
    }
}

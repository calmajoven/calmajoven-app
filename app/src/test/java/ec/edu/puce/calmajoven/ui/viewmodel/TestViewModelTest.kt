package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.domain.usecase.EvaluarEstresUseCase
import ec.edu.puce.calmajoven.domain.usecase.GuardarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.model.PreguntaDia
import ec.edu.puce.calmajoven.domain.usecase.ObtenerPreguntasDiaUseCase
import ec.edu.puce.calmajoven.domain.usecase.SincronizarContenidoUseCase
import ec.edu.puce.calmajoven.fakes.ContenidoRepositoryFake
import ec.edu.puce.calmajoven.fakes.EvaluacionRepositoryFake
import ec.edu.puce.calmajoven.fakes.MainDispatcherRule
import ec.edu.puce.calmajoven.ui.state.DiagnosticoUiState
import ec.edu.puce.calmajoven.ui.state.OpcionRapida
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class TestViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val repositorio = EvaluacionRepositoryFake()
    private val contenido = ContenidoRepositoryFake(
        preguntas = listOf(PreguntaDia(1, "¿Dormiste mal?"), PreguntaDia(2, "¿Discutiste con alguien?"))
    )

    private fun crear(handle: SavedStateHandle = SavedStateHandle()) = TestViewModel(
        savedStateHandle = handle,
        evaluarEstres = EvaluarEstresUseCase(reloj = { 1_000L }),
        guardarEvaluacion = GuardarEvaluacionUseCase(repositorio),
        obtenerEvaluacion = ObtenerEvaluacionUseCase(repositorio),
        obtenerPreguntas = ObtenerPreguntasDiaUseCase(contenido),
        sincronizarContenido = SincronizarContenidoUseCase(contenido)
    )

    @Test
    fun sinRespuestaEmiteErrorAmigable() {
        val vm = crear()
        vm.evaluar()
        assertEquals(DiagnosticoUiState.Error(R.string.error_nivel_requerido), vm.uiState.value)
    }

    @Test
    fun validacionEnTiempoReal() {
        val vm = crear()
        vm.onRespuestaChange("12")
        assertEquals(R.string.error_nivel_rango, vm.formulario.value.errorRespuesta)
        vm.onRespuestaChange("7")
        assertNull(vm.formulario.value.errorRespuesta)
    }

    @Test
    fun entradasNoNumericasSeDescartan() {
        val vm = crear()
        vm.onRespuestaChange("a7b")
        vm.onEdadChange("1x8y9")
        assertEquals("7", vm.formulario.value.respuestaTexto)
        assertEquals("18", vm.formulario.value.edadTexto)
    }

    @Test
    fun evaluacionValidaSeGuardaEnElRepositorio() = runTest {
        val handle = SavedStateHandle()
        val vm = crear(handle)
        vm.onOpcionRapida(OpcionRapida.MEDIO)
        vm.evaluar()

        val estado = vm.uiState.value as DiagnosticoUiState.Success
        assertEquals(NivelEstres.MODERADO, estado.evaluacion.diagnostico)
        assertEquals(1L, estado.evaluacion.id)
        assertEquals(1, repositorio.observarHistorial().first().size)
        assertEquals(1L, handle.get<Long>(TestViewModel.KEY_ULTIMO_ID))
    }

    @Test
    fun formularioSobreviveALaMuerteDelProceso() {
        val handle = SavedStateHandle()
        crear(handle).apply {
            onApodoChange("Sol")
            onEdadChange("17")
            onOpcionRapida(OpcionRapida.ALTO)
        }
        val restaurado = crear(handle).formulario.value
        assertEquals("Sol", restaurado.apodo)
        assertEquals("17", restaurado.edadTexto)
        assertEquals("9", restaurado.respuestaTexto)
        assertEquals(OpcionRapida.ALTO, restaurado.opcionRapida)
    }

    @Test
    fun resultadoSeRestauraDesdeRoomTrasLaMuerteDelProceso() = runTest {
        val id = repositorio.guardar(
            EvaluacionEmocional(apodo = "", edad = null, puntaje = 8, diagnostico = NivelEstres.ALTO, fechaRegistro = 1L)
        )
        val vm = crear(SavedStateHandle(mapOf(TestViewModel.KEY_ULTIMO_ID to id)))
        val estado = vm.uiState.value as DiagnosticoUiState.Success
        assertEquals(NivelEstres.ALTO, estado.evaluacion.diagnostico)
    }

    @Test
    fun nuevoTestLimpiaFormularioYEstado() {
        val handle = SavedStateHandle()
        val vm = crear(handle)
        vm.onOpcionRapida(OpcionRapida.BAJO)
        vm.evaluar()
        vm.nuevoTest()
        assertEquals(DiagnosticoUiState.Idle, vm.uiState.value)
        assertEquals("", vm.formulario.value.respuestaTexto)
        assertNull(handle.get<Long>(TestViewModel.KEY_ULTIMO_ID))
    }

    @Test
    fun horasDeSuenoSeFiltranValidanYSobrevivenAlProceso() = runTest {
        val handle = SavedStateHandle()
        val vm = crear(handle)
        vm.onHorasSuenoChange("7,5,3h")
        assertEquals("7,53", vm.formulario.value.horasSuenoTexto)
        vm.onHorasSuenoChange("30")
        assertEquals(R.string.error_horas_sueno, vm.formulario.value.errorHorasSueno)

        vm.onHorasSuenoChange("5,5")
        assertNull(vm.formulario.value.errorHorasSueno)
        assertEquals("5,5", crear(handle).formulario.value.horasSuenoTexto)

        vm.onOpcionRapida(OpcionRapida.MEDIO)
        vm.evaluar()
        val guardada = repositorio.observarHistorial().first().single()
        assertEquals(5.5, guardada.horasSueno!!, 0.0)
    }

    @Test
    fun preguntasDelDiaSumanAlPuntajeYSobrevivenAlProceso() = runTest {
        val handle = SavedStateHandle()
        val vm = crear(handle)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.preguntas.collect() }

        vm.onRespuestaChange("6")
        vm.onPreguntaDiaChange(1, true)
        vm.onPreguntaDiaChange(2, true)
        vm.onPreguntaDiaChange(2, false)
        assertEquals(setOf(1L), crear(handle).formulario.value.respuestasDia)

        vm.evaluar()
        val guardada = repositorio.observarHistorial().first().single()
        assertEquals(7, guardada.puntaje)
        assertEquals(1, guardada.puntosDia)
    }

    @Test
    fun sincronizaElContenidoUnaSolaVezPorSesion() {
        val handle = SavedStateHandle()
        crear(handle)
        crear(handle)
        assertEquals(1, contenido.sincronizaciones)
    }
}

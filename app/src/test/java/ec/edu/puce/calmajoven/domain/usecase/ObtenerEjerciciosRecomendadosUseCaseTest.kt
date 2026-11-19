package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.fakes.EjercicioRepositoryFake
import ec.edu.puce.calmajoven.fakes.EvaluacionRepositoryFake
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObtenerEjerciciosRecomendadosUseCaseTest {

    private val ejercicios = listOf(
        EjercicioRespiracion(1, "Respirar 4 Tiempos", "", "", 2, NivelEstres.MODERADO),
        EjercicioRespiracion(2, "Relajación", "", "", 5, NivelEstres.ALTO),
        EjercicioRespiracion(3, "Gratitud", "", "", 3, NivelEstres.CALMA)
    )

    @Test
    fun sinTestPrevioOrdenaPorDuracion() = runTest {
        val caso = ObtenerEjerciciosRecomendadosUseCase(
            EjercicioRepositoryFake(ejercicios),
            EvaluacionRepositoryFake(),
            UnconfinedTestDispatcher(testScheduler)
        )
        val resultado = caso().first()
        assertNull(resultado.ultimoNivel)
        assertEquals(listOf(1L, 3L, 2L), resultado.ejercicios.map { it.id })
    }

    @Test
    fun priorizaLosEjerciciosDelUltimoDiagnostico() = runTest {
        val evaluaciones = EvaluacionRepositoryFake()
        evaluaciones.guardar(
            EvaluacionEmocional(apodo = "", edad = null, puntaje = 9, diagnostico = NivelEstres.ALTO, fechaRegistro = 10L)
        )
        val caso = ObtenerEjerciciosRecomendadosUseCase(
            EjercicioRepositoryFake(ejercicios),
            evaluaciones,
            UnconfinedTestDispatcher(testScheduler)
        )
        val resultado = caso().first()
        assertEquals(NivelEstres.ALTO, resultado.ultimoNivel)
        assertEquals(2L, resultado.ejercicios.first().id)
    }
}

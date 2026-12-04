package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class FiltrarHistorialUseCaseTest {

    private val historial = listOf(
        evaluacion(1, NivelEstres.ALTO),
        evaluacion(2, NivelEstres.CALMA),
        evaluacion(3, NivelEstres.ALTO)
    )

    @Test
    fun filtraPorNivelYCuentaSobreElTotal() = runTest {
        val filtrar = FiltrarHistorialUseCase(StandardTestDispatcher(testScheduler))
        val resultado = filtrar(historial, NivelEstres.ALTO)
        assertEquals(listOf(1L, 3L), resultado.evaluaciones.map { it.id })
        assertEquals(mapOf(NivelEstres.ALTO to 2, NivelEstres.CALMA to 1), resultado.conteoPorNivel)
        assertEquals(3, resultado.total)
    }

    @Test
    fun sinFiltroDevuelveTodoEnElMismoOrden() = runTest {
        val resultado = FiltrarHistorialUseCase(StandardTestDispatcher(testScheduler))(historial, null)
        assertEquals(historial, resultado.evaluaciones)
    }

    private fun evaluacion(id: Long, nivel: NivelEstres) = EvaluacionEmocional(
        id = id, apodo = "", edad = null, puntaje = 5, diagnostico = nivel, fechaRegistro = id
    )
}

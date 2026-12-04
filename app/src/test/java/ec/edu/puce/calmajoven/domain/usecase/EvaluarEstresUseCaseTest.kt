package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.ErrorValidacion
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class EvaluarEstresUseCaseTest {

    private val evaluar = EvaluarEstresUseCase(reloj = { 1_000L })

    @Test
    fun clasificaLosTresRangos() {
        assertEquals(NivelEstres.CALMA, NivelEstres.desdePuntaje(1))
        assertEquals(NivelEstres.CALMA, NivelEstres.desdePuntaje(3))
        assertEquals(NivelEstres.MODERADO, NivelEstres.desdePuntaje(4))
        assertEquals(NivelEstres.MODERADO, NivelEstres.desdePuntaje(7))
        assertEquals(NivelEstres.ALTO, NivelEstres.desdePuntaje(8))
        assertEquals(NivelEstres.ALTO, NivelEstres.desdePuntaje(10))
    }

    @Test
    fun respuestaVaciaEsInvalidaSinExcepcion() {
        assertEquals(
            ResultadoEvaluacion.Invalida(ErrorValidacion.NIVEL_REQUERIDO),
            evaluar(apodo = "", edadTexto = "", respuestaTexto = "  ")
        )
    }

    @Test
    fun respuestaFueraDeRangoEsInvalida() {
        assertEquals(
            ResultadoEvaluacion.Invalida(ErrorValidacion.NIVEL_FUERA_DE_RANGO),
            evaluar(apodo = "", edadTexto = "", respuestaTexto = "11")
        )
        assertEquals(
            ResultadoEvaluacion.Invalida(ErrorValidacion.NIVEL_FUERA_DE_RANGO),
            evaluar(apodo = "", edadTexto = "", respuestaTexto = "0")
        )
    }

    @Test
    fun edadOpcionalPeroValidada() {
        val sinEdad = evaluar(apodo = "Sol", edadTexto = "", respuestaTexto = "5") as ResultadoEvaluacion.Valida
        assertNull(sinEdad.evaluacion.edad)
        assertEquals(
            ResultadoEvaluacion.Invalida(ErrorValidacion.EDAD_INVALIDA),
            evaluar(apodo = "Sol", edadTexto = "5", respuestaTexto = "5")
        )
    }

    @Test
    fun evaluacionValidaLlevaDiagnosticoYFecha() {
        val resultado = evaluar(apodo = "  Sol  ", edadTexto = "17", respuestaTexto = "9")
        assertTrue(resultado is ResultadoEvaluacion.Valida)
        val evaluacion = (resultado as ResultadoEvaluacion.Valida).evaluacion
        assertEquals("Sol", evaluacion.apodo)
        assertEquals(17, evaluacion.edad)
        assertEquals(NivelEstres.ALTO, evaluacion.diagnostico)
        assertEquals(1_000L, evaluacion.fechaRegistro)
    }

    @Test
    fun validacionEnVivoNoMarcaErrorMientrasSeEscribeLaEdad() {
        assertNull(evaluar.validarEdadEnVivo("1"))
        assertNull(evaluar.validarEdadEnVivo("17"))
        assertNull(evaluar.validarRespuesta(""))
        assertEquals(ErrorValidacion.NIVEL_FUERA_DE_RANGO, evaluar.validarRespuesta("12"))
    }

    @Test
    fun horasDeSuenoVaciasSeGuardanComoNull() {
        val resultado = evaluar("Sol", "", "5", "") as ResultadoEvaluacion.Valida
        assertNull(resultado.evaluacion.horasSueno)
    }

    @Test
    fun horasDeSuenoAceptanComaDecimal() {
        val resultado = evaluar("Sol", "", "5", "6,5") as ResultadoEvaluacion.Valida
        assertEquals(6.5, resultado.evaluacion.horasSueno!!, 0.0)
        assertTrue(!resultado.evaluacion.suenoInsuficiente)
    }

    @Test
    fun horasDeSuenoFueraDeRangoSonInvalidas() {
        assertEquals(
            ResultadoEvaluacion.Invalida(ErrorValidacion.HORAS_SUENO_INVALIDAS),
            evaluar("Sol", "", "5", "25")
        )
        assertEquals(ErrorValidacion.HORAS_SUENO_INVALIDAS, evaluar.validarHorasSueno(","))
        assertNull(evaluar.validarHorasSueno("24"))
    }

    @Test
    fun menosDeSeisHorasActivaElConsejo() {
        val resultado = evaluar("Sol", "", "5", "4") as ResultadoEvaluacion.Valida
        assertTrue(resultado.evaluacion.suenoInsuficiente)
    }

    @Test
    fun puntosDelDiaSumanSinPasarDeDiez() {
        val normal = evaluar("Sol", "", "5", "", puntosDia = 2) as ResultadoEvaluacion.Valida
        assertEquals(7, normal.evaluacion.puntaje)
        assertEquals(2, normal.evaluacion.puntosDia)

        val tope = evaluar("Sol", "", "9", "", puntosDia = 3) as ResultadoEvaluacion.Valida
        assertEquals(10, tope.evaluacion.puntaje)
        assertEquals(NivelEstres.ALTO, tope.evaluacion.diagnostico)
        // Solo se registran los puntos que realmente sumaron.
        assertEquals(1, tope.evaluacion.puntosDia)
    }
}

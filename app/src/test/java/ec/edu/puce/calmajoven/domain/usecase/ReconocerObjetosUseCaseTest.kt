package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.ObjetoReconocido
import ec.edu.puce.calmajoven.domain.model.ResultadoReconocimiento
import ec.edu.puce.calmajoven.fakes.ReconocedorFake
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ReconocerObjetosUseCaseTest {

    @Test
    fun filtraPocaConfianzaQuitaRepetidosYOrdena() = runTest {
        val reconocedor = ReconocedorFake(
            ResultadoReconocimiento.Exito(
                listOf(
                    ObjetoReconocido("Mesa", 0.7f),
                    ObjetoReconocido("Planta", 0.95f),
                    ObjetoReconocido("mesa", 0.9f),
                    ObjetoReconocido("Nube", 0.3f)
                )
            )
        )
        val resultado = ReconocerObjetosUseCase(reconocedor)("content://foto") as ResultadoReconocimiento.Exito
        assertEquals(listOf("Planta", "mesa"), resultado.objetos.map { it.nombre })
    }

    @Test
    fun limitaLaCantidadDeObjetos() = runTest {
        val muchos = (1..20).map { ObjetoReconocido("Objeto $it", 0.9f) }
        val resultado = ReconocerObjetosUseCase(ReconocedorFake(ResultadoReconocimiento.Exito(muchos)))("x")
            as ResultadoReconocimiento.Exito
        assertEquals(ReconocerObjetosUseCase.MAX_OBJETOS, resultado.objetos.size)
    }

    @Test
    fun losErroresPasanSinCambios() = runTest {
        val resultado = ReconocerObjetosUseCase(ReconocedorFake(ResultadoReconocimiento.ImagenIlegible))("x")
        assertEquals(ResultadoReconocimiento.ImagenIlegible, resultado)
    }
}

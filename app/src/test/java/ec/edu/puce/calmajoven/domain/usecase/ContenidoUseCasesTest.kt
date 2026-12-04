package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.Consejo
import ec.edu.puce.calmajoven.fakes.ContenidoRepositoryFake
import ec.edu.puce.calmajoven.fakes.SugeridorFake
import ec.edu.puce.calmajoven.fakes.TraductorFake
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContenidoUseCasesTest {

    private val consejos = listOf(Consejo(1, "Drink water.", null), Consejo(2, "Take a walk.", null))

    @Test
    fun elConsejoDelDiaRotaSegunLaFecha() = runTest {
        val repo = ContenidoRepositoryFake(consejos = consejos)
        assertEquals(1L, ObtenerConsejoDelDiaUseCase(repo) { 10 }().first()?.id)
        assertEquals(2L, ObtenerConsejoDelDiaUseCase(repo) { 11 }().first()?.id)
        assertNull(ObtenerConsejoDelDiaUseCase(ContenidoRepositoryFake()) { 0 }().first())
    }

    @Test
    fun traduceUnaVezYGuardaEnElRepositorio() = runTest {
        val repo = ContenidoRepositoryFake(consejos = consejos)
        val traductor = TraductorFake()
        val traducir = TraducirConsejoUseCase(repo, traductor)

        assertTrue(traducir(consejos[0]))
        val guardado = repo.consejos.value.first { it.id == 1L }
        assertEquals("ES: Drink water.", guardado.textoTraducido)

        // Ya traducido: no vuelve a llamar al modelo.
        assertTrue(traducir(guardado))
        assertEquals(1, traductor.traducidos.size)
    }

    @Test
    fun sinModeloDeTraduccionSeConservaElOriginal() = runTest {
        val repo = ContenidoRepositoryFake(consejos = consejos)
        assertFalse(TraducirConsejoUseCase(repo, TraductorFake(disponible = false))(consejos[0]))
        assertNull(repo.consejos.value.first().textoTraducido)
    }

    @Test
    fun smartReplyRecibeElSaludoEnInglesYDevuelveComoMaximoTresFrases() = runTest {
        val sugeridor = SugeridorFake(listOf("Hola", "Necesito ayuda", "Gracias", "Adiós"))
        val frases = SugerirFrasesUseCase(sugeridor)("Dra. Ana")
        assertEquals(listOf("Hola", "Necesito ayuda", "Gracias"), frases)
        assertTrue(sugeridor.ultimoMensaje!!.startsWith("Hi, I am Dra. Ana"))
    }
}

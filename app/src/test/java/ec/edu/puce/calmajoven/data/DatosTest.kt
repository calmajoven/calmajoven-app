package ec.edu.puce.calmajoven.data

import ec.edu.puce.calmajoven.data.local.entity.EvaluacionEntity
import ec.edu.puce.calmajoven.data.mapper.aDominio
import ec.edu.puce.calmajoven.data.mapper.aEntidad
import ec.edu.puce.calmajoven.data.mapper.aEntidadesActivas
import ec.edu.puce.calmajoven.data.remote.JsonRed
import ec.edu.puce.calmajoven.data.remote.dto.ConsejoDto
import ec.edu.puce.calmajoven.data.remote.dto.PreguntaDiaDto
import ec.edu.puce.calmajoven.data.remote.dto.PsicologoDto
import ec.edu.puce.calmajoven.data.remote.dto.SolicitudChatDto
import ec.edu.puce.calmajoven.data.remote.llamadaSegura
import ec.edu.puce.calmajoven.domain.model.ErrorRed
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.ui.components.FechaRelativa
import ec.edu.puce.calmajoven.ui.components.fechaRelativa
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.util.Calendar

@OptIn(ExperimentalCoroutinesApi::class)
class DatosTest {

    @Test
    fun evaluacionIdaYVueltaEntreEntidadYDominio() {
        val original = EvaluacionEmocional(7, "Sol", null, 5, NivelEstres.MODERADO, 123L)
        val entidad = original.aEntidad()
        assertEquals("MODERADO", entidad.diagnostico)
        assertEquals(original, entidad.aDominio())
    }

    @Test
    fun codigoDesconocidoEnRoomSeRecuperaDesdeElPuntaje() {
        val entidad = EvaluacionEntity(1, "", null, 9, "CODIGO_VIEJO", "X", 0L)
        assertEquals(NivelEstres.ALTO, entidad.aDominio().diagnostico)
    }

    @Test
    fun dtoConIdNoNumericoSeDescarta() {
        assertNull(PsicologoDto(id = "abc", nombre = "X").aEntidad(0L))
        assertEquals(5L, PsicologoDto(id = " 5 ", nombre = "Dra. Ana").aEntidad(0L)?.id)
    }

    @Test
    fun jsonConCamposExtraYFaltantesSeParseaSinFallar() {
        val json = Json { ignoreUnknownKeys = true; coerceInputValues = true }
        val dto = json.decodeFromString(
            PsicologoDto.serializer(),
            """{"id":"1","nombre":"Dra. Ana","createdAt":"2026-01-01","avatar":"x"}"""
        )
        assertEquals("Dra. Ana", dto.nombre)
        assertEquals(true, dto.disponible)
    }

    @Test
    fun postEnviaCamposPorDefectoYOmiteIdNulo() {
        // MockAPI rellena con datos inventados los campos que faltan en el cuerpo del POST.
        val cuerpo = JsonRed.encodeToString(
            SolicitudChatDto.serializer(),
            SolicitudChatDto(psicologoId = "1", mensaje = "Hola")
        )
        assertTrue(cuerpo, "\"apodo\":\"\"" in cuerpo)
        assertTrue(cuerpo, "\"estado\":\"PENDIENTE\"" in cuerpo)
        assertTrue(cuerpo, "\"id\"" !in cuerpo)
    }

    @Test
    fun llamadaSeguraClasificaLosErroresDeRed() = runTest {
        val io = UnconfinedTestDispatcher(testScheduler)
        assertEquals(
            Resultado.Fallo(ErrorRed.SinConexion),
            llamadaSegura(io) { throw IOException("sin red") }
        )
        assertEquals(
            Resultado.Fallo(ErrorRed.NoEncontrado),
            llamadaSegura(io) { throw HttpException(Response.error<Unit>(404, "".toResponseBody())) }
        )
        assertEquals(
            Resultado.Fallo(ErrorRed.Servidor(503)),
            llamadaSegura(io) { throw HttpException(Response.error<Unit>(503, "".toResponseBody())) }
        )
        assertEquals(Resultado.Exito(3), llamadaSegura(io) { 3 })
    }

    @Test
    fun fechaRelativaReconoceHoyYAyer() {
        val hoy = Calendar.getInstance().apply { set(2026, Calendar.NOVEMBER, 19, 12, 0) }
        val ayer = (hoy.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
        val haceUnaSemana = (hoy.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -7) }
        assertEquals(FechaRelativa.Hoy, fechaRelativa(hoy.timeInMillis, hoy))
        assertEquals(FechaRelativa.Ayer, fechaRelativa(ayer.timeInMillis, hoy))
        assertEquals(FechaRelativa.Otra(haceUnaSemana.time), fechaRelativa(haceUnaSemana.timeInMillis, hoy))
    }

    @Test
    fun soloSeAceptanEnlacesDeChatHttps() {
        assertEquals("https://chat.example.com/a", PsicologoDto(id = "1", nombre = "A", enlaceChat = " https://chat.example.com/a ").aEntidad(0L)?.enlaceChat)
        assertNull(PsicologoDto(id = "1", nombre = "A", enlaceChat = "http://inseguro.com").aEntidad(0L)?.enlaceChat)
        assertNull(PsicologoDto(id = "1", nombre = "A", enlaceChat = "javascript:alert(1)").aEntidad(0L)?.enlaceChat)
        assertNull(PsicologoDto(id = "1", nombre = "A").aEntidad(0L)?.enlaceChat)
    }

    @Test
    fun contenidoRemotoSeFiltraYTraduceSoloLoNecesario() {
        val preguntas = listOf(
            PreguntaDiaDto(1, " ¿Dormiste mal? ", orden = 2),
            PreguntaDiaDto(2, "Retirada", activa = false)
        )
        val activas = preguntas.aEntidadesActivas()
        assertEquals(listOf("¿Dormiste mal?"), activas.map { it.texto })

        val enEspanol = ConsejoDto(1, "Toma agua.", idioma = "es")
        val enIngles = ConsejoDto(2, "Drink water.")
        assertEquals("Toma agua.", enEspanol.aEntidad().textoTraducido)
        assertNull(enIngles.aEntidad().textoTraducido)
    }
}

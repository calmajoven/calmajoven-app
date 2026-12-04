package ec.edu.puce.calmajoven.fakes

import ec.edu.puce.calmajoven.domain.model.Consejo
import ec.edu.puce.calmajoven.domain.model.DetallePsicologo
import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.model.PreguntaDia
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.model.ResultadoReconocimiento
import ec.edu.puce.calmajoven.domain.model.SolicitudChat
import ec.edu.puce.calmajoven.domain.repository.ContenidoRepository
import ec.edu.puce.calmajoven.domain.repository.EjercicioRepository
import ec.edu.puce.calmajoven.domain.repository.EvaluacionRepository
import ec.edu.puce.calmajoven.domain.repository.LineaAyudaRepository
import ec.edu.puce.calmajoven.domain.repository.PsicologoRepository
import ec.edu.puce.calmajoven.domain.repository.ReconocedorImagenes
import ec.edu.puce.calmajoven.domain.repository.SugeridorRespuestas
import ec.edu.puce.calmajoven.domain.repository.TraductorTexto
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.TestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description

/** Sustituye Dispatchers.Main (Looper de Android) por un dispatcher de pruebas. */
@OptIn(ExperimentalCoroutinesApi::class)
class MainDispatcherRule(
    val dispatcher: TestDispatcher = UnconfinedTestDispatcher()
) : TestWatcher() {
    override fun starting(description: Description) = kotlinx.coroutines.Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = kotlinx.coroutines.Dispatchers.resetMain()
}

/** Repositorio en memoria que imita a Room: autogenera ids y emite cambios por Flow. */
class EvaluacionRepositoryFake : EvaluacionRepository {
    private val datos = MutableStateFlow<List<EvaluacionEmocional>>(emptyList())
    private var siguienteId = 1L

    override fun observarHistorial(): Flow<List<EvaluacionEmocional>> =
        datos.map { lista -> lista.sortedByDescending { it.fechaRegistro } }

    override fun observarUltima(): Flow<EvaluacionEmocional?> =
        datos.map { lista -> lista.maxByOrNull { it.fechaRegistro } }

    override suspend fun obtenerPorId(id: Long) = datos.value.firstOrNull { it.id == id }

    override suspend fun guardar(evaluacion: EvaluacionEmocional): Long {
        val id = siguienteId++
        datos.value = datos.value + evaluacion.copy(id = id)
        return id
    }

    override suspend fun eliminar(id: Long) {
        datos.value = datos.value.filterNot { it.id == id }
    }
}

class EjercicioRepositoryFake(lista: List<EjercicioRespiracion>) : EjercicioRepository {
    private val datos = MutableStateFlow(lista)
    override fun observarEjercicios(): Flow<List<EjercicioRespiracion>> = datos
}

class LineaAyudaRepositoryFake : LineaAyudaRepository {
    override fun observarLineas(): Flow<List<LineaAyuda>> = MutableStateFlow(emptyList())
}

/** Directorio en memoria: el filtro imita la consulta `WHERE disponible = 1` del DAO. */
class PsicologoRepositoryFake(lista: List<PsicologoVoluntario>) : PsicologoRepository {
    private val datos = MutableStateFlow(lista)

    override fun observarPsicologos(soloDisponibles: Boolean): Flow<List<PsicologoVoluntario>> =
        datos.map { todos -> if (soloDisponibles) todos.filter { it.disponible } else todos }

    override suspend fun sincronizar(): Resultado<Int> = Resultado.Exito(datos.value.size)

    override suspend fun obtenerDetalle(id: Long): Resultado<DetallePsicologo> =
        throw UnsupportedOperationException()

    override suspend fun solicitarChat(solicitud: SolicitudChat): Resultado<SolicitudChat> =
        Resultado.Exito(solicitud)

    override suspend fun cancelarSolicitud(id: String): Resultado<Unit> = Resultado.Exito(Unit)
}

/** Sustituye a ML Kit en las pruebas: responde siempre lo mismo y cuenta las llamadas. */
class ReconocedorFake(private val respuesta: ResultadoReconocimiento) : ReconocedorImagenes {
    var llamadas = 0
    override suspend fun reconocer(uriImagen: String): ResultadoReconocimiento {
        llamadas++
        return respuesta
    }
}

/** Contenido en memoria; cuenta las sincronizaciones y guarda las traducciones como Room. */
class ContenidoRepositoryFake(
    preguntas: List<PreguntaDia> = emptyList(),
    consejos: List<Consejo> = emptyList()
) : ContenidoRepository {
    val preguntas = MutableStateFlow(preguntas)
    val consejos = MutableStateFlow(consejos)
    var sincronizaciones = 0

    override fun observarPreguntas(): Flow<List<PreguntaDia>> = preguntas
    override fun observarConsejos(): Flow<List<Consejo>> = consejos

    override suspend fun sincronizar(): Resultado<Unit> {
        sincronizaciones++
        return Resultado.Exito(Unit)
    }

    override suspend fun guardarTraduccion(consejoId: Long, texto: String) {
        consejos.value = consejos.value.map { if (it.id == consejoId) it.copy(textoTraducido = texto) else it }
    }
}

/** Traductor falso: antepone "ES:" o devuelve null para simular el modelo sin descargar. */
class TraductorFake(private val disponible: Boolean = true) : TraductorTexto {
    val traducidos = mutableListOf<String>()
    override suspend fun traducirAlEspanol(texto: String): String? {
        if (!disponible) return null
        traducidos += texto
        return "ES: $texto"
    }
}

class SugeridorFake(private val frases: List<String>) : SugeridorRespuestas {
    var ultimoMensaje: String? = null
    override suspend fun sugerir(mensajeRecibido: String): List<String> {
        ultimoMensaje = mensajeRecibido
        return frases
    }
}

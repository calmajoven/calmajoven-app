package ec.edu.puce.calmajoven.data.remote.simulado

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import ec.edu.puce.calmajoven.data.remote.dto.PsicologoDto
import ec.edu.puce.calmajoven.data.remote.dto.SolicitudChatDto
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import okio.Buffer
import java.io.IOException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicLong

/**
 * API REST simulada para desarrollo y demostraciones cuando no hay una URL configurada.
 * Responde JSON válido con la misma forma que MockAPI (GET, POST y DELETE) y respeta el estado
 * real de la conexión: en modo avión lanza IOException, igual que un servidor inaccesible.
 * Corre en los hilos de OkHttp, nunca en el principal.
 */
class ServidorSimuladoInterceptor(
    private val context: Context,
    private val json: Json,
    private val latenciaMs: Long = 450
) : Interceptor {

    private val psicologos: List<PsicologoDto> by lazy {
        val texto = context.assets.open(ARCHIVO_PSICOLOGOS).bufferedReader().use { it.readText() }
        json.decodeFromString(ListSerializer(PsicologoDto.serializer()), texto)
    }
    private val solicitudes = ConcurrentHashMap<String, SolicitudChatDto>()
    private val siguienteId = AtomicLong(1)

    override fun intercept(chain: Interceptor.Chain): Response {
        val peticion = chain.request()
        if (!hayConexion()) throw IOException("Sin conexión a internet")
        Thread.sleep(latenciaMs)

        val segmentos = peticion.url.pathSegments.filter { it.isNotBlank() }
        val recurso = segmentos.getOrNull(segmentos.size - 1)
        val padre = segmentos.getOrNull(segmentos.size - 2)

        return when {
            peticion.method == "GET" && recurso == "psicologos" ->
                responder(peticion, 200, json.encodeToString(ListSerializer(PsicologoDto.serializer()), psicologos))

            peticion.method == "GET" && padre == "psicologos" ->
                psicologos.firstOrNull { it.id == recurso }
                    ?.let { responder(peticion, 200, json.encodeToString(PsicologoDto.serializer(), it)) }
                    ?: noEncontrado(peticion)

            peticion.method == "POST" && recurso == "solicitudes" -> crearSolicitud(peticion)

            peticion.method == "DELETE" && padre == "solicitudes" ->
                solicitudes.remove(recurso)
                    ?.let { responder(peticion, 200, json.encodeToString(SolicitudChatDto.serializer(), it)) }
                    ?: noEncontrado(peticion)

            else -> noEncontrado(peticion)
        }
    }

    private fun crearSolicitud(peticion: Request): Response {
        val cuerpo = Buffer().also { peticion.body?.writeTo(it) }.readUtf8()
        val entrada = runCatching { json.decodeFromString(SolicitudChatDto.serializer(), cuerpo) }.getOrNull()
        if (entrada == null || entrada.mensaje.isBlank() || psicologos.none { it.id == entrada.psicologoId }) {
            return responder(peticion, 400, """{"error":"Solicitud inválida"}""")
        }
        val creada = entrada.copy(id = siguienteId.getAndIncrement().toString())
        solicitudes[creada.id!!] = creada
        return responder(peticion, 201, json.encodeToString(SolicitudChatDto.serializer(), creada))
    }

    private fun hayConexion(): Boolean {
        val gestor = context.getSystemService(ConnectivityManager::class.java) ?: return false
        val capacidades = gestor.getNetworkCapabilities(gestor.activeNetwork) ?: return false
        return capacidades.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun noEncontrado(peticion: Request) = responder(peticion, 404, """{"error":"No encontrado"}""")

    private fun responder(peticion: Request, codigo: Int, cuerpo: String): Response =
        Response.Builder()
            .request(peticion)
            .protocol(Protocol.HTTP_1_1)
            .code(codigo)
            .message(if (codigo < 400) "OK" else "Error")
            .body(cuerpo.toResponseBody(TIPO_JSON))
            .build()

    companion object {
        const val URL_BASE = "https://api.calmajoven.simulado/api/v1/"
        private const val ARCHIVO_PSICOLOGOS = "api/psicologos.json"
        private val TIPO_JSON = "application/json; charset=utf-8".toMediaType()
    }
}

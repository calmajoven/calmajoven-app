package ec.edu.puce.calmajoven.di

import android.content.Context
import ec.edu.puce.calmajoven.BuildConfig
import ec.edu.puce.calmajoven.data.local.AppDatabase
import ec.edu.puce.calmajoven.data.ml.ReconocedorMlKit
import ec.edu.puce.calmajoven.data.ml.SugeridorSmartReply
import ec.edu.puce.calmajoven.data.ml.TraductorMlKit
import ec.edu.puce.calmajoven.data.remote.ContenidoApiService
import ec.edu.puce.calmajoven.data.repository.ContenidoRepositoryImpl
import ec.edu.puce.calmajoven.domain.repository.ContenidoRepository
import ec.edu.puce.calmajoven.domain.repository.SugeridorRespuestas
import ec.edu.puce.calmajoven.domain.repository.TraductorTexto
import ec.edu.puce.calmajoven.data.remote.CalmaJovenApiService
import ec.edu.puce.calmajoven.data.remote.JsonRed
import ec.edu.puce.calmajoven.data.remote.simulado.ServidorSimuladoInterceptor
import ec.edu.puce.calmajoven.data.repository.EjercicioRepositoryImpl
import ec.edu.puce.calmajoven.data.repository.EvaluacionRepositoryImpl
import ec.edu.puce.calmajoven.data.repository.LineaAyudaRepositoryImpl
import ec.edu.puce.calmajoven.data.repository.PsicologoRepositoryImpl
import ec.edu.puce.calmajoven.domain.repository.EjercicioRepository
import ec.edu.puce.calmajoven.domain.repository.EvaluacionRepository
import ec.edu.puce.calmajoven.domain.repository.LineaAyudaRepository
import ec.edu.puce.calmajoven.domain.repository.PsicologoRepository
import ec.edu.puce.calmajoven.domain.repository.ReconocedorImagenes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Inyección de dependencias manual: único lugar donde se eligen las implementaciones concretas.
 * Los ViewModels reciben casos de uso y estos, interfaces del dominio.
 */
class AppContainer(context: Context) {

    private val io = Dispatchers.IO
    private val alcanceApp = CoroutineScope(SupervisorJob() + io)

    private val baseDatos = AppDatabase.getInstance(context, alcanceApp)

    private val json = JsonRed

    private val usaServidorSimulado = BuildConfig.API_BASE_URL.isBlank()

    private val clienteHttp = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .apply {
            if (usaServidorSimulado) addInterceptor(ServidorSimuladoInterceptor(context.applicationContext, json))
            // Solo líneas de petición/respuesta, nunca cuerpos: los mensajes son datos sensibles.
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
            }
        }
        .build()

    private val api: CalmaJovenApiService = Retrofit.Builder()
        .baseUrl(if (usaServidorSimulado) ServidorSimuladoInterceptor.URL_BASE else BuildConfig.API_BASE_URL)
        .client(clienteHttp)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(CalmaJovenApiService::class.java)

    val evaluacionRepository: EvaluacionRepository =
        EvaluacionRepositoryImpl(baseDatos.evaluacionDao(), io)

    val ejercicioRepository: EjercicioRepository =
        EjercicioRepositoryImpl(baseDatos.ejercicioDao(), io)

    val lineaAyudaRepository: LineaAyudaRepository =
        LineaAyudaRepositoryImpl(baseDatos.lineaAyudaDao(), io)

    val psicologoRepository: PsicologoRepository =
        PsicologoRepositoryImpl(api, baseDatos.psicologoDao(), io)

    val reconocedorImagenes: ReconocedorImagenes = ReconocedorMlKit(context, io)

    // Cliente propio: el servidor simulado del directorio no debe interceptar el contenido.
    private val clienteContenido = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) {
                addInterceptor(HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BASIC))
            }
        }
        .build()

    private val contenidoApi: ContenidoApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.CONTENIDO_BASE_URL)
        .client(clienteContenido)
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(ContenidoApiService::class.java)

    val contenidoRepository: ContenidoRepository =
        ContenidoRepositoryImpl(contenidoApi, baseDatos.contenidoDao(), io)

    val traductor: TraductorTexto = TraductorMlKit(io)

    val sugeridorRespuestas: SugeridorRespuestas = SugeridorSmartReply(traductor, io)
}

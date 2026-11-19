package ec.edu.puce.calmajoven.data.remote

import ec.edu.puce.calmajoven.domain.model.ErrorRed
import ec.edu.puce.calmajoven.domain.model.Resultado
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerializationException
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

/**
 * Ejecuta una llamada HTTP en [dispatcher] (Dispatchers.IO) y la clasifica en un [Resultado]
 * tipado. Centraliza el try/catch de red para que ningún fallo inalámbrico cierre la app.
 */
suspend fun <T> llamadaSegura(
    dispatcher: CoroutineDispatcher,
    bloque: suspend () -> T
): Resultado<T> = withContext(dispatcher) {
    try {
        Resultado.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        Resultado.Fallo(if (e.code() == 404) ErrorRed.NoEncontrado else ErrorRed.Servidor(e.code()))
    } catch (e: IOException) {
        Resultado.Fallo(ErrorRed.SinConexion)
    } catch (e: SerializationException) {
        Resultado.Fallo(ErrorRed.Desconocido)
    } catch (e: IllegalArgumentException) {
        Resultado.Fallo(ErrorRed.Desconocido)
    }
}

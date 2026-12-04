package ec.edu.puce.calmajoven.data.ml

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import ec.edu.puce.calmajoven.domain.repository.TraductorTexto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Traducción inglés → español con ML Kit. El modelo (~30 MB) se descarga una sola vez y solo
 * con Wi-Fi; después todo ocurre en el teléfono, sin enviar el texto a ningún servidor.
 */
class TraductorMlKit(private val io: CoroutineDispatcher) : TraductorTexto {

    private val traductor by lazy {
        Translation.getClient(
            TranslatorOptions.Builder()
                .setSourceLanguage(TranslateLanguage.ENGLISH)
                .setTargetLanguage(TranslateLanguage.SPANISH)
                .build()
        )
    }

    // Evita que varias pantallas pidan la descarga del modelo al mismo tiempo.
    private val descarga = Mutex()
    private var modeloListo = false

    override suspend fun traducirAlEspanol(texto: String): String? = withContext(io) {
        try {
            descarga.withLock {
                if (!modeloListo) {
                    traductor.downloadModelIfNeeded(DownloadConditions.Builder().requireWifi().build()).await()
                    modeloListo = true
                }
            }
            traductor.translate(texto).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Sin Wi-Fi para la primera descarga o modelo dañado: la UI muestra el texto original.
            null
        }
    }
}

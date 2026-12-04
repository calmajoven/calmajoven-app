package ec.edu.puce.calmajoven.data.ml

import android.content.Context
import android.net.Uri
import com.google.mlkit.common.MlKitException
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.defaults.ImageLabelerOptions
import ec.edu.puce.calmajoven.domain.model.ObjetoReconocido
import ec.edu.puce.calmajoven.domain.model.ResultadoReconocimiento
import ec.edu.puce.calmajoven.domain.repository.ReconocedorImagenes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.IOException

/**
 * Etiquetado de imágenes con el modelo base de ML Kit incluido en el APK: funciona sin internet
 * y la foto nunca sale del teléfono, algo clave en una app de salud emocional.
 */
class ReconocedorMlKit(
    context: Context,
    private val io: CoroutineDispatcher
) : ReconocedorImagenes {

    private val contexto = context.applicationContext

    private val etiquetador by lazy {
        ImageLabeling.getClient(
            ImageLabelerOptions.Builder().setConfidenceThreshold(UMBRAL_MODELO).build()
        )
    }

    override suspend fun reconocer(uriImagen: String): ResultadoReconocimiento = withContext(io) {
        val imagen = try {
            // Decodificar el archivo es trabajo de disco: nunca en el hilo principal.
            InputImage.fromFilePath(contexto, Uri.parse(uriImagen))
        } catch (e: IOException) {
            return@withContext ResultadoReconocimiento.ImagenIlegible
        } catch (e: SecurityException) {
            return@withContext ResultadoReconocimiento.ImagenIlegible
        }
        try {
            val etiquetas = etiquetador.process(imagen).await()
            ResultadoReconocimiento.Exito(
                etiquetas.map { ObjetoReconocido(EtiquetasEnEspanol.traducir(it.text), it.confidence) }
            )
        } catch (e: MlKitException) {
            ResultadoReconocimiento.ErrorModelo
        }
    }

    private companion object {
        // El caso de uso aplica el filtro definitivo; aquí solo se descarta el ruido evidente.
        const val UMBRAL_MODELO = 0.5f
    }
}

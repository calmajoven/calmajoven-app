package ec.edu.puce.calmajoven.data.ml

import com.google.mlkit.nl.smartreply.SmartReply
import com.google.mlkit.nl.smartreply.SmartReplySuggestionResult
import com.google.mlkit.nl.smartreply.TextMessage
import ec.edu.puce.calmajoven.domain.repository.SugeridorRespuestas
import ec.edu.puce.calmajoven.domain.repository.TraductorTexto
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

/**
 * Smart Reply de ML Kit (modelo incluido en el APK). Solo entiende conversaciones en inglés,
 * así que recibe el mensaje en inglés y cada sugerencia se traduce al español en el teléfono.
 */
class SugeridorSmartReply(
    private val traductor: TraductorTexto,
    private val io: CoroutineDispatcher,
    private val reloj: () -> Long = System::currentTimeMillis
) : SugeridorRespuestas {

    private val smartReply by lazy { SmartReply.getClient() }

    override suspend fun sugerir(mensajeRecibido: String): List<String> = withContext(io) {
        try {
            val conversacion = listOf(TextMessage.createForRemoteUser(mensajeRecibido, reloj(), ID_VOLUNTARIO))
            val resultado = smartReply.suggestReplies(conversacion).await()
            if (resultado.status != SmartReplySuggestionResult.STATUS_SUCCESS) return@withContext emptyList()
            resultado.suggestions
                .mapNotNull { traductor.traducirAlEspanol(it.text) }
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            emptyList()
        }
    }

    private companion object {
        const val ID_VOLUNTARIO = "voluntario"
    }
}

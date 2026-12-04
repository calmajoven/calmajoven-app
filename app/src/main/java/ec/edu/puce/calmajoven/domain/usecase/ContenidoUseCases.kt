package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.Consejo
import ec.edu.puce.calmajoven.domain.model.PreguntaDia
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.repository.ContenidoRepository
import ec.edu.puce.calmajoven.domain.repository.SugeridorRespuestas
import ec.edu.puce.calmajoven.domain.repository.TraductorTexto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ObtenerPreguntasDiaUseCase(private val repositorio: ContenidoRepository) {
    operator fun invoke(): Flow<List<PreguntaDia>> = repositorio.observarPreguntas()
}

class SincronizarContenidoUseCase(private val repositorio: ContenidoRepository) {
    suspend operator fun invoke(): Resultado<Unit> = repositorio.sincronizar()
}

/** Un consejo distinto cada día, siempre el mismo durante ese día. */
class ObtenerConsejoDelDiaUseCase(
    private val repositorio: ContenidoRepository,
    private val diaActual: () -> Long = { System.currentTimeMillis() / MILIS_POR_DIA }
) {
    operator fun invoke(): Flow<Consejo?> = repositorio.observarConsejos().map { consejos ->
        if (consejos.isEmpty()) null else consejos[(diaActual() % consejos.size).toInt()]
    }

    private companion object {
        const val MILIS_POR_DIA = 86_400_000L
    }
}

/** Traduce en el teléfono y guarda el resultado en Room: cada consejo se traduce una sola vez. */
class TraducirConsejoUseCase(
    private val repositorio: ContenidoRepository,
    private val traductor: TraductorTexto
) {
    suspend operator fun invoke(consejo: Consejo): Boolean {
        if (consejo.textoTraducido != null) return true
        val traduccion = traductor.traducirAlEspanol(consejo.textoOriginal) ?: return false
        repositorio.guardarTraduccion(consejo.id, traduccion)
        return true
    }
}

/**
 * Frases sugeridas para empezar la conversación con un voluntario. Smart Reply solo procesa
 * inglés, por eso el saludo del voluntario se le entrega en inglés y las respuestas vuelven
 * traducidas al español.
 */
class SugerirFrasesUseCase(private val sugeridor: SugeridorRespuestas) {
    suspend operator fun invoke(nombreVoluntario: String): List<String> =
        sugeridor.sugerir("Hi, I am $nombreVoluntario. How can I help you today?").take(MAX_FRASES)

    companion object {
        const val MAX_FRASES = 3
    }
}

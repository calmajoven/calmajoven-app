package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.ResultadoReconocimiento
import ec.edu.puce.calmajoven.domain.repository.ReconocedorImagenes

/**
 * Paso 1 del Anclaje 5-4-3-2-1 ("nombra 5 cosas que ves"): deja solo las etiquetas
 * confiables, sin repetidos, de la más segura a la menos segura.
 */
class ReconocerObjetosUseCase(private val reconocedor: ReconocedorImagenes) {

    suspend operator fun invoke(uriImagen: String): ResultadoReconocimiento =
        when (val resultado = reconocedor.reconocer(uriImagen)) {
            is ResultadoReconocimiento.Exito -> ResultadoReconocimiento.Exito(
                resultado.objetos
                    .filter { it.confianza >= CONFIANZA_MINIMA }
                    .sortedByDescending { it.confianza }
                    .distinctBy { it.nombre.lowercase() }
                    .take(MAX_OBJETOS)
            )
            else -> resultado
        }

    companion object {
        const val CONFIANZA_MINIMA = 0.6f
        const val MAX_OBJETOS = 8
        const val OBJETIVO_PASO = 5
    }
}

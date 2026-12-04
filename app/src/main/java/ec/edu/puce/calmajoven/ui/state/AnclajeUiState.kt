package ec.edu.puce.calmajoven.ui.state

import androidx.annotation.StringRes
import ec.edu.puce.calmajoven.domain.usecase.ReconocerObjetosUseCase

sealed interface EstadoReconocimiento {
    data object SinImagen : EstadoReconocimiento
    data object Analizando : EstadoReconocimiento
    data class Listo(val objetos: List<String>) : EstadoReconocimiento
    data class Error(@StringRes val mensaje: Int) : EstadoReconocimiento
}

data class AnclajeUiState(
    val imagenUri: String? = null,
    val reconocimiento: EstadoReconocimiento = EstadoReconocimiento.SinImagen,
    val nombrados: Set<String> = emptySet()
) {
    /** Meta del paso: 5 cosas, o todas las reconocidas si la foto mostró menos. */
    val meta: Int
        get() = (reconocimiento as? EstadoReconocimiento.Listo)
            ?.objetos?.size?.coerceAtMost(ReconocerObjetosUseCase.OBJETIVO_PASO) ?: 0

    val pasoCompletado: Boolean get() = meta > 0 && nombrados.size >= meta
}

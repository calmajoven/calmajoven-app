package ec.edu.puce.calmajoven.ui.state

import androidx.annotation.StringRes
import ec.edu.puce.calmajoven.domain.model.DetallePsicologo
import ec.edu.puce.calmajoven.domain.model.EjerciciosParaTi
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.model.SolicitudChat

/** Estado de cualquier operación de red: la respuesta se mapea aquí de inmediato. */
sealed interface RedUiState<out T> {
    data object Idle : RedUiState<Nothing>
    data object Loading : RedUiState<Nothing>
    data class Success<T>(val datos: T) : RedUiState<T>
    data class Error(@StringRes val mensaje: Int) : RedUiState<Nothing>
}

/** Consejo del día: texto original (inglés) y su traducción hecha en el teléfono. */
data class ConsejoUi(
    val original: String,
    val traducido: String?,
    val traduciendo: Boolean
)

data class GuiasUiState(
    val cargando: Boolean = true,
    val consejo: ConsejoUi? = null,
    val ejercicios: EjerciciosParaTi = EjerciciosParaTi(ultimoNivel = null, ejercicios = emptyList()),
    val historial: List<EvaluacionEmocional> = emptyList(),
    val ultimaEliminada: EvaluacionEmocional? = null
)

data class ApoyoUiState(
    val cargando: Boolean = true,
    val lineas: List<LineaAyuda> = emptyList(),
    val psicologos: List<PsicologoVoluntario> = emptyList(),
    val soloDisponibles: Boolean = false,
    val sincronizacion: RedUiState<Int> = RedUiState.Idle
)

/** Formulario de solicitud de chat; los textos sobreviven a la muerte del proceso. */
data class SolicitudFormState(
    val apodo: String = "",
    val mensaje: String = "",
    @StringRes val errorMensaje: Int? = null
)

data class DetallePsicologoUiState(
    val detalle: RedUiState<DetallePsicologo> = RedUiState.Loading,
    val formulario: SolicitudFormState = SolicitudFormState(),
    val solicitud: RedUiState<SolicitudChat> = RedUiState.Idle,
    val cancelando: Boolean = false,
    /** Frases de Smart Reply (ML Kit) para empezar el mensaje; vacía si el modelo no está listo. */
    val sugerencias: List<String> = emptyList()
)

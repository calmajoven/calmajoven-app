package ec.edu.puce.calmajoven.ui.state

import androidx.annotation.StringRes
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional

/**
 * Estados cerrados de la pantalla de Test. Al ser sellada, el `when` de la UI es exhaustivo:
 * si se agrega un estado y no se maneja, el proyecto no compila en lugar de fallar en ejecución.
 */
sealed class DiagnosticoUiState {
    object Idle : DiagnosticoUiState()
    object Loading : DiagnosticoUiState()
    data class Success(val evaluacion: EvaluacionEmocional) : DiagnosticoUiState()
    data class Error(@StringRes val mensaje: Int) : DiagnosticoUiState()
}

/** Botones de puntaje rápido; cada uno equivale a un valor dentro de su rango. */
enum class OpcionRapida(val valor: Int) {
    BAJO(2),
    MEDIO(5),
    ALTO(9)
}

/** Entradas del test tal como las escribe el usuario, con sus errores de validación en vivo. */
data class TestFormState(
    val apodo: String = "",
    val edadTexto: String = "",
    val respuestaTexto: String = "",
    val horasSuenoTexto: String = "",
    /** Ids de las preguntas del día respondidas con «sí». */
    val respuestasDia: Set<Long> = emptySet(),
    val opcionRapida: OpcionRapida? = null,
    @StringRes val errorRespuesta: Int? = null,
    @StringRes val errorEdad: Int? = null,
    @StringRes val errorHorasSueno: Int? = null
)

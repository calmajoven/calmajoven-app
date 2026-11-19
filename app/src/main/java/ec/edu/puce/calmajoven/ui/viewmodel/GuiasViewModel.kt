package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.usecase.EliminarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.GuardarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerEjerciciosRecomendadosUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerHistorialUseCase
import ec.edu.puce.calmajoven.ui.state.GuiasUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuiasViewModel(
    obtenerEjercicios: ObtenerEjerciciosRecomendadosUseCase,
    obtenerHistorial: ObtenerHistorialUseCase,
    private val eliminarEvaluacion: EliminarEvaluacionUseCase,
    private val guardarEvaluacion: GuardarEvaluacionUseCase
) : ViewModel() {

    private val ultimaEliminada = MutableStateFlow<EvaluacionEmocional?>(null)

    /** Room es la fuente de verdad: cualquier test guardado aparece aquí sin recargar. */
    val uiState: StateFlow<GuiasUiState> = combine(
        obtenerEjercicios(),
        obtenerHistorial(),
        ultimaEliminada
    ) { ejercicios, historial, eliminada ->
        GuiasUiState(
            cargando = false,
            ejercicios = ejercicios,
            historial = historial,
            ultimaEliminada = eliminada
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GuiasUiState())

    fun eliminar(evaluacion: EvaluacionEmocional) {
        viewModelScope.launch {
            eliminarEvaluacion(evaluacion.id)
            ultimaEliminada.value = evaluacion
        }
    }

    fun deshacerEliminacion() {
        val evaluacion = ultimaEliminada.value ?: return
        ultimaEliminada.value = null
        viewModelScope.launch { guardarEvaluacion(evaluacion) }
    }

    fun avisoEliminacionMostrado() {
        ultimaEliminada.value = null
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val contenedor = contenedor()
                GuiasViewModel(
                    obtenerEjercicios = ObtenerEjerciciosRecomendadosUseCase(
                        contenedor.ejercicioRepository,
                        contenedor.evaluacionRepository
                    ),
                    obtenerHistorial = ObtenerHistorialUseCase(contenedor.evaluacionRepository),
                    eliminarEvaluacion = EliminarEvaluacionUseCase(contenedor.evaluacionRepository),
                    guardarEvaluacion = GuardarEvaluacionUseCase(contenedor.evaluacionRepository)
                )
            }
        }
    }
}

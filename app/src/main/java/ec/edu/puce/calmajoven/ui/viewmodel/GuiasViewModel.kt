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
import ec.edu.puce.calmajoven.domain.usecase.ObtenerConsejoDelDiaUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerHistorialUseCase
import ec.edu.puce.calmajoven.domain.usecase.TraducirConsejoUseCase
import ec.edu.puce.calmajoven.ui.state.ConsejoUi
import ec.edu.puce.calmajoven.ui.state.GuiasUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuiasViewModel(
    obtenerEjercicios: ObtenerEjerciciosRecomendadosUseCase,
    obtenerHistorial: ObtenerHistorialUseCase,
    private val eliminarEvaluacion: EliminarEvaluacionUseCase,
    private val guardarEvaluacion: GuardarEvaluacionUseCase,
    obtenerConsejo: ObtenerConsejoDelDiaUseCase,
    private val traducirConsejo: TraducirConsejoUseCase
) : ViewModel() {

    private val ultimaEliminada = MutableStateFlow<EvaluacionEmocional?>(null)
    private val traduciendo = MutableStateFlow(false)
    private val consejoDelDia = obtenerConsejo()

    init {
        // Si el consejo de hoy aún no tiene traducción, se traduce en el teléfono y se guarda en
        // Room; el Flow lo vuelve a emitir ya traducido. Se intenta una vez por consejo y sesión.
        val intentados = mutableSetOf<Long>()
        consejoDelDia
            .filterNotNull()
            .filter { it.textoTraducido == null && intentados.add(it.id) }
            .onEach { consejo ->
                traduciendo.value = true
                traducirConsejo(consejo)
                traduciendo.value = false
            }
            .launchIn(viewModelScope)
    }

    /** Room es la fuente de verdad: cualquier test guardado aparece aquí sin recargar. */
    val uiState: StateFlow<GuiasUiState> = combine(
        obtenerEjercicios(),
        obtenerHistorial(),
        ultimaEliminada,
        consejoDelDia,
        traduciendo
    ) { ejercicios, historial, eliminada, consejo, estaTraduciendo ->
        GuiasUiState(
            cargando = false,
            consejo = consejo?.let { ConsejoUi(it.textoOriginal, it.textoTraducido, estaTraduciendo) },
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
                    guardarEvaluacion = GuardarEvaluacionUseCase(contenedor.evaluacionRepository),
                    obtenerConsejo = ObtenerConsejoDelDiaUseCase(contenedor.contenidoRepository),
                    traducirConsejo = TraducirConsejoUseCase(contenedor.contenidoRepository, contenedor.traductor)
                )
            }
        }
    }
}

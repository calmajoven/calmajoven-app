package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ec.edu.puce.calmajoven.domain.model.EjerciciosParaTi
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.domain.usecase.EliminarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.FiltrarHistorialUseCase
import ec.edu.puce.calmajoven.domain.usecase.GuardarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.HistorialFiltrado
import ec.edu.puce.calmajoven.domain.usecase.ObtenerEjerciciosRecomendadosUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerConsejoDelDiaUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerHistorialUseCase
import ec.edu.puce.calmajoven.domain.usecase.TraducirConsejoUseCase
import ec.edu.puce.calmajoven.ui.state.ConsejoUi
import ec.edu.puce.calmajoven.ui.state.GuiasUiState
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class GuiasViewModel(
    private val savedStateHandle: SavedStateHandle,
    obtenerEjercicios: ObtenerEjerciciosRecomendadosUseCase,
    obtenerHistorial: ObtenerHistorialUseCase,
    filtrarHistorial: FiltrarHistorialUseCase,
    private val eliminarEvaluacion: EliminarEvaluacionUseCase,
    private val guardarEvaluacion: GuardarEvaluacionUseCase,
    obtenerConsejo: ObtenerConsejoDelDiaUseCase,
    private val traducirConsejo: TraducirConsejoUseCase,
    computo: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    // El filtro vive en SavedStateHandle: sobrevive a la rotación y a la muerte del proceso.
    private val filtro: Flow<NivelEstres?> = savedStateHandle
        .getStateFlow<String?>(KEY_FILTRO, null)
        .map { codigo -> NivelEstres.desdeCodigo(codigo) }

    // Filtrado y conteo fuera del hilo principal (el caso de uso usa Dispatchers.Default).
    private val historialProcesado: Flow<HistorialFiltrado> =
        combine(obtenerHistorial(), filtro) { historial, nivel -> filtrarHistorial(historial, nivel) }

    // Qué ejercicios coinciden con el último diagnóstico: antes se calculaba en el Composable.
    private val ejerciciosConRecomendados: Flow<Pair<EjerciciosParaTi, Set<Long>>> = obtenerEjercicios()
        .map { paraTi ->
            val nivel = paraTi.ultimoNivel
            paraTi to paraTi.ejercicios.filter { nivel != null && it.nivelRecomendado == nivel }.map { it.id }.toSet()
        }
        .flowOn(computo)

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
        ejerciciosConRecomendados,
        historialProcesado,
        ultimaEliminada,
        consejoDelDia,
        traduciendo
    ) { (ejercicios, recomendados), historial, eliminada, consejo, estaTraduciendo ->
        GuiasUiState(
            cargando = false,
            consejo = consejo?.let { ConsejoUi(it.textoOriginal, it.textoTraducido, estaTraduciendo) },
            ejercicios = ejercicios,
            idsRecomendados = recomendados,
            historial = historial.evaluaciones,
            filtroNivel = historial.filtro,
            conteoPorNivel = historial.conteoPorNivel,
            totalHistorial = historial.total,
            ultimaEliminada = eliminada
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GuiasUiState())

    /** Evento de la vista: null muestra todo el historial. */
    fun onFiltroNivelChange(nivel: NivelEstres?) {
        savedStateHandle[KEY_FILTRO] = nivel?.codigo
    }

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
        private const val KEY_FILTRO = "guias_filtro_nivel"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val contenedor = contenedor()
                GuiasViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    obtenerEjercicios = ObtenerEjerciciosRecomendadosUseCase(
                        contenedor.ejercicioRepository,
                        contenedor.evaluacionRepository
                    ),
                    obtenerHistorial = ObtenerHistorialUseCase(contenedor.evaluacionRepository),
                    filtrarHistorial = FiltrarHistorialUseCase(),
                    eliminarEvaluacion = EliminarEvaluacionUseCase(contenedor.evaluacionRepository),
                    guardarEvaluacion = GuardarEvaluacionUseCase(contenedor.evaluacionRepository),
                    obtenerConsejo = ObtenerConsejoDelDiaUseCase(contenedor.contenidoRepository),
                    traducirConsejo = TraducirConsejoUseCase(contenedor.contenidoRepository, contenedor.traductor)
                )
            }
        }
    }
}

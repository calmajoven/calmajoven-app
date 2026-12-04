package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.usecase.ObtenerLineasAyudaUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerPsicologosUseCase
import ec.edu.puce.calmajoven.domain.usecase.SincronizarPsicologosUseCase
import ec.edu.puce.calmajoven.ui.state.ApoyoUiState
import ec.edu.puce.calmajoven.ui.state.RedUiState
import ec.edu.puce.calmajoven.ui.state.mensajeRes
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ApoyoViewModel(
    private val savedStateHandle: SavedStateHandle,
    obtenerLineas: ObtenerLineasAyudaUseCase,
    obtenerPsicologos: ObtenerPsicologosUseCase,
    private val sincronizarPsicologos: SincronizarPsicologosUseCase,
    computo: CoroutineDispatcher = Dispatchers.Default
) : ViewModel() {

    // La línea del botón SOS se separa aquí, no en el Composable.
    private val lineasSeparadas = obtenerLineas()
        .map { lineas -> lineas.firstOrNull { it.esPrincipal } to lineas.filterNot { it.esPrincipal } }
        .flowOn(computo)

    private val sincronizacion = MutableStateFlow<RedUiState<Int>>(RedUiState.Idle)

    // El filtro vive en SavedStateHandle: sobrevive a la rotación y a la muerte del proceso.
    private val soloDisponibles: StateFlow<Boolean> = savedStateHandle.getStateFlow(KEY_SOLO_DISPONIBLES, false)

    // flatMapLatest cambia de consulta en Room cada vez que el usuario mueve el Switch.
    @OptIn(ExperimentalCoroutinesApi::class)
    private val psicologos = soloDisponibles.flatMapLatest { filtro -> obtenerPsicologos(filtro) }

    val uiState: StateFlow<ApoyoUiState> = combine(
        lineasSeparadas,
        psicologos,
        soloDisponibles,
        sincronizacion
    ) { (principal, secundarias), lista, filtro, estadoRed ->
        ApoyoUiState(
            cargando = false,
            lineaPrincipal = principal,
            lineasSecundarias = secundarias,
            psicologos = lista,
            soloDisponibles = filtro,
            sincronizacion = estadoRed
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ApoyoUiState())

    init {
        // Una sincronización automática por sesión; si el proceso muere se vuelve a intentar.
        if (savedStateHandle.get<Boolean>(KEY_SINCRONIZADO) != true) sincronizar()
    }

    fun sincronizar() {
        if (sincronizacion.value is RedUiState.Loading) return
        viewModelScope.launch {
            sincronizacion.value = RedUiState.Loading
            sincronizacion.value = when (val resultado = sincronizarPsicologos()) {
                is Resultado.Exito -> {
                    savedStateHandle[KEY_SINCRONIZADO] = true
                    RedUiState.Success(resultado.datos)
                }
                is Resultado.Fallo -> RedUiState.Error(resultado.error.mensajeRes())
            }
        }
    }

    fun onSoloDisponiblesChange(valor: Boolean) {
        savedStateHandle[KEY_SOLO_DISPONIBLES] = valor
    }

    fun avisoSincronizacionMostrado() {
        if (sincronizacion.value !is RedUiState.Loading) sincronizacion.value = RedUiState.Idle
    }

    companion object {
        private const val KEY_SINCRONIZADO = "apoyo_sincronizado"
        private const val KEY_SOLO_DISPONIBLES = "apoyo_solo_disponibles"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val contenedor = contenedor()
                ApoyoViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    obtenerLineas = ObtenerLineasAyudaUseCase(contenedor.lineaAyudaRepository),
                    obtenerPsicologos = ObtenerPsicologosUseCase(contenedor.psicologoRepository),
                    sincronizarPsicologos = SincronizarPsicologosUseCase(contenedor.psicologoRepository)
                )
            }
        }
    }
}

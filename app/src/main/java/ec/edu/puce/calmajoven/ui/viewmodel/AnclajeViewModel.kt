package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.ResultadoReconocimiento
import ec.edu.puce.calmajoven.domain.usecase.ReconocerObjetosUseCase
import ec.edu.puce.calmajoven.ui.state.AnclajeUiState
import ec.edu.puce.calmajoven.ui.state.EstadoReconocimiento
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class AnclajeViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val reconocerObjetos: ReconocerObjetosUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(restaurar())
    val uiState: StateFlow<AnclajeUiState> = _uiState.asStateFlow()

    private var analisis: Job? = null

    init {
        // Si el proceso murió en pleno análisis, hay foto pero no resultado: se analiza de nuevo.
        val estado = _uiState.value
        if (estado.imagenUri != null && estado.reconocimiento is EstadoReconocimiento.Analizando) {
            analizar(estado.imagenUri)
        }
    }

    fun onImagenSeleccionada(uri: String) {
        savedStateHandle[KEY_URI] = uri
        savedStateHandle.remove<ArrayList<String>>(KEY_OBJETOS)
        savedStateHandle[KEY_NOMBRADOS] = arrayListOf<String>()
        _uiState.value = AnclajeUiState(imagenUri = uri, reconocimiento = EstadoReconocimiento.Analizando)
        analizar(uri)
    }

    fun reintentar() {
        _uiState.value.imagenUri?.let(::analizar)
    }

    fun onObjetoNombrado(nombre: String) {
        _uiState.update { estado ->
            val nombrados = if (nombre in estado.nombrados) estado.nombrados - nombre else estado.nombrados + nombre
            savedStateHandle[KEY_NOMBRADOS] = ArrayList(nombrados)
            estado.copy(nombrados = nombrados)
        }
    }

    private fun analizar(uri: String) {
        analisis?.cancel()
        analisis = viewModelScope.launch {
            _uiState.update { it.copy(reconocimiento = EstadoReconocimiento.Analizando) }
            val estado = when (val resultado = reconocerObjetos(uri)) {
                is ResultadoReconocimiento.Exito -> {
                    val nombres = resultado.objetos.map { it.nombre }
                    savedStateHandle[KEY_OBJETOS] = ArrayList(nombres)
                    EstadoReconocimiento.Listo(nombres)
                }
                ResultadoReconocimiento.ImagenIlegible -> EstadoReconocimiento.Error(R.string.anclaje_error_imagen)
                ResultadoReconocimiento.ErrorModelo -> EstadoReconocimiento.Error(R.string.anclaje_error_modelo)
            }
            _uiState.update { it.copy(reconocimiento = estado) }
        }
    }

    private fun restaurar(): AnclajeUiState {
        val uri = savedStateHandle.get<String>(KEY_URI) ?: return AnclajeUiState()
        val objetos = savedStateHandle.get<ArrayList<String>>(KEY_OBJETOS)
        return AnclajeUiState(
            imagenUri = uri,
            reconocimiento = objetos?.let { EstadoReconocimiento.Listo(it) } ?: EstadoReconocimiento.Analizando,
            nombrados = savedStateHandle.get<ArrayList<String>>(KEY_NOMBRADOS)?.toSet().orEmpty()
        )
    }

    companion object {
        const val KEY_URI = "anclaje_uri"
        const val KEY_OBJETOS = "anclaje_objetos"
        const val KEY_NOMBRADOS = "anclaje_nombrados"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                AnclajeViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    reconocerObjetos = ReconocerObjetosUseCase(contenedor().reconocedorImagenes)
                )
            }
        }
    }
}

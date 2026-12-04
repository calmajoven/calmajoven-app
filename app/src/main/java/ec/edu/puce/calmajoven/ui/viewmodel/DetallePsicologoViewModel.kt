package ec.edu.puce.calmajoven.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.toRoute
import ec.edu.puce.calmajoven.domain.model.EstadoSolicitud
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.model.SolicitudChat
import ec.edu.puce.calmajoven.domain.usecase.CancelarSolicitudUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerDetallePsicologoUseCase
import ec.edu.puce.calmajoven.domain.usecase.ResultadoSolicitud
import ec.edu.puce.calmajoven.domain.usecase.SolicitarChatUseCase
import ec.edu.puce.calmajoven.domain.usecase.SugerirFrasesUseCase
import ec.edu.puce.calmajoven.ui.navigation.DetallePsicologoRuta
import ec.edu.puce.calmajoven.ui.state.DetallePsicologoUiState
import ec.edu.puce.calmajoven.ui.state.RedUiState
import ec.edu.puce.calmajoven.ui.state.SolicitudFormState
import ec.edu.puce.calmajoven.ui.state.mensajeRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DetallePsicologoViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val psicologoId: Long,
    private val obtenerDetalle: ObtenerDetallePsicologoUseCase,
    private val solicitarChat: SolicitarChatUseCase,
    private val cancelarSolicitud: CancelarSolicitudUseCase,
    private val sugerirFrases: SugerirFrasesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        DetallePsicologoUiState(
            formulario = SolicitudFormState(
                apodo = savedStateHandle[KEY_APODO] ?: "",
                mensaje = savedStateHandle[KEY_MENSAJE] ?: ""
            ),
            solicitud = solicitudGuardada()?.let { RedUiState.Success(it) } ?: RedUiState.Idle
        )
    )
    val uiState: StateFlow<DetallePsicologoUiState> = _uiState.asStateFlow()

    init {
        cargarDetalle()
    }

    fun cargarDetalle() {
        viewModelScope.launch {
            _uiState.update { it.copy(detalle = RedUiState.Loading) }
            val estado = when (val resultado = obtenerDetalle(psicologoId)) {
                is Resultado.Exito -> RedUiState.Success(resultado.datos)
                is Resultado.Fallo -> RedUiState.Error(resultado.error.mensajeRes())
            }
            _uiState.update { it.copy(detalle = estado) }
            if (estado is RedUiState.Success && _uiState.value.sugerencias.isEmpty()) {
                val frases = sugerirFrases(estado.datos.psicologo.nombre)
                _uiState.update { it.copy(sugerencias = frases) }
            }
        }
    }

    /** Toca una frase sugerida: si el mensaje está vacío lo inicia; si no, la agrega al final. */
    fun onSugerenciaElegida(frase: String) {
        val actual = _uiState.value.formulario.mensaje.trimEnd()
        onMensajeChange(if (actual.isEmpty()) frase else "$actual $frase")
    }

    fun onApodoChange(valor: String) = actualizarFormulario { it.copy(apodo = valor.take(24)) }

    fun onMensajeChange(valor: String) = actualizarFormulario {
        it.copy(mensaje = valor.take(SolicitarChatUseCase.MAX_MENSAJE), errorMensaje = null)
    }

    /** POST /solicitudes */
    fun enviarSolicitud() {
        val actual = _uiState.value
        if (actual.solicitud is RedUiState.Loading) return
        viewModelScope.launch {
            _uiState.update { it.copy(solicitud = RedUiState.Loading) }
            val form = actual.formulario
            when (val resultado = solicitarChat(psicologoId, form.apodo, form.mensaje)) {
                is ResultadoSolicitud.Enviada -> {
                    guardarSolicitud(resultado.solicitud)
                    _uiState.update { it.copy(solicitud = RedUiState.Success(resultado.solicitud)) }
                }
                is ResultadoSolicitud.Invalida -> _uiState.update {
                    it.copy(
                        solicitud = RedUiState.Idle,
                        formulario = it.formulario.copy(errorMensaje = resultado.error.mensajeRes())
                    )
                }
                is ResultadoSolicitud.Fallida -> _uiState.update {
                    it.copy(solicitud = RedUiState.Error(resultado.resultado.error.mensajeRes()))
                }
            }
        }
    }

    /** DELETE /solicitudes/{id} */
    fun cancelarSolicitudEnviada() {
        val enviada = (_uiState.value.solicitud as? RedUiState.Success)?.datos ?: return
        val id = enviada.id ?: return
        if (_uiState.value.cancelando) return
        viewModelScope.launch {
            _uiState.update { it.copy(cancelando = true) }
            when (val resultado = cancelarSolicitud(id)) {
                is Resultado.Exito -> {
                    listOf(KEY_SOLICITUD_ID, KEY_SOLICITUD_FECHA).forEach { savedStateHandle.remove<Any>(it) }
                    _uiState.update { it.copy(solicitud = RedUiState.Idle, cancelando = false) }
                }
                is Resultado.Fallo -> _uiState.update {
                    it.copy(solicitud = RedUiState.Error(resultado.error.mensajeRes()), cancelando = false)
                }
            }
        }
    }

    fun descartarErrorSolicitud() {
        _uiState.update {
            it.copy(solicitud = solicitudGuardada()?.let { s -> RedUiState.Success(s) } ?: RedUiState.Idle)
        }
    }

    private inline fun actualizarFormulario(transformar: (SolicitudFormState) -> SolicitudFormState) {
        _uiState.update { estado ->
            val nuevo = transformar(estado.formulario)
            savedStateHandle[KEY_APODO] = nuevo.apodo
            savedStateHandle[KEY_MENSAJE] = nuevo.mensaje
            estado.copy(formulario = nuevo)
        }
    }

    private fun guardarSolicitud(solicitud: SolicitudChat) {
        savedStateHandle[KEY_SOLICITUD_ID] = solicitud.id
        savedStateHandle[KEY_SOLICITUD_FECHA] = solicitud.fechaCreacion
    }

    private fun solicitudGuardada(): SolicitudChat? {
        val id = savedStateHandle.get<String>(KEY_SOLICITUD_ID) ?: return null
        return SolicitudChat(
            id = id,
            psicologoId = psicologoId,
            apodo = savedStateHandle[KEY_APODO] ?: "",
            mensaje = savedStateHandle[KEY_MENSAJE] ?: "",
            estado = EstadoSolicitud.PENDIENTE,
            fechaCreacion = savedStateHandle[KEY_SOLICITUD_FECHA] ?: 0L
        )
    }

    companion object {
        private const val KEY_APODO = "detalle_apodo"
        private const val KEY_MENSAJE = "detalle_mensaje"
        private const val KEY_SOLICITUD_ID = "detalle_solicitud_id"
        private const val KEY_SOLICITUD_FECHA = "detalle_solicitud_fecha"

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val contenedor = contenedor()
                val savedStateHandle = createSavedStateHandle()
                DetallePsicologoViewModel(
                    savedStateHandle = savedStateHandle,
                    // Argumento tipado de la ruta: no hay claves de texto ni conversiones manuales.
                    psicologoId = savedStateHandle.toRoute<DetallePsicologoRuta>().psicologoId,
                    obtenerDetalle = ObtenerDetallePsicologoUseCase(contenedor.psicologoRepository),
                    solicitarChat = SolicitarChatUseCase(contenedor.psicologoRepository),
                    cancelarSolicitud = CancelarSolicitudUseCase(contenedor.psicologoRepository),
                    sugerirFrases = SugerirFrasesUseCase(contenedor.sugeridorRespuestas)
                )
            }
        }
    }
}

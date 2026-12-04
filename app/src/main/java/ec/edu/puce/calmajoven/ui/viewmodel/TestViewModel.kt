package ec.edu.puce.calmajoven.ui.viewmodel

import android.database.SQLException
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.usecase.EvaluarEstresUseCase
import ec.edu.puce.calmajoven.domain.usecase.GuardarEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.ObtenerEvaluacionUseCase
import ec.edu.puce.calmajoven.domain.usecase.ResultadoEvaluacion
import ec.edu.puce.calmajoven.ui.state.DiagnosticoUiState
import ec.edu.puce.calmajoven.ui.state.OpcionRapida
import ec.edu.puce.calmajoven.ui.state.TestFormState
import ec.edu.puce.calmajoven.ui.state.mensajeRes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TestViewModel(
    private val savedStateHandle: SavedStateHandle,
    private val evaluarEstres: EvaluarEstresUseCase,
    private val guardarEvaluacion: GuardarEvaluacionUseCase,
    private val obtenerEvaluacion: ObtenerEvaluacionUseCase
) : ViewModel() {

    private val _formulario = MutableStateFlow(leerFormulario())
    val formulario: StateFlow<TestFormState> = _formulario.asStateFlow()

    private val _uiState = MutableStateFlow<DiagnosticoUiState>(DiagnosticoUiState.Idle)
    val uiState: StateFlow<DiagnosticoUiState> = _uiState.asStateFlow()

    init {
        // Tras la muerte del proceso solo sobrevive el id; el resultado completo se lee de Room.
        savedStateHandle.get<Long>(KEY_ULTIMO_ID)?.let { id ->
            viewModelScope.launch {
                obtenerEvaluacion(id)?.let { _uiState.value = DiagnosticoUiState.Success(it) }
            }
        }
    }

    fun onApodoChange(valor: String) {
        actualizarFormulario { it.copy(apodo = valor.take(EvaluarEstresUseCase.MAX_APODO)) }
    }

    fun onEdadChange(valor: String) {
        actualizarFormulario { it.copy(edadTexto = soloDigitos(valor)) }
    }

    fun onHorasSuenoChange(valor: String) {
        actualizarFormulario { it.copy(horasSuenoTexto = soloDecimal(valor)) }
    }

    fun onRespuestaChange(valor: String) {
        actualizarFormulario { it.copy(respuestaTexto = soloDigitos(valor), opcionRapida = null) }
    }

    fun onOpcionRapida(opcion: OpcionRapida) {
        actualizarFormulario { it.copy(respuestaTexto = opcion.valor.toString(), opcionRapida = opcion) }
    }

    fun evaluar() {
        if (_uiState.value is DiagnosticoUiState.Loading) return
        val form = _formulario.value
        when (val resultado = evaluarEstres(form.apodo, form.edadTexto, form.respuestaTexto, form.horasSuenoTexto)) {
            is ResultadoEvaluacion.Invalida ->
                _uiState.value = DiagnosticoUiState.Error(resultado.error.mensajeRes())

            is ResultadoEvaluacion.Valida -> viewModelScope.launch {
                _uiState.value = DiagnosticoUiState.Loading
                _uiState.value = try {
                    val id = guardarEvaluacion(resultado.evaluacion)
                    savedStateHandle[KEY_ULTIMO_ID] = id
                    DiagnosticoUiState.Success(resultado.evaluacion.copy(id = id))
                } catch (e: SQLException) {
                    DiagnosticoUiState.Error(R.string.error_guardado)
                }
            }
        }
    }

    fun nuevoTest() {
        (CLAVES_FORMULARIO + KEY_ULTIMO_ID).forEach { savedStateHandle.remove<Any>(it) }
        _formulario.value = TestFormState()
        _uiState.value = DiagnosticoUiState.Idle
    }

    private inline fun actualizarFormulario(transformar: (TestFormState) -> TestFormState) {
        val nuevo = transformar(_formulario.value).conErroresEnVivo()
        _formulario.value = nuevo
        savedStateHandle[KEY_APODO] = nuevo.apodo
        savedStateHandle[KEY_EDAD] = nuevo.edadTexto
        savedStateHandle[KEY_RESPUESTA] = nuevo.respuestaTexto
        savedStateHandle[KEY_SUENO] = nuevo.horasSuenoTexto
        savedStateHandle[KEY_OPCION] = nuevo.opcionRapida?.name
        if (_uiState.value is DiagnosticoUiState.Error) _uiState.value = DiagnosticoUiState.Idle
    }

    private fun TestFormState.conErroresEnVivo() = copy(
        errorRespuesta = evaluarEstres.validarRespuesta(respuestaTexto)?.mensajeRes(),
        errorEdad = evaluarEstres.validarEdadEnVivo(edadTexto)?.mensajeRes(),
        errorHorasSueno = evaluarEstres.validarHorasSueno(horasSuenoTexto)?.mensajeRes()
    )

    private fun leerFormulario() = TestFormState(
        apodo = savedStateHandle[KEY_APODO] ?: "",
        edadTexto = savedStateHandle[KEY_EDAD] ?: "",
        respuestaTexto = savedStateHandle[KEY_RESPUESTA] ?: "",
        horasSuenoTexto = savedStateHandle[KEY_SUENO] ?: "",
        opcionRapida = savedStateHandle.get<String>(KEY_OPCION)
            ?.let { nombre -> OpcionRapida.entries.firstOrNull { it.name == nombre } }
    ).conErroresEnVivo()

    companion object {
        private const val KEY_APODO = "test_apodo"
        private const val KEY_EDAD = "test_edad"
        private const val KEY_RESPUESTA = "test_respuesta"
        private const val KEY_OPCION = "test_opcion"
        private const val KEY_SUENO = "test_horas_sueno"
        const val KEY_ULTIMO_ID = "test_ultimo_id"
        private val CLAVES_FORMULARIO = listOf(KEY_APODO, KEY_EDAD, KEY_RESPUESTA, KEY_OPCION, KEY_SUENO)
        private const val MAX_DIGITOS = 2

        private const val MAX_CARACTERES_SUENO = 4

        private fun soloDigitos(valor: String) = valor.filter(Char::isDigit).take(MAX_DIGITOS)

        /** Dígitos y un solo separador decimal ("7,5"); el rango 0-24 lo valida el caso de uso. */
        private fun soloDecimal(valor: String): String {
            var separador = false
            return valor.filter { c ->
                when {
                    c.isDigit() -> true
                    (c == ',' || c == '.') && !separador -> { separador = true; true }
                    else -> false
                }
            }.take(MAX_CARACTERES_SUENO)
        }

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val repositorio = contenedor().evaluacionRepository
                TestViewModel(
                    savedStateHandle = createSavedStateHandle(),
                    evaluarEstres = EvaluarEstresUseCase(),
                    guardarEvaluacion = GuardarEvaluacionUseCase(repositorio),
                    obtenerEvaluacion = ObtenerEvaluacionUseCase(repositorio)
                )
            }
        }
    }
}

package ec.edu.puce.calmajoven.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import ec.edu.puce.calmajoven.R
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.domain.model.PreguntaDia
import ec.edu.puce.calmajoven.ui.components.diagnosticoRes
import ec.edu.puce.calmajoven.ui.components.etiquetaRes
import ec.edu.puce.calmajoven.ui.components.recomendacionRes
import ec.edu.puce.calmajoven.ui.components.textoHoras
import ec.edu.puce.calmajoven.ui.state.DiagnosticoUiState
import ec.edu.puce.calmajoven.ui.state.OpcionRapida
import ec.edu.puce.calmajoven.ui.state.TestFormState
import ec.edu.puce.calmajoven.ui.theme.CalmaJovenTheme
import ec.edu.puce.calmajoven.ui.viewmodel.TestViewModel

private val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

/** Contenedor con estado: obtiene el ViewModel y traduce sus StateFlow en parámetros. */
@Composable
fun TestRoute(
    onIrAAyuda: () -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: TestViewModel = viewModel(factory = TestViewModel.Factory)
) {
    val formulario by viewModel.formulario.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val preguntas by viewModel.preguntas.collectAsStateWithLifecycle()
    TestScreen(
        formulario = formulario,
        uiState = uiState,
        preguntasDia = preguntas,
        onPreguntaDiaChange = viewModel::onPreguntaDiaChange,
        onApodoChange = viewModel::onApodoChange,
        onEdadChange = viewModel::onEdadChange,
        onHorasSuenoChange = viewModel::onHorasSuenoChange,
        onRespuestaChange = viewModel::onRespuestaChange,
        onOpcionRapida = viewModel::onOpcionRapida,
        onEvaluar = viewModel::evaluar,
        onNuevoTest = viewModel::nuevoTest,
        onIrAAyuda = onIrAAyuda,
        bottomBar = bottomBar
    )
}

/** Vista sin estado: solo dibuja lo que recibe y emite eventos hacia arriba. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun TestScreen(
    formulario: TestFormState,
    uiState: DiagnosticoUiState,
    preguntasDia: List<PreguntaDia>,
    onPreguntaDiaChange: (Long, Boolean) -> Unit,
    onApodoChange: (String) -> Unit,
    onEdadChange: (String) -> Unit,
    onHorasSuenoChange: (String) -> Unit,
    onRespuestaChange: (String) -> Unit,
    onOpcionRapida: (OpcionRapida) -> Unit,
    onEvaluar: () -> Unit,
    onNuevoTest: () -> Unit,
    onIrAAyuda: () -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val focusManager = LocalFocusManager.current
    val resultadoRequester = remember { BringIntoViewRequester() }
    val evaluar = {
        focusManager.clearFocus()
        onEvaluar()
    }

    LaunchedEffect(uiState) {
        if (uiState !is DiagnosticoUiState.Idle) resultadoRequester.bringIntoView()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.titulo_test)) }) },
        bottomBar = bottomBar
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BurbujaAsistente()

            FormularioEvaluacion(
                formulario = formulario,
                respuestaConError = uiState is DiagnosticoUiState.Error,
                onApodoChange = onApodoChange,
                onEdadChange = onEdadChange,
                onHorasSuenoChange = onHorasSuenoChange,
                onRespuestaChange = onRespuestaChange,
                onOpcionRapida = onOpcionRapida,
                onEnviar = evaluar
            )

            PreguntasDelDia(
                preguntas = preguntasDia,
                respuestasSi = formulario.respuestasDia,
                onCambio = onPreguntaDiaChange
            )

            Button(
                onClick = evaluar,
                enabled = uiState !is DiagnosticoUiState.Loading,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Text(stringResource(R.string.boton_evaluar))
            }

            ResultadoDiagnostico(
                uiState = uiState,
                onNuevoTest = onNuevoTest,
                onIrAAyuda = onIrAAyuda,
                modifier = Modifier.bringIntoViewRequester(resultadoRequester)
            )
        }
    }
}

/**
 * Formulario sin estado: recibe los valores y emite eventos, así se reutiliza y se prueba
 * en vistas previas sin ViewModel (state hoisting).
 */
@Composable
fun FormularioEvaluacion(
    formulario: TestFormState,
    respuestaConError: Boolean,
    onApodoChange: (String) -> Unit,
    onEdadChange: (String) -> Unit,
    onHorasSuenoChange: (String) -> Unit,
    onRespuestaChange: (String) -> Unit,
    onOpcionRapida: (OpcionRapida) -> Unit,
    onEnviar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(16.dp)) {
        OutlinedTextField(
            value = formulario.apodo,
            onValueChange = onApodoChange,
            label = { Text(stringResource(R.string.campo_apodo)) },
            supportingText = { Text(stringResource(R.string.campo_apodo_ayuda)) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Words,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = formulario.edadTexto,
            onValueChange = onEdadChange,
            label = { Text(stringResource(R.string.campo_edad)) },
            supportingText = {
                Text(stringResource(formulario.errorEdad ?: R.string.campo_edad_ayuda))
            },
            isError = formulario.errorEdad != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = formulario.horasSuenoTexto,
            onValueChange = onHorasSuenoChange,
            label = { Text(stringResource(R.string.campo_horas_sueno)) },
            supportingText = {
                Text(stringResource(formulario.errorHorasSueno ?: R.string.campo_horas_sueno_ayuda))
            },
            isError = formulario.errorHorasSueno != null,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Decimal,
                imeAction = ImeAction.Next
            ),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = formulario.respuestaTexto,
            onValueChange = onRespuestaChange,
            label = { Text(stringResource(R.string.campo_respuesta)) },
            supportingText = {
                Text(stringResource(formulario.errorRespuesta ?: R.string.campo_respuesta_ayuda))
            },
            isError = formulario.errorRespuesta != null || respuestaConError,
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { onEnviar() }),
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = stringResource(R.string.opciones_rapidas),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        BotonesPuntajeRapido(
            seleccionada = formulario.opcionRapida,
            onOpcionRapida = onOpcionRapida
        )
    }
}

/** Preguntas cortas sobre el día (contenido dinámico). Cada «sí» suma un punto al resultado. */
@Composable
private fun PreguntasDelDia(
    preguntas: List<PreguntaDia>,
    respuestasSi: Set<Long>,
    onCambio: (Long, Boolean) -> Unit
) {
    if (preguntas.isEmpty()) return
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
            text = stringResource(R.string.preguntas_dia_titulo),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.preguntas_dia_ayuda),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        preguntas.forEach { pregunta ->
            val marcada = pregunta.id in respuestasSi
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .toggleable(value = marcada, role = Role.Switch, onValueChange = { onCambio(pregunta.id, it) })
            ) {
                Text(
                    text = pregunta.texto,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 12.dp)
                )
                // La fila completa es el objetivo táctil; el Switch solo refleja el estado.
                Switch(checked = marcada, onCheckedChange = null)
            }
        }
    }
}

@Composable
private fun BurbujaAsistente() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(
                imageVector = Icons.Filled.Face,
                contentDescription = stringResource(R.string.cd_asistente),
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.asistente_nombre),
                    style = MaterialTheme.typography.labelLarge
                )
                Text(
                    text = stringResource(R.string.asistente_saludo),
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = stringResource(R.string.pregunta_estres),
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.semantics { heading() }
                )
            }
        }
    }
}

@Composable
private fun BotonesPuntajeRapido(
    seleccionada: OpcionRapida?,
    onOpcionRapida: (OpcionRapida) -> Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
            .fillMaxWidth()
            .selectableGroup()
    ) {
        OpcionRapida.entries.forEach { opcion ->
            val activa = opcion == seleccionada
            val modificador = Modifier
                .weight(1f)
                .heightIn(min = 48.dp)
                .semantics {
                    selected = activa
                    role = Role.RadioButton
                }
            val contenido: @Composable () -> Unit = {
                if (activa) {
                    Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(stringResource(opcion.etiquetaRes()), maxLines = 1)
            }
            if (activa) {
                Button(
                    onClick = { onOpcionRapida(opcion) },
                    modifier = modificador,
                    contentPadding = ButtonDefaults.TextButtonContentPadding
                ) { contenido() }
            } else {
                OutlinedButton(
                    onClick = { onOpcionRapida(opcion) },
                    modifier = modificador,
                    contentPadding = ButtonDefaults.TextButtonContentPadding
                ) { contenido() }
            }
        }
    }
}

@Composable
private fun ResultadoDiagnostico(
    uiState: DiagnosticoUiState,
    onNuevoTest: () -> Unit,
    onIrAAyuda: () -> Unit,
    modifier: Modifier = Modifier
) {
    AnimatedContent(
        targetState = uiState,
        contentKey = { it::class },
        transitionSpec = {
            fadeIn(tween(220, easing = EaseOut)) togetherWith fadeOut(tween(150, easing = EaseOut))
        },
        label = "resultado",
        modifier = modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) { estado ->
        when (estado) {
            DiagnosticoUiState.Idle -> Text(
                text = stringResource(R.string.estado_idle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            DiagnosticoUiState.Loading -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(vertical = 8.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text(stringResource(R.string.estado_loading), style = MaterialTheme.typography.bodyLarge)
            }

            is DiagnosticoUiState.Success -> TarjetaResultado(
                evaluacion = estado.evaluacion,
                onNuevoTest = onNuevoTest,
                onIrAAyuda = onIrAAyuda
            )

            is DiagnosticoUiState.Error -> TarjetaError(mensaje = stringResource(estado.mensaje))
        }
    }
}

@Composable
private fun TarjetaResultado(
    evaluacion: EvaluacionEmocional,
    onNuevoTest: () -> Unit,
    onIrAAyuda: () -> Unit
) {
    val nivel = evaluacion.diagnostico
    val esquema = MaterialTheme.colorScheme
    val (fondo, texto) = when (nivel) {
        NivelEstres.CALMA -> esquema.primaryContainer to esquema.onPrimaryContainer
        NivelEstres.MODERADO -> esquema.tertiaryContainer to esquema.onTertiaryContainer
        NivelEstres.ALTO -> esquema.errorContainer to esquema.onErrorContainer
    }
    val saludo = if (evaluacion.apodo.isBlank()) {
        stringResource(R.string.resultado_saludo_anonimo)
    } else {
        stringResource(R.string.resultado_saludo, evaluacion.apodo)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = fondo, contentColor = texto),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(stringResource(R.string.resultado_titulo), style = MaterialTheme.typography.labelLarge)
            Text(saludo, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(nivel.diagnosticoRes()),
                style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.resultado_puntaje, evaluacion.puntaje),
                style = MaterialTheme.typography.bodyMedium
            )
            LinearProgressIndicator(
                progress = { evaluacion.puntaje / NivelEstres.PUNTAJE_VALIDO.last.toFloat() },
                color = texto,
                trackColor = texto.copy(alpha = 0.18f),
                drawStopIndicator = {},
                modifier = Modifier.fillMaxWidth()
            )
            if (evaluacion.puntosDia > 0) {
                Text(
                    text = pluralStringResource(R.plurals.resultado_puntos_dia, evaluacion.puntosDia, evaluacion.puntosDia),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            evaluacion.horasSueno?.let { horas ->
                Text(
                    text = stringResource(R.string.resultado_horas_sueno, textoHoras(horas)),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Spacer(Modifier.size(4.dp))
            Text(stringResource(R.string.resultado_recomendacion), style = MaterialTheme.typography.labelLarge)
            Text(stringResource(nivel.recomendacionRes()), style = MaterialTheme.typography.bodyLarge)
            if (evaluacion.suenoInsuficiente) {
                Text(
                    text = stringResource(R.string.consejo_sueno),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Text(
                text = stringResource(R.string.resultado_aviso),
                style = MaterialTheme.typography.bodyMedium,
                color = texto.copy(alpha = 0.85f)
            )
            if (nivel == NivelEstres.ALTO) {
                Button(
                    onClick = onIrAAyuda,
                    colors = ButtonDefaults.buttonColors(containerColor = texto, contentColor = fondo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) { Text(stringResource(R.string.boton_ir_ayuda)) }
            }
            TextButton(
                onClick = onNuevoTest,
                colors = ButtonDefaults.textButtonColors(contentColor = texto),
                modifier = Modifier.heightIn(min = 48.dp)
            ) { Text(stringResource(R.string.boton_nuevo_test)) }
        }
    }
}

@Composable
private fun TarjetaError(mensaje: String) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer,
            contentColor = MaterialTheme.colorScheme.onErrorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Warning, contentDescription = null)
            Spacer(Modifier.width(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(stringResource(R.string.error_titulo), style = MaterialTheme.typography.titleMedium)
                Text(mensaje, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Preview(name = "Test · claro", showBackground = true)
@Preview(name = "Test · oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun TestScreenPreview() {
    CalmaJovenTheme {
        TestScreen(
            formulario = TestFormState(
                apodo = "Sol",
                horasSuenoTexto = "5,5",
                respuestaTexto = "5",
                opcionRapida = OpcionRapida.MEDIO
            ),
            uiState = DiagnosticoUiState.Success(
                EvaluacionEmocional(
                    id = 1,
                    apodo = "Sol",
                    edad = 17,
                    puntaje = 5,
                    diagnostico = NivelEstres.MODERADO,
                    fechaRegistro = 0L,
                    horasSueno = 5.5
                )
            ),
            preguntasDia = listOf(PreguntaDia(1, "¿Dormiste mal anoche?"), PreguntaDia(2, "¿Te sentiste solo o sola hoy?")),
            onPreguntaDiaChange = { _, _ -> },
            onApodoChange = {},
            onEdadChange = {},
            onHorasSuenoChange = {},
            onRespuestaChange = {},
            onOpcionRapida = {},
            onEvaluar = {},
            onNuevoTest = {},
            onIrAAyuda = {},
            bottomBar = {}
        )
    }
}

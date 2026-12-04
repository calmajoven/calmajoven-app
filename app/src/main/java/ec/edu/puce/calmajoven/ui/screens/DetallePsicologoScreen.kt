package ec.edu.puce.calmajoven.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Surface
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import android.widget.Toast
import android.net.Uri
import android.content.Intent
import android.content.Context
import android.content.ActivityNotFoundException
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.DetallePsicologo
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.model.SolicitudChat
import ec.edu.puce.calmajoven.domain.usecase.SolicitarChatUseCase
import ec.edu.puce.calmajoven.ui.state.DetallePsicologoUiState
import ec.edu.puce.calmajoven.ui.state.RedUiState
import ec.edu.puce.calmajoven.ui.state.SolicitudFormState
import ec.edu.puce.calmajoven.ui.theme.CalmaJovenTheme
import ec.edu.puce.calmajoven.ui.viewmodel.DetallePsicologoViewModel

@Composable
fun DetallePsicologoRoute(
    onVolver: () -> Unit,
    viewModel: DetallePsicologoViewModel = viewModel(factory = DetallePsicologoViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    DetallePsicologoScreen(
        uiState = uiState,
        onVolver = onVolver,
        onReintentar = viewModel::cargarDetalle,
        onApodoChange = viewModel::onApodoChange,
        onMensajeChange = viewModel::onMensajeChange,
        onSugerencia = viewModel::onSugerenciaElegida,
        onEnviar = viewModel::enviarSolicitud,
        onCancelarSolicitud = viewModel::cancelarSolicitudEnviada,
        onDescartarError = viewModel::descartarErrorSolicitud
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetallePsicologoScreen(
    uiState: DetallePsicologoUiState,
    onVolver: () -> Unit,
    onReintentar: () -> Unit,
    onApodoChange: (String) -> Unit,
    onMensajeChange: (String) -> Unit,
    onSugerencia: (String) -> Unit,
    onEnviar: () -> Unit,
    onCancelarSolicitud: () -> Unit,
    onDescartarError: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.titulo_detalle)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_volver))
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            when (val detalle = uiState.detalle) {
                RedUiState.Idle, RedUiState.Loading -> Column(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator()
                    Text(stringResource(R.string.detalle_cargando), style = MaterialTheme.typography.bodyLarge)
                }

                is RedUiState.Error -> Column(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                    Text(stringResource(detalle.mensaje), style = MaterialTheme.typography.bodyLarge)
                    Button(onClick = onReintentar, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.accion_reintentar))
                    }
                }

                is RedUiState.Success -> ContenidoDetalle(
                    detalle = detalle.datos,
                    formulario = uiState.formulario,
                    solicitud = uiState.solicitud,
                    cancelando = uiState.cancelando,
                    sugerencias = uiState.sugerencias,
                    onApodoChange = onApodoChange,
                    onMensajeChange = onMensajeChange,
                    onSugerencia = onSugerencia,
                    onEnviar = onEnviar,
                    onCancelarSolicitud = onCancelarSolicitud,
                    onDescartarError = onDescartarError
                )
            }
        }
    }
}

@Composable
private fun ContenidoDetalle(
    detalle: DetallePsicologo,
    formulario: SolicitudFormState,
    solicitud: RedUiState<SolicitudChat>,
    cancelando: Boolean,
    sugerencias: List<String>,
    onApodoChange: (String) -> Unit,
    onMensajeChange: (String) -> Unit,
    onSugerencia: (String) -> Unit,
    onEnviar: () -> Unit,
    onCancelarSolicitud: () -> Unit,
    onDescartarError: () -> Unit
) {
    val psicologo = detalle.psicologo
    val contexto = LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (!detalle.actualizadoDesdeServidor) {
            Aviso(icono = { Icon(Icons.Filled.Info, contentDescription = null) }, texto = stringResource(R.string.detalle_desde_cache))
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = psicologo.nombre,
                    style = MaterialTheme.typography.headlineSmall,
                    modifier = Modifier.semantics { heading() }
                )
                Text(psicologo.especialidad, style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.detalle_horario, psicologo.horario), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.detalle_modalidad, psicologo.modalidad), style = MaterialTheme.typography.bodyMedium)
                Text(stringResource(R.string.detalle_ciudad, psicologo.ciudad), style = MaterialTheme.typography.bodyMedium)
                if (psicologo.descripcion.isNotBlank()) {
                    Text(psicologo.descripcion, style = MaterialTheme.typography.bodyLarge)
                }
                Text(
                    text = stringResource(
                        if (psicologo.disponible) R.string.psicologo_disponible else R.string.psicologo_no_disponible
                    ),
                    style = MaterialTheme.typography.labelLarge,
                    color = if (psicologo.disponible) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                )
                psicologo.enlaceChat?.let { enlace ->
                    FilledTonalButton(
                        onClick = { abrirEnlace(contexto, enlace) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text(stringResource(R.string.detalle_abrir_chat, psicologo.nombre))
                    }
                }
            }
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }
        ) {
            when (solicitud) {
                is RedUiState.Success -> SolicitudEnviada(solicitud.datos, psicologo, cancelando, onCancelarSolicitud)
                is RedUiState.Error -> {
                    Aviso(
                        icono = { Icon(Icons.Filled.Warning, contentDescription = null) },
                        texto = stringResource(solicitud.mensaje),
                        esError = true
                    )
                    TextButton(onClick = onDescartarError, modifier = Modifier.heightIn(min = 48.dp)) {
                        Text(stringResource(R.string.accion_entendido))
                    }
                }
                RedUiState.Idle, RedUiState.Loading -> FormularioSolicitud(
                    nombreVoluntario = psicologo.nombre,
                    formulario = formulario,
                    habilitado = psicologo.disponible,
                    enviando = solicitud is RedUiState.Loading,
                    sugerencias = sugerencias,
                    onApodoChange = onApodoChange,
                    onMensajeChange = onMensajeChange,
                    onSugerencia = onSugerencia,
                    onEnviar = onEnviar
                )
            }
        }
    }
}

/** El enlace ya viene validado como https desde la capa de datos. */
private fun abrirEnlace(contexto: Context, enlace: String) {
    try {
        contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(enlace)))
    } catch (e: ActivityNotFoundException) {
        Toast.makeText(contexto, R.string.detalle_sin_navegador, Toast.LENGTH_SHORT).show()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun FormularioSolicitud(
    nombreVoluntario: String,
    formulario: SolicitudFormState,
    habilitado: Boolean,
    enviando: Boolean,
    sugerencias: List<String>,
    onApodoChange: (String) -> Unit,
    onMensajeChange: (String) -> Unit,
    onSugerencia: (String) -> Unit,
    onEnviar: () -> Unit
) {
    Text(
        text = stringResource(R.string.solicitud_titulo),
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.semantics { heading() }
    )
    // Saludo del voluntario: es el mensaje al que Smart Reply sugiere respuestas.
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = MaterialTheme.shapes.medium
    ) {
        Text(
            text = stringResource(R.string.solicitud_saludo, nombreVoluntario),
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
        )
    }
    if (habilitado && sugerencias.isNotEmpty()) {
        Text(
            text = stringResource(R.string.solicitud_sugerencias),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            sugerencias.forEach { frase ->
                SuggestionChip(
                    onClick = { onSugerencia(frase) },
                    label = { Text(frase) },
                    enabled = !enviando,
                    modifier = Modifier.heightIn(min = 48.dp)
                )
            }
        }
    }
    OutlinedTextField(
        value = formulario.apodo,
        onValueChange = onApodoChange,
        label = { Text(stringResource(R.string.campo_apodo)) },
        singleLine = true,
        enabled = habilitado && !enviando,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = formulario.mensaje,
        onValueChange = onMensajeChange,
        label = { Text(stringResource(R.string.campo_mensaje)) },
        supportingText = {
            Text(
                formulario.errorMensaje?.let { stringResource(it) } ?: stringResource(
                    R.string.campo_mensaje_contador,
                    formulario.mensaje.length,
                    SolicitarChatUseCase.MAX_MENSAJE
                )
            )
        },
        isError = formulario.errorMensaje != null,
        minLines = 3,
        enabled = habilitado && !enviando,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
        modifier = Modifier.fillMaxWidth()
    )
    Button(
        onClick = onEnviar,
        enabled = habilitado && !enviando,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
    ) {
        if (enviando) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(Modifier.width(12.dp))
        }
        Text(stringResource(if (enviando) R.string.solicitud_enviando else R.string.solicitud_enviar))
    }
    if (!habilitado) {
        Text(
            text = stringResource(R.string.solicitud_no_disponible),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun SolicitudEnviada(
    solicitud: SolicitudChat,
    psicologo: PsicologoVoluntario,
    cancelando: Boolean,
    onCancelar: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.solicitud_enviada_titulo), style = MaterialTheme.typography.titleMedium)
            }
            Text(
                text = stringResource(R.string.solicitud_enviada_detalle, psicologo.nombre, psicologo.horario),
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = stringResource(R.string.solicitud_numero, solicitud.id.orEmpty()),
                style = MaterialTheme.typography.labelLarge
            )
            OutlinedButton(
                onClick = onCancelar,
                enabled = !cancelando,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                if (cancelando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                    Spacer(Modifier.width(8.dp))
                }
                Text(stringResource(if (cancelando) R.string.solicitud_cancelando else R.string.solicitud_cancelar))
            }
        }
    }
}

@Composable
private fun Aviso(icono: @Composable () -> Unit, texto: String, esError: Boolean = false) {
    val esquema = MaterialTheme.colorScheme
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (esError) esquema.errorContainer else esquema.secondaryContainer,
            contentColor = if (esError) esquema.onErrorContainer else esquema.onSecondaryContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            icono()
            Spacer(Modifier.width(12.dp))
            Text(texto, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(name = "Detalle · claro", showBackground = true)
@Preview(name = "Detalle · oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun DetallePsicologoPreview() {
    CalmaJovenTheme(dynamicColor = false) {
        DetallePsicologoScreen(
            uiState = DetallePsicologoUiState(
                detalle = RedUiState.Success(
                    DetallePsicologo(
                        PsicologoVoluntario(
                            1, "Dra. Ana", "Psicología clínica juvenil", "Lun a Vie · 15:00–18:00",
                            "Chat y videollamada", "Quito", "Acompaña a adolescentes con estrés académico.", true
                        ),
                        actualizadoDesdeServidor = false
                    )
                ),
                formulario = SolicitudFormState(mensaje = "Hola, quisiera conversar."),
                sugerencias = listOf("Hola", "Necesito ayuda", "Gracias")
            ),
            onVolver = {},
            onReintentar = {},
            onApodoChange = {},
            onMensajeChange = {},
            onSugerencia = {},
            onEnviar = {},
            onCancelarSolicitud = {},
            onDescartarError = {}
        )
    }
}

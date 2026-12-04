package ec.edu.puce.calmajoven.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.ui.components.abrirMarcador
import ec.edu.puce.calmajoven.ui.state.ApoyoUiState
import ec.edu.puce.calmajoven.ui.state.RedUiState
import ec.edu.puce.calmajoven.ui.theme.CalmaJovenTheme
import ec.edu.puce.calmajoven.ui.viewmodel.ApoyoViewModel
import kotlinx.coroutines.launch

@Composable
fun ApoyoRoute(
    onAbrirPsicologo: (Long) -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: ApoyoViewModel = viewModel(factory = ApoyoViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    SupportScreen(
        uiState = uiState,
        onSincronizar = viewModel::sincronizar,
        onSoloDisponiblesChange = viewModel::onSoloDisponiblesChange,
        onAvisoSincronizacionMostrado = viewModel::avisoSincronizacionMostrado,
        onAbrirPsicologo = onAbrirPsicologo,
        bottomBar = bottomBar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SupportScreen(
    uiState: ApoyoUiState,
    onSincronizar: () -> Unit,
    onSoloDisponiblesChange: (Boolean) -> Unit,
    onAvisoSincronizacionMostrado: () -> Unit,
    onAbrirPsicologo: (Long) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val sincronizando = uiState.sincronizacion is RedUiState.Loading
    val textoReintentar = stringResource(R.string.accion_reintentar)

    // Los resultados de red se muestran como avisos breves; la lista sigue viniendo de Room.
    val avisoSincronizacion = when (val estado = uiState.sincronizacion) {
        is RedUiState.Success -> pluralStringResource(R.plurals.sincronizacion_exito, estado.datos, estado.datos)
        is RedUiState.Error -> stringResource(estado.mensaje)
        else -> null
    }
    LaunchedEffect(uiState.sincronizacion) {
        val mensaje = avisoSincronizacion ?: return@LaunchedEffect
        val esError = uiState.sincronizacion is RedUiState.Error
        val resultado = snackbarHostState.showSnackbar(
            message = mensaje,
            actionLabel = if (esError) textoReintentar else null
        )
        onAvisoSincronizacionMostrado()
        if (resultado == SnackbarResult.ActionPerformed) onSincronizar()
    }

    val marcar: (LineaAyuda) -> Unit = { linea ->
        if (!abrirMarcador(context, linea.telefono)) {
            scope.launch {
                snackbarHostState.showSnackbar(context.getString(R.string.error_sin_marcador, linea.telefono))
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.titulo_ayuda)) }) },
        bottomBar = bottomBar,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { if (!sincronizando) onSincronizar() },
                icon = { Icon(Icons.Filled.Refresh, contentDescription = null) },
                text = { Text(stringResource(R.string.accion_actualizar_directorio)) }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (sincronizando) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            } else {
                Spacer(Modifier.size(4.dp))
            }

            val principal = uiState.lineas.firstOrNull { it.esPrincipal }
            if (principal != null) {
                BotonSos(
                    onClick = { marcar(principal) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
                Text(
                    text = stringResource(R.string.sos_descripcion, principal.nombre),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
            uiState.lineas.filterNot { it.esPrincipal }.forEach { linea ->
                OutlinedButton(
                    onClick = { marcar(linea) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .padding(horizontal = 16.dp)
                ) {
                    Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.linea_boton, linea.nombre, linea.telefono))
                }
            }

            EncabezadoDirectorio(
                soloDisponibles = uiState.soloDisponibles,
                onSoloDisponiblesChange = onSoloDisponiblesChange
            )
            if (uiState.psicologos.isEmpty()) {
                Text(
                    text = stringResource(
                        when {
                            sincronizando -> R.string.psicologos_descargando
                            uiState.soloDisponibles -> R.string.psicologos_sin_disponibles
                            else -> R.string.psicologos_vacio
                        }
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    // Cada tarjeta trae su margen de 8 dp; abajo queda espacio para que el FAB no la tape.
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 88.dp)
                ) {
                    items(items = uiState.psicologos, key = { it.id }) { psicologo ->
                        TarjetaPsicologo(psicologo = psicologo, onIrAlChat = { onAbrirPsicologo(psicologo.id) })
                    }
                }
            }
        }
    }
}

/** Título de la lista con el filtro local «Solo disponibles» (consulta de Room, sin red). */
@Composable
private fun EncabezadoDirectorio(soloDisponibles: Boolean, onSoloDisponiblesChange: (Boolean) -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, top = 8.dp)
    ) {
        Text(
            text = stringResource(R.string.titulo_psicologos),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .toggleable(
                    value = soloDisponibles,
                    role = Role.Switch,
                    onValueChange = onSoloDisponiblesChange
                )
                .padding(horizontal = 8.dp)
        ) {
            Text(
                text = stringResource(R.string.filtro_solo_disponibles),
                style = MaterialTheme.typography.labelLarge
            )
            Spacer(Modifier.width(8.dp))
            // onCheckedChange = null: la fila completa es el objetivo táctil (accesibilidad).
            Switch(checked = soloDisponibles, onCheckedChange = null)
        }
    }
}

@Composable
private fun BotonSos(onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.error,
            contentColor = MaterialTheme.colorScheme.onError
        ),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Phone,
            contentDescription = stringResource(R.string.cd_telefono),
            modifier = Modifier.size(24.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(stringResource(R.string.sos_boton), style = MaterialTheme.typography.titleMedium)
    }
}

@Composable
private fun TarjetaPsicologo(psicologo: PsicologoVoluntario, onIrAlChat: () -> Unit) {
    // Tarjeta Material 3 con roles del tema (sin colores fijos), forma y margen estándar.
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Person,
                contentDescription = stringResource(R.string.cd_psicologo),
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(32.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(psicologo.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = psicologo.especialidad,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(psicologo.horario, style = MaterialTheme.typography.bodyMedium)
                if (!psicologo.disponible) {
                    Text(
                        text = stringResource(R.string.psicologo_no_disponible),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
            Spacer(Modifier.width(8.dp))
            FilledTonalButton(onClick = onIrAlChat, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(stringResource(R.string.boton_chat))
            }
        }
    }
}

@Preview(name = "Ayuda · claro", showBackground = true)
@Preview(name = "Ayuda · oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SupportScreenPreview() {
    CalmaJovenTheme(dynamicColor = false) {
        SupportScreen(
            uiState = ApoyoUiState(
                cargando = false,
                lineas = listOf(
                    LineaAyuda(1, "ECU 911", "911", "Emergencias", esPrincipal = true),
                    LineaAyuda(2, "Ministerio de Salud Pública", "171", "Salud", esPrincipal = false)
                ),
                psicologos = listOf(
                    PsicologoVoluntario(1, "Dra. Ana", "Psicología clínica juvenil", "Lun a Vie · 15:00–18:00", "Chat", "Quito", "", true),
                    PsicologoVoluntario(2, "Dr. Luis", "Manejo de ansiedad", "Sáb · 09:00–12:00", "Chat", "Guayaquil", "", false)
                )
            ),
            onSincronizar = {},
            onSoloDisponiblesChange = {},
            onAvisoSincronizacionMostrado = {},
            onAbrirPsicologo = {},
            bottomBar = {}
        )
    }
}

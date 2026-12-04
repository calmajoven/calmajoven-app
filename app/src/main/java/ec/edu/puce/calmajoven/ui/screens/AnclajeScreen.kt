package ec.edu.puce.calmajoven.ui.screens

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.res.Configuration
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.ui.components.rememberMiniatura
import ec.edu.puce.calmajoven.ui.state.AnclajeUiState
import ec.edu.puce.calmajoven.ui.state.EstadoReconocimiento
import ec.edu.puce.calmajoven.ui.theme.CalmaJovenTheme
import ec.edu.puce.calmajoven.ui.viewmodel.AnclajeViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

private val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

@Composable
fun AnclajeRoute(
    onVolver: () -> Unit,
    viewModel: AnclajeViewModel = viewModel(factory = AnclajeViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val alcance = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    val textoSinCamara = stringResource(R.string.anclaje_sin_camara)

    // La cámara es otra app: si el sistema mata la nuestra mientras está abierta,
    // la URI pendiente se recupera de rememberSaveable al volver.
    var fotoPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
        val uri = fotoPendiente
        fotoPendiente = null
        if (tomada && uri != null) viewModel.onImagenSeleccionada(uri)
    }
    // Selector de fotos del sistema: no requiere permisos de almacenamiento.
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        uri?.let { viewModel.onImagenSeleccionada(it.toString()) }
    }

    AnclajeScreen(
        uiState = uiState,
        snackbarHostState = snackbarHostState,
        onVolver = onVolver,
        onTomarFoto = {
            alcance.launch {
                val uri = crearUriFoto(contexto)
                fotoPendiente = uri.toString()
                try {
                    camara.launch(uri)
                } catch (e: ActivityNotFoundException) {
                    fotoPendiente = null
                    snackbarHostState.showSnackbar(textoSinCamara)
                }
            }
        },
        onElegirFoto = {
            galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        },
        onObjetoNombrado = viewModel::onObjetoNombrado,
        onReintentar = viewModel::reintentar
    )
}

/** Archivo temporal en caché compartido solo con la cámara (FileProvider, sin permisos de almacenamiento). */
private suspend fun crearUriFoto(contexto: Context): Uri = withContext(Dispatchers.IO) {
    val carpeta = File(contexto.cacheDir, "fotos").apply { mkdirs() }
    // Solo se conserva la foto del ejercicio actual.
    carpeta.listFiles()?.forEach { it.delete() }
    val archivo = File(carpeta, "anclaje_${System.currentTimeMillis()}.jpg")
    FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", archivo)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnclajeScreen(
    uiState: AnclajeUiState,
    snackbarHostState: SnackbarHostState,
    onVolver: () -> Unit,
    onTomarFoto: () -> Unit,
    onElegirFoto: () -> Unit,
    onObjetoNombrado: (String) -> Unit,
    onReintentar: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.anclaje_titulo)) },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cd_volver))
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(stringResource(R.string.anclaje_intro), style = MaterialTheme.typography.bodyLarge)

            PasoUnoConCamara(onTomarFoto = onTomarFoto, onElegirFoto = onElegirFoto)

            rememberMiniatura(uiState.imagenUri)?.let { foto ->
                Image(
                    bitmap = foto,
                    contentDescription = stringResource(R.string.cd_foto_anclaje),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 240.dp)
                        .clip(MaterialTheme.shapes.medium)
                )
            }

            ResultadoReconocimiento(uiState = uiState, onObjetoNombrado = onObjetoNombrado, onReintentar = onReintentar)

            PasosRestantes()
        }
    }
}

@Composable
private fun PasoUnoConCamara(onTomarFoto: () -> Unit, onElegirFoto: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(
                text = stringResource(R.string.anclaje_paso1_titulo),
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.semantics { heading() }
            )
            Text(stringResource(R.string.anclaje_paso1_texto), style = MaterialTheme.typography.bodyMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                FilledTonalButton(
                    onClick = onTomarFoto,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(painterResource(R.drawable.ic_camara), contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(8.dp))
                    Text(stringResource(R.string.anclaje_tomar_foto))
                }
                OutlinedButton(
                    onClick = onElegirFoto,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Text(stringResource(R.string.anclaje_elegir_foto))
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = stringResource(R.string.anclaje_privacidad),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResultadoReconocimiento(
    uiState: AnclajeUiState,
    onObjetoNombrado: (String) -> Unit,
    onReintentar: () -> Unit
) {
    AnimatedContent(
        targetState = uiState.reconocimiento,
        contentKey = { it::class },
        transitionSpec = {
            fadeIn(tween(220, easing = EaseOut)) togetherWith fadeOut(tween(150, easing = EaseOut))
        },
        label = "reconocimiento",
        modifier = Modifier
            .fillMaxWidth()
            .semantics { liveRegion = LiveRegionMode.Polite }
    ) { estado ->
        when (estado) {
            EstadoReconocimiento.SinImagen -> Spacer(Modifier)

            EstadoReconocimiento.Analizando -> Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp), strokeWidth = 3.dp)
                Text(stringResource(R.string.anclaje_analizando), style = MaterialTheme.typography.bodyLarge)
            }

            is EstadoReconocimiento.Error -> Column {
                Text(
                    text = stringResource(estado.mensaje),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )
                TextButton(onClick = onReintentar, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.accion_reintentar))
                }
            }

            is EstadoReconocimiento.Listo -> if (estado.objetos.isEmpty()) {
                Text(stringResource(R.string.anclaje_sin_objetos), style = MaterialTheme.typography.bodyLarge)
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(stringResource(R.string.anclaje_instruccion_chips), style = MaterialTheme.typography.bodyLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        estado.objetos.forEach { nombre ->
                            val seleccionado = nombre in uiState.nombrados
                            FilterChip(
                                selected = seleccionado,
                                onClick = { onObjetoNombrado(nombre) },
                                label = { Text(nombre) },
                                leadingIcon = if (seleccionado) {
                                    { Icon(Icons.Filled.Check, null, Modifier.size(FilterChipDefaults.IconSize)) }
                                } else {
                                    null
                                },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.anclaje_progreso, uiState.nombrados.size.coerceAtMost(uiState.meta), uiState.meta),
                        style = MaterialTheme.typography.labelLarge
                    )
                    LinearProgressIndicator(
                        progress = { uiState.nombrados.size.coerceAtMost(uiState.meta) / uiState.meta.toFloat() },
                        drawStopIndicator = {},
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (uiState.pasoCompletado) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.primaryContainer,
                                contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = stringResource(R.string.anclaje_paso_completado),
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PasosRestantes() {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.anclaje_siguientes),
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.semantics { heading() }
        )
        listOf(R.string.anclaje_paso2, R.string.anclaje_paso3, R.string.anclaje_paso4).forEach { paso ->
            Text(stringResource(paso), style = MaterialTheme.typography.bodyLarge)
        }
    }
}

@Preview(name = "Anclaje · claro", showBackground = true)
@Preview(name = "Anclaje · oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun AnclajeScreenPreview() {
    CalmaJovenTheme {
        AnclajeScreen(
            uiState = AnclajeUiState(
                imagenUri = null,
                reconocimiento = EstadoReconocimiento.Listo(listOf("Mesa", "Planta", "Ventana", "Taza", "Libro", "Lámpara")),
                nombrados = setOf("Mesa", "Planta")
            ),
            snackbarHostState = remember { SnackbarHostState() },
            onVolver = {},
            onTomarFoto = {},
            onElegirFoto = {},
            onObjetoNombrado = {},
            onReintentar = {}
        )
    }
}

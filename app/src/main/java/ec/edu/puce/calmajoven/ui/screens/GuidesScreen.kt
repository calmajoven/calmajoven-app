package ec.edu.puce.calmajoven.ui.screens

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilterChip
import ec.edu.puce.calmajoven.ui.state.ConsejoUi
import androidx.compose.foundation.layout.size
import androidx.compose.ui.text.intl.LocaleList
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.foundation.layout.Spacer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EjerciciosParaTi
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.ui.components.diagnosticoRes
import ec.edu.puce.calmajoven.ui.components.textoFecha
import ec.edu.puce.calmajoven.ui.components.textoHoras
import ec.edu.puce.calmajoven.ui.state.GuiasUiState
import ec.edu.puce.calmajoven.ui.theme.CalmaJovenTheme
import ec.edu.puce.calmajoven.ui.viewmodel.GuiasViewModel

private val EaseOut = CubicBezierEasing(0.23f, 1f, 0.32f, 1f)

@Composable
fun GuiasRoute(
    onAbrirAnclaje: () -> Unit,
    bottomBar: @Composable () -> Unit,
    viewModel: GuiasViewModel = viewModel(factory = GuiasViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    GuidesScreen(
        uiState = uiState,
        onEliminar = viewModel::eliminar,
        onDeshacerEliminacion = viewModel::deshacerEliminacion,
        onAvisoMostrado = viewModel::avisoEliminacionMostrado,
        onAbrirAnclaje = onAbrirAnclaje,
        onFiltroNivelChange = viewModel::onFiltroNivelChange,
        bottomBar = bottomBar
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GuidesScreen(
    uiState: GuiasUiState,
    onEliminar: (EvaluacionEmocional) -> Unit,
    onDeshacerEliminacion: () -> Unit,
    onAvisoMostrado: () -> Unit,
    onAbrirAnclaje: () -> Unit,
    onFiltroNivelChange: (NivelEstres?) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val textoEliminado = stringResource(R.string.historial_eliminado)
    val textoDeshacer = stringResource(R.string.accion_deshacer)

    LaunchedEffect(uiState.ultimaEliminada) {
        if (uiState.ultimaEliminada == null) return@LaunchedEffect
        val resultado = snackbarHostState.showSnackbar(
            message = textoEliminado,
            actionLabel = textoDeshacer,
            duration = SnackbarDuration.Short
        )
        if (resultado == SnackbarResult.ActionPerformed) onDeshacerEliminacion() else onAvisoMostrado()
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text(stringResource(R.string.titulo_guias)) }) },
        bottomBar = bottomBar,
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { innerPadding ->
        if (uiState.cargando) {
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        // Una sola lista perezosa para toda la pantalla: con el consejo, los ejercicios y los
        // filtros, el historial ya no queda apretado en el espacio que sobra.
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            uiState.consejo?.let { consejo -> item(key = "consejo") { TarjetaConsejo(consejo) } }

            item(key = "titulo_ejercicios") { TituloSeccion(stringResource(R.string.titulo_ejercicios)) }
            item(key = "ejercicios") {
                if (uiState.ejercicios.ejercicios.isEmpty()) {
                    TextoVacio(stringResource(R.string.ejercicios_vacio))
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = uiState.ejercicios.ejercicios, key = { it.id }) { ejercicio ->
                            // La vista solo consulta el resultado que preparó el ViewModel.
                            TarjetaEjercicio(ejercicio = ejercicio, recomendado = ejercicio.id in uiState.idsRecomendados)
                        }
                    }
                }
            }

            item(key = "anclaje") { EntradaAnclajeGuiado(onClick = onAbrirAnclaje) }

            item(key = "titulo_historial") { TituloSeccion(stringResource(R.string.titulo_historial)) }
            if (uiState.totalHistorial > 0) {
                item(key = "filtros") {
                    FiltrosHistorial(
                        seleccionado = uiState.filtroNivel,
                        total = uiState.totalHistorial,
                        conteoPorNivel = uiState.conteoPorNivel,
                        onSeleccion = onFiltroNivelChange
                    )
                }
            }
            if (uiState.historial.isEmpty()) {
                item(key = "historial_vacio") {
                    TextoVacio(
                        stringResource(if (uiState.totalHistorial > 0) R.string.historial_filtro_vacio else R.string.historial_vacio)
                    )
                }
            } else {
                items(items = uiState.historial, key = { it.id }) { evaluacion ->
                    Box(Modifier.padding(horizontal = 16.dp)) {
                        ItemHistorial(evaluacion = evaluacion, onEliminar = { onEliminar(evaluacion) })
                    }
                }
            }
        }
    }
}

/** Consejo del día: llega en inglés del servidor de contenido y ML Kit lo traduce en el teléfono. */
@Composable
private fun TarjetaConsejo(consejo: ConsejoUi) {
    var verOriginal by rememberSaveable(consejo.original) { mutableStateOf(false) }
    val mostrarTraduccion = consejo.traducido != null && !verOriginal
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.onTertiaryContainer
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Column(
            modifier = Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(stringResource(R.string.consejo_titulo), style = MaterialTheme.typography.labelLarge)
            if (mostrarTraduccion) {
                Text(consejo.traducido.orEmpty(), style = MaterialTheme.typography.bodyLarge)
            } else {
                // Se marca el idioma para que TalkBack lea el original con pronunciación inglesa.
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(localeList = LocaleList("en"))) { append(consejo.original) }
                    },
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.heightIn(min = 48.dp)) {
                when {
                    consejo.traducido != null -> {
                        Text(
                            text = stringResource(R.string.consejo_traducido_ml_kit),
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { verOriginal = !verOriginal }, modifier = Modifier.heightIn(min = 48.dp)) {
                            Text(stringResource(if (verOriginal) R.string.consejo_ver_traduccion else R.string.consejo_ver_original))
                        }
                    }
                    consejo.traduciendo -> {
                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text(stringResource(R.string.consejo_traduciendo), style = MaterialTheme.typography.labelMedium)
                    }
                    else -> Text(
                        text = stringResource(R.string.consejo_sin_traduccion),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(end = 8.dp)
                    )
                }
            }
        }
    }
}

/** Acceso al anclaje guiado con la cámara (ML Kit en el dispositivo). */
@Composable
private fun EntradaAnclajeGuiado(onClick: () -> Unit) {
    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
        ),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .heightIn(min = 56.dp)
                .padding(16.dp)
        ) {
            Icon(painterResource(R.drawable.ic_camara), contentDescription = null)
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(stringResource(R.string.guias_anclaje_titulo), style = MaterialTheme.typography.titleSmall)
                Text(stringResource(R.string.guias_anclaje_texto), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

/** Filtros del historial: solo muestran los conteos ya calculados y emiten la selección. */
@Composable
private fun FiltrosHistorial(
    seleccionado: NivelEstres?,
    total: Int,
    conteoPorNivel: Map<NivelEstres, Int>,
    onSeleccion: (NivelEstres?) -> Unit
) {
    val opciones = listOf<Pair<NivelEstres?, String>>(null to stringResource(R.string.filtro_todos, total)) +
        NivelEstres.entries.map { nivel ->
            nivel to stringResource(nivel.etiquetaFiltroRes(), conteoPorNivel[nivel] ?: 0)
        }
    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items = opciones, key = { it.first?.codigo ?: "todos" }) { (nivel, etiqueta) ->
            val activo = nivel == seleccionado
            FilterChip(
                selected = activo,
                onClick = { onSeleccion(nivel) },
                label = { Text(etiqueta) },
                leadingIcon = if (activo) {
                    { Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                } else {
                    null
                },
                modifier = Modifier.heightIn(min = 48.dp)
            )
        }
    }
}

private fun NivelEstres.etiquetaFiltroRes(): Int = when (this) {
    NivelEstres.CALMA -> R.string.filtro_calma
    NivelEstres.MODERADO -> R.string.filtro_moderado
    NivelEstres.ALTO -> R.string.filtro_alto
}

@Composable
private fun TituloSeccion(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier
            .padding(horizontal = 16.dp)
            .semantics { heading() }
    )
}

@Composable
private fun TextoVacio(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(horizontal = 16.dp)
    )
}

@Composable
private fun TarjetaEjercicio(ejercicio: EjercicioRespiracion, recomendado: Boolean) {
    // Divulgación progresiva: los pasos se muestran solo si el usuario los pide.
    var expandida by rememberSaveable(ejercicio.id) { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier.width(260.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            if (recomendado) {
                Surface(
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text = stringResource(R.string.ejercicio_para_ti),
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
            Text(ejercicio.titulo, style = MaterialTheme.typography.titleMedium)
            Text(
                text = stringResource(R.string.ejercicio_duracion, ejercicio.duracionMinutos),
                style = MaterialTheme.typography.labelLarge
            )
            Text(ejercicio.descripcion, style = MaterialTheme.typography.bodyMedium)
            AnimatedVisibility(
                visible = expandida,
                enter = expandVertically(tween(220, easing = EaseOut)) + fadeIn(tween(220, easing = EaseOut)),
                exit = shrinkVertically(tween(180, easing = EaseOut)) + fadeOut(tween(150, easing = EaseOut))
            ) {
                Text(
                    text = ejercicio.pasos,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
            TextButton(
                onClick = { expandida = !expandida },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(
                    stringResource(
                        if (expandida) R.string.ejercicio_ocultar_pasos else R.string.ejercicio_ver_pasos
                    )
                )
                Icon(
                    imageVector = if (expandida) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                    contentDescription = null
                )
            }
        }
    }
}

@Composable
private fun ItemHistorial(evaluacion: EvaluacionEmocional, onEliminar: () -> Unit) {
    val diagnostico = stringResource(evaluacion.diagnostico.diagnosticoRes())
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 56.dp)
                .padding(start = 16.dp, top = 4.dp, bottom = 4.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.historial_item, textoFecha(evaluacion.fechaRegistro), diagnostico),
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text = evaluacion.horasSueno?.let { horas ->
                        stringResource(R.string.historial_puntaje_sueno, evaluacion.puntaje, textoHoras(horas))
                    } ?: stringResource(R.string.historial_puntaje, evaluacion.puntaje),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onEliminar) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = stringResource(R.string.cd_eliminar_diagnostico, diagnostico),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Guías · claro", showBackground = true)
@Preview(name = "Guías · oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun GuidesScreenPreview() {
    val ahora = System.currentTimeMillis()
    CalmaJovenTheme {
        GuidesScreen(
            uiState = GuiasUiState(
                cargando = false,
                ejercicios = EjerciciosParaTi(
                    ultimoNivel = NivelEstres.MODERADO,
                    ejercicios = listOf(
                        EjercicioRespiracion(1, "Respirar 4 Tiempos", "Baja el ritmo del cuerpo.", "1. Inhala 4.", 2, NivelEstres.MODERADO),
                        EjercicioRespiracion(2, "Técnica de Relajación", "Suelta la tensión.", "1. Aprieta.", 5, NivelEstres.ALTO)
                    )
                ),
                historial = listOf(
                    EvaluacionEmocional(1, "", null, 5, NivelEstres.MODERADO, ahora),
                    EvaluacionEmocional(2, "", null, 2, NivelEstres.CALMA, ahora - 86_400_000)
                )
            ),
            onEliminar = {},
            onDeshacerEliminacion = {},
            onAvisoMostrado = {},
            onAbrirAnclaje = {},
            onFiltroNivelChange = {},
            bottomBar = {}
        )
    }
}

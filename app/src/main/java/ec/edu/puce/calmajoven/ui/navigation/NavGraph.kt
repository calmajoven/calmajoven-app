package ec.edu.puce.calmajoven.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import ec.edu.puce.calmajoven.ui.screens.AnclajeRoute
import ec.edu.puce.calmajoven.ui.screens.ApoyoRoute
import ec.edu.puce.calmajoven.ui.screens.DetallePsicologoRoute
import ec.edu.puce.calmajoven.ui.screens.GuiasRoute
import ec.edu.puce.calmajoven.ui.screens.TestRoute

/**
 * Único NavHost de la app. Cada destino crea su propio ViewModel, ligado a su entrada en la pila.
 * En ventanas compactas (teléfono vertical) la navegación va abajo; en ventanas medianas o
 * expandidas (horizontal, tablet, plegable abierto) pasa a un riel lateral y el contenido
 * se limita a un ancho legible.
 */
@Composable
fun CalmaJovenNavGraph(
    anchoVentana: WindowWidthSizeClass = WindowWidthSizeClass.Compact,
    navController: NavHostController = rememberNavController()
) {
    val backStackEntry by navController.currentBackStackEntryAsState()
    val destinoActual = backStackEntry?.destination
    val irAPestana: (PestanaPrincipal) -> Unit = { navController.navegarAPestana(it) }
    val usarRiel = anchoVentana != WindowWidthSizeClass.Compact
    val enPestana = PestanaPrincipal.entries.any { pestana ->
        destinoActual?.hierarchy?.any { it.hasRoute(pestana.ruta::class) } == true
    }
    val bottomBar: @Composable () -> Unit = if (usarRiel) {
        {}
    } else {
        { CalmaJovenBottomBar(destinoActual = destinoActual, onPestanaClick = irAPestana) }
    }

    // Misma estructura en ambos modos: el NavHost no cambia de lugar en el árbol al rotar,
    // así rememberSaveable (scroll, tarjetas abiertas) se restaura sin perder nada.
    Surface(color = MaterialTheme.colorScheme.background) {
        Row(modifier = Modifier.fillMaxSize()) {
            RielLateral(
                visible = usarRiel && enPestana,
                destinoActual = destinoActual,
                onPestanaClick = irAPestana
            )
            Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    // El riel ya cubre el inset lateral; evita que el contenido lo sume otra vez.
                    .then(
                        if (usarRiel && enPestana) {
                            Modifier.consumeWindowInsets(WindowInsets.safeDrawing.only(WindowInsetsSides.Start))
                        } else {
                            Modifier
                        }
                    )
            ) {
                Box(modifier = Modifier.widthIn(max = if (usarRiel) ANCHO_MAXIMO_CONTENIDO else Dp.Infinity)) {
                    GrafoNavegacion(navController, irAPestana, bottomBar)
                }
            }
        }
    }
}

@Composable
private fun GrafoNavegacion(
    navController: NavHostController,
    irAPestana: (PestanaPrincipal) -> Unit,
    bottomBar: @Composable () -> Unit
) {
    NavHost(navController = navController, startDestination = TestRuta) {
        composable<TestRuta> {
            TestRoute(onIrAAyuda = { irAPestana(PestanaPrincipal.AYUDA) }, bottomBar = bottomBar)
        }
        composable<GuiasRuta> {
            GuiasRoute(
                onAbrirAnclaje = { navController.navigate(AnclajeRuta) { launchSingleTop = true } },
                bottomBar = bottomBar
            )
        }
        composable<AyudaRuta> {
            ApoyoRoute(
                onAbrirPsicologo = { id ->
                    navController.navigate(DetallePsicologoRuta(psicologoId = id)) { launchSingleTop = true }
                },
                bottomBar = bottomBar
            )
        }
        composable<AnclajeRuta> {
            AnclajeRoute(onVolver = { navController.popBackStack() })
        }
        composable<DetallePsicologoRuta> {
            DetallePsicologoRoute(onVolver = { navController.popBackStack() })
        }
    }
}

@Composable
private fun RielLateral(
    visible: Boolean,
    destinoActual: NavDestination?,
    onPestanaClick: (PestanaPrincipal) -> Unit
) {
    if (!visible) return
    NavigationRail {
        PestanaPrincipal.entries.forEach { pestana ->
            val seleccionada = destinoActual?.hierarchy?.any { it.hasRoute(pestana.ruta::class) } == true
            NavigationRailItem(
                selected = seleccionada,
                onClick = { if (!seleccionada) onPestanaClick(pestana) },
                icon = { Icon(pestana.icono, contentDescription = null) },
                label = { Text(stringResource(pestana.etiqueta)) }
            )
        }
    }
}

/** Ancho cómodo de lectura en tablets: las líneas no se estiran de borde a borde. */
private val ANCHO_MAXIMO_CONTENIDO = 840.dp

@Composable
fun CalmaJovenBottomBar(
    destinoActual: NavDestination?,
    onPestanaClick: (PestanaPrincipal) -> Unit
) {
    NavigationBar {
        PestanaPrincipal.entries.forEach { pestana ->
            val seleccionada = destinoActual?.hierarchy?.any { it.hasRoute(pestana.ruta::class) } == true
            NavigationBarItem(
                selected = seleccionada,
                onClick = { if (!seleccionada) onPestanaClick(pestana) },
                icon = { Icon(pestana.icono, contentDescription = null) },
                label = { Text(stringResource(pestana.etiqueta)) }
            )
        }
    }
}

/**
 * Las pestañas comparten la raíz: se vuelve al inicio del grafo guardando el estado de cada una,
 * así "Atrás" desde cualquier pestaña regresa al Test y luego sale de la app, sin pilas duplicadas.
 */
private fun NavHostController.navegarAPestana(pestana: PestanaPrincipal) {
    navigate(pestana.ruta) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

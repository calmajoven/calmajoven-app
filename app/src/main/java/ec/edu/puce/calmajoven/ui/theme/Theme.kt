package ec.edu.puce.calmajoven.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val EsquemaClaro = lightColorScheme(
    primary = MentaPrimario,
    onPrimary = Color.White,
    primaryContainer = MentaContenedor,
    onPrimaryContainer = MentaSobreContenedor,
    secondary = AzulSereno,
    onSecondary = Color.White,
    secondaryContainer = AzulContenedor,
    onSecondaryContainer = AzulSobreContenedor,
    tertiary = Arena,
    onTertiary = Color.White,
    tertiaryContainer = ArenaContenedor,
    onTertiaryContainer = ArenaSobreContenedor,
    error = ErrorClaro,
    onError = Color.White,
    errorContainer = ErrorContenedorClaro,
    onErrorContainer = SobreErrorContenedorClaro,
    background = FondoClaro,
    onBackground = TextoClaro,
    surface = FondoClaro,
    onSurface = TextoClaro,
    surfaceVariant = VarianteClaro,
    onSurfaceVariant = SobreVarianteClaro,
    surfaceTint = MentaPrimario,
    outline = ContornoClaro,
    outlineVariant = ContornoSuaveClaro,
    surfaceContainerLowest = ContenedorMasBajoClaro,
    surfaceContainerLow = ContenedorBajoClaro,
    surfaceContainer = ContenedorClaro,
    surfaceContainerHigh = ContenedorAltoClaro,
    surfaceContainerHighest = ContenedorMasAltoClaro
)

private val EsquemaOscuro = darkColorScheme(
    primary = MentaPrimarioOscuro,
    onPrimary = SobreMentaOscuro,
    primaryContainer = MentaContenedorOscuro,
    onPrimaryContainer = MentaContenedor,
    secondary = AzulSerenoOscuro,
    onSecondary = SobreAzulOscuro,
    secondaryContainer = AzulContenedorOscuro,
    onSecondaryContainer = AzulContenedor,
    tertiary = ArenaOscuro,
    onTertiary = SobreArenaOscuro,
    tertiaryContainer = ArenaContenedorOscuro,
    onTertiaryContainer = ArenaContenedor,
    error = ErrorOscuro,
    onError = SobreErrorOscuro,
    errorContainer = ErrorContenedorOscuro,
    onErrorContainer = ErrorContenedorClaro,
    background = FondoOscuro,
    onBackground = TextoOscuro,
    surface = FondoOscuro,
    onSurface = TextoOscuro,
    surfaceVariant = VarianteOscuro,
    onSurfaceVariant = SobreVarianteOscuro,
    surfaceTint = MentaPrimarioOscuro,
    outline = ContornoOscuro,
    outlineVariant = ContornoSuaveOscuro,
    surfaceContainerLowest = ContenedorMasBajoOscuro,
    surfaceContainerLow = ContenedorBajoOscuro,
    surfaceContainer = ContenedorOscuro,
    surfaceContainerHigh = ContenedorAltoOscuro,
    surfaceContainerHighest = ContenedorMasAltoOscuro
)

/**
 * Material You: en Android 12+ la paleta se toma del fondo de pantalla del usuario
 * (dynamicLight/DarkColorScheme); en versiones anteriores se usa la paleta de calma de la marca.
 * El modo oscuro sigue al sistema. Los componentes solo leen roles de MaterialTheme.colorScheme.
 */
@Composable
fun CalmaJovenTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> EsquemaOscuro
        else -> EsquemaClaro
    }
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

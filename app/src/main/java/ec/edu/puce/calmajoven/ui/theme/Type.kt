package ec.edu.puce.calmajoven.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import ec.edu.puce.calmajoven.R

/*
 * Fuentes descargables de Google Fonts: Google Play Services las baja bajo demanda y las
 * comparte entre apps, así el APK no crece. Los certificados (font_certs.xml) verifican que el
 * proveedor sea el oficial. Sin conexión se usa la fuente del sistema hasta que haya red.
 */
private val proveedorFuentes = GoogleFont.Provider(
    providerAuthority = "com.google.android.gms.fonts",
    providerPackage = "com.google.android.gms",
    certificates = R.array.com_google_android_gms_fonts_certs
)

// Nunito: formas redondeadas y abiertas, cercanas para un público joven y fáciles de leer.
private val nunito = GoogleFont("Nunito")

val FuenteCalma = FontFamily(
    Font(googleFont = nunito, fontProvider = proveedorFuentes, weight = FontWeight.Normal),
    Font(googleFont = nunito, fontProvider = proveedorFuentes, weight = FontWeight.Medium),
    Font(googleFont = nunito, fontProvider = proveedorFuentes, weight = FontWeight.SemiBold),
    Font(googleFont = nunito, fontProvider = proveedorFuentes, weight = FontWeight.Bold)
)

private val Base = Typography()

private fun TextStyle.calma(peso: FontWeight? = fontWeight) = copy(fontFamily = FuenteCalma, fontWeight = peso)

// Interlineado amplio para una lectura tranquila en pantallas pequeñas.
val Typography = Typography(
    displayLarge = Base.displayLarge.calma(),
    displayMedium = Base.displayMedium.calma(),
    displaySmall = Base.displaySmall.calma(),
    headlineLarge = Base.headlineLarge.calma(FontWeight.Bold),
    headlineMedium = Base.headlineMedium.calma(FontWeight.Bold),
    headlineSmall = Base.headlineSmall.calma(FontWeight.Bold),
    titleLarge = Base.titleLarge.calma(FontWeight.Bold),
    titleMedium = Base.titleMedium.calma(FontWeight.SemiBold),
    titleSmall = Base.titleSmall.calma(FontWeight.SemiBold),
    bodyLarge = Base.bodyLarge.copy(fontFamily = FuenteCalma, lineHeight = 24.sp, letterSpacing = 0.3.sp),
    bodyMedium = Base.bodyMedium.copy(fontFamily = FuenteCalma, lineHeight = 21.sp, letterSpacing = 0.2.sp),
    bodySmall = Base.bodySmall.calma(),
    labelLarge = Base.labelLarge.calma(FontWeight.SemiBold),
    labelMedium = Base.labelMedium.calma(FontWeight.SemiBold),
    labelSmall = Base.labelSmall.calma()
)

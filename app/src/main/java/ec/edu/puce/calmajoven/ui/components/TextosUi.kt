package ec.edu.puce.calmajoven.ui.components

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.ui.state.OpcionRapida
import java.text.DateFormat
import java.text.NumberFormat
import java.util.Calendar
import java.util.Date

@StringRes
fun NivelEstres.diagnosticoRes(): Int = when (this) {
    NivelEstres.CALMA -> R.string.diagnostico_calma
    NivelEstres.MODERADO -> R.string.diagnostico_moderado
    NivelEstres.ALTO -> R.string.diagnostico_alto
}

@StringRes
fun NivelEstres.recomendacionRes(): Int = when (this) {
    NivelEstres.CALMA -> R.string.recomendacion_calma
    NivelEstres.MODERADO -> R.string.recomendacion_moderado
    NivelEstres.ALTO -> R.string.recomendacion_alto
}

@StringRes
fun OpcionRapida.etiquetaRes(): Int = when (this) {
    OpcionRapida.BAJO -> R.string.opcion_bajo
    OpcionRapida.MEDIO -> R.string.opcion_medio
    OpcionRapida.ALTO -> R.string.opcion_alto
}

sealed interface FechaRelativa {
    data object Hoy : FechaRelativa
    data object Ayer : FechaRelativa
    data class Otra(val fecha: Date) : FechaRelativa
}

/** Clasifica una marca de tiempo en Hoy / Ayer / otra fecha. Función pura para poder probarla. */
fun fechaRelativa(epochMillis: Long, hoy: Calendar = Calendar.getInstance()): FechaRelativa {
    val dia = Calendar.getInstance().apply { timeInMillis = epochMillis }
    val ayer = (hoy.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -1) }
    return when {
        mismoDia(dia, hoy) -> FechaRelativa.Hoy
        mismoDia(dia, ayer) -> FechaRelativa.Ayer
        else -> FechaRelativa.Otra(dia.time)
    }
}

/** "7,5" o "7.5" según la configuración regional; sin decimales cuando la cifra es entera. */
fun textoHoras(horas: Double): String =
    NumberFormat.getNumberInstance().apply { maximumFractionDigits = 1 }.format(horas)

/** Respeta la configuración regional del dispositivo para el formato de la fecha. */
@Composable
fun textoFecha(epochMillis: Long): String = when (val relativa = fechaRelativa(epochMillis)) {
    FechaRelativa.Hoy -> stringResource(R.string.fecha_hoy)
    FechaRelativa.Ayer -> stringResource(R.string.fecha_ayer)
    is FechaRelativa.Otra -> DateFormat.getDateInstance(DateFormat.MEDIUM).format(relativa.fecha)
}

private fun mismoDia(a: Calendar, b: Calendar) =
    a.get(Calendar.YEAR) == b.get(Calendar.YEAR) &&
        a.get(Calendar.DAY_OF_YEAR) == b.get(Calendar.DAY_OF_YEAR)

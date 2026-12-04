package ec.edu.puce.calmajoven.ui.state

import androidx.annotation.StringRes
import ec.edu.puce.calmajoven.R
import ec.edu.puce.calmajoven.domain.model.ErrorRed
import ec.edu.puce.calmajoven.domain.model.ErrorValidacion

@StringRes
fun ErrorValidacion.mensajeRes(): Int = when (this) {
    ErrorValidacion.NIVEL_REQUERIDO -> R.string.error_nivel_requerido
    ErrorValidacion.NIVEL_FUERA_DE_RANGO -> R.string.error_nivel_rango
    ErrorValidacion.EDAD_INVALIDA -> R.string.error_edad_invalida
    ErrorValidacion.HORAS_SUENO_INVALIDAS -> R.string.error_horas_sueno
    ErrorValidacion.MENSAJE_REQUERIDO -> R.string.error_mensaje_requerido
}

@StringRes
fun ErrorRed.mensajeRes(): Int = when (this) {
    ErrorRed.SinConexion -> R.string.error_red_sin_conexion
    ErrorRed.NoEncontrado -> R.string.error_red_no_encontrado
    is ErrorRed.Servidor -> R.string.error_red_servidor
    ErrorRed.Desconocido -> R.string.error_desconocido
}

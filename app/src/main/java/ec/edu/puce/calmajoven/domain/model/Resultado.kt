package ec.edu.puce.calmajoven.domain.model

/** Resultado de una operación remota, sin exponer excepciones de Retrofit u OkHttp al dominio. */
sealed interface Resultado<out T> {
    data class Exito<T>(val datos: T) : Resultado<T>
    data class Fallo(val error: ErrorRed) : Resultado<Nothing>
}

sealed interface ErrorRed {
    data object SinConexion : ErrorRed
    data object NoEncontrado : ErrorRed
    data class Servidor(val codigoHttp: Int) : ErrorRed
    data object Desconocido : ErrorRed
}

/** Errores de validación del formulario del test. */
enum class ErrorValidacion {
    NIVEL_REQUERIDO,
    NIVEL_FUERA_DE_RANGO,
    EDAD_INVALIDA,
    HORAS_SUENO_INVALIDAS,
    MENSAJE_REQUERIDO
}

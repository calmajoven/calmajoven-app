package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.ErrorValidacion
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.NivelEstres
import ec.edu.puce.calmajoven.domain.repository.EvaluacionRepository
import kotlinx.coroutines.flow.Flow

sealed interface ResultadoEvaluacion {
    data class Valida(val evaluacion: EvaluacionEmocional) : ResultadoEvaluacion
    data class Invalida(val error: ErrorValidacion) : ResultadoEvaluacion
}

/**
 * Regla de negocio del test: valida las entradas (texto tal como lo escribió el usuario)
 * y clasifica el puntaje. Es una función pura: no guarda nada ni toca hilos.
 */
class EvaluarEstresUseCase(private val reloj: () -> Long = System::currentTimeMillis) {

    operator fun invoke(
        apodo: String,
        edadTexto: String,
        respuestaTexto: String,
        horasSuenoTexto: String = "",
        puntosDia: Int = 0
    ): ResultadoEvaluacion {
        val puntaje = respuestaTexto.trim().toIntOrNull()
            ?: return ResultadoEvaluacion.Invalida(ErrorValidacion.NIVEL_REQUERIDO)
        validarRespuesta(respuestaTexto)?.let { return ResultadoEvaluacion.Invalida(it) }

        val edadLimpia = edadTexto.trim()
        val edad: Int? = if (edadLimpia.isEmpty()) {
            null
        } else {
            edadLimpia.toIntOrNull()?.takeIf { it in RANGO_EDAD }
                ?: return ResultadoEvaluacion.Invalida(ErrorValidacion.EDAD_INVALIDA)
        }

        val horasSueno: Double? = if (horasSuenoTexto.isBlank()) {
            null
        } else {
            leerHoras(horasSuenoTexto) ?: return ResultadoEvaluacion.Invalida(ErrorValidacion.HORAS_SUENO_INVALIDAS)
        }

        // Las preguntas del día suman puntos a la respuesta principal, sin pasar del máximo (10).
        val extra = puntosDia.coerceAtLeast(0)
        val total = (puntaje + extra).coerceAtMost(NivelEstres.PUNTAJE_VALIDO.last)

        return ResultadoEvaluacion.Valida(
            EvaluacionEmocional(
                apodo = apodo.trim().take(MAX_APODO),
                edad = edad,
                puntaje = total,
                diagnostico = NivelEstres.desdePuntaje(total),
                fechaRegistro = reloj(),
                horasSueno = horasSueno,
                puntosDia = total - puntaje
            )
        )
    }

    /** Validación en tiempo real del campo obligatorio: null si el texto es válido o está vacío. */
    fun validarRespuesta(respuestaTexto: String): ErrorValidacion? {
        val texto = respuestaTexto.trim()
        if (texto.isEmpty()) return null
        val valor = texto.toIntOrNull() ?: return ErrorValidacion.NIVEL_FUERA_DE_RANGO
        return if (valor in NivelEstres.PUNTAJE_VALIDO) null else ErrorValidacion.NIVEL_FUERA_DE_RANGO
    }

    /** La edad se valida en vivo solo cuando ya tiene dos dígitos, para no marcar error mientras se escribe. */
    fun validarEdadEnVivo(edadTexto: String): ErrorValidacion? {
        val texto = edadTexto.trim()
        if (texto.length < 2) return null
        return if (texto.toIntOrNull()?.let { it in RANGO_EDAD } == true) null else ErrorValidacion.EDAD_INVALIDA
    }

    /** Campo opcional: vacío es válido; cualquier otro texto debe ser un número entre 0 y 24. */
    fun validarHorasSueno(horasSuenoTexto: String): ErrorValidacion? =
        if (horasSuenoTexto.isBlank() || leerHoras(horasSuenoTexto) != null) null
        else ErrorValidacion.HORAS_SUENO_INVALIDAS

    // Acepta coma o punto decimal: el teclado en español suele ofrecer la coma.
    private fun leerHoras(texto: String): Double? =
        texto.trim().replace(',', '.').toDoubleOrNull()?.takeIf { it in EvaluacionEmocional.RANGO_SUENO }

    companion object {
        val RANGO_EDAD = 10..99
        const val MAX_APODO = 24
    }
}

class GuardarEvaluacionUseCase(private val repositorio: EvaluacionRepository) {
    suspend operator fun invoke(evaluacion: EvaluacionEmocional): Long = repositorio.guardar(evaluacion)
}

class ObtenerEvaluacionUseCase(private val repositorio: EvaluacionRepository) {
    suspend operator fun invoke(id: Long): EvaluacionEmocional? = repositorio.obtenerPorId(id)
}

class ObtenerHistorialUseCase(private val repositorio: EvaluacionRepository) {
    operator fun invoke(): Flow<List<EvaluacionEmocional>> = repositorio.observarHistorial()
}

class EliminarEvaluacionUseCase(private val repositorio: EvaluacionRepository) {
    suspend operator fun invoke(id: Long) = repositorio.eliminar(id)
}

package ec.edu.puce.calmajoven.domain.repository

import ec.edu.puce.calmajoven.domain.model.Consejo
import ec.edu.puce.calmajoven.domain.model.PreguntaDia
import ec.edu.puce.calmajoven.domain.model.Resultado
import kotlinx.coroutines.flow.Flow

/** Contenido que cambia sin reinstalar la app (preguntas del día y consejos), con copia en Room. */
interface ContenidoRepository {
    fun observarPreguntas(): Flow<List<PreguntaDia>>
    fun observarConsejos(): Flow<List<Consejo>>

    /** GET de preguntas y consejos → reemplaza la copia local. */
    suspend fun sincronizar(): Resultado<Unit>

    suspend fun guardarTraduccion(consejoId: Long, texto: String)
}

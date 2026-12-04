package ec.edu.puce.calmajoven.domain.repository

import ec.edu.puce.calmajoven.domain.model.DetallePsicologo
import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EvaluacionEmocional
import ec.edu.puce.calmajoven.domain.model.LineaAyuda
import ec.edu.puce.calmajoven.domain.model.PsicologoVoluntario
import ec.edu.puce.calmajoven.domain.model.Resultado
import ec.edu.puce.calmajoven.domain.model.SolicitudChat
import kotlinx.coroutines.flow.Flow

/*
 * Contratos del dominio (inversión de dependencias): la presentación y los casos de uso
 * dependen de estas interfaces; la capa de datos las implementa con Room y Retrofit.
 * Las lecturas son Flow porque la base local es la fuente única de verdad.
 */

interface EvaluacionRepository {
    fun observarHistorial(): Flow<List<EvaluacionEmocional>>
    fun observarUltima(): Flow<EvaluacionEmocional?>
    suspend fun obtenerPorId(id: Long): EvaluacionEmocional?
    suspend fun guardar(evaluacion: EvaluacionEmocional): Long
    suspend fun eliminar(id: Long)
}

interface EjercicioRepository {
    fun observarEjercicios(): Flow<List<EjercicioRespiracion>>
}

interface LineaAyudaRepository {
    fun observarLineas(): Flow<List<LineaAyuda>>
}

interface PsicologoRepository {
    /** Copia local del directorio; se actualiza sola cuando [sincronizar] escribe en Room. */
    fun observarPsicologos(soloDisponibles: Boolean = false): Flow<List<PsicologoVoluntario>>

    /** GET del directorio remoto → reemplaza la caché local. Devuelve cuántos voluntarios llegaron. */
    suspend fun sincronizar(): Resultado<Int>

    /** GET del detalle; si la red falla, responde con la copia local cuando existe. */
    suspend fun obtenerDetalle(id: Long): Resultado<DetallePsicologo>

    /** POST: crea una solicitud de chat con el voluntario. */
    suspend fun solicitarChat(solicitud: SolicitudChat): Resultado<SolicitudChat>

    /** DELETE: retira una solicitud enviada. */
    suspend fun cancelarSolicitud(id: String): Resultado<Unit>
}

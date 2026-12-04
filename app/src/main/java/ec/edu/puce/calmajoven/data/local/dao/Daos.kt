package ec.edu.puce.calmajoven.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import ec.edu.puce.calmajoven.data.local.entity.ConsejoEntity
import ec.edu.puce.calmajoven.data.local.entity.EjercicioEntity
import ec.edu.puce.calmajoven.data.local.entity.EvaluacionEntity
import ec.edu.puce.calmajoven.data.local.entity.LineaAyudaEntity
import ec.edu.puce.calmajoven.data.local.entity.PreguntaDiaEntity
import ec.edu.puce.calmajoven.data.local.entity.PsicologoEntity
import kotlinx.coroutines.flow.Flow

// Las consultas observables devuelven Flow (sin suspend); las operaciones puntuales son suspend.

@Dao
interface EvaluacionDao {
    @Query("SELECT * FROM evaluaciones ORDER BY fecha_registro DESC")
    fun observarTodas(): Flow<List<EvaluacionEntity>>

    @Query("SELECT * FROM evaluaciones ORDER BY fecha_registro DESC LIMIT 1")
    fun observarUltima(): Flow<EvaluacionEntity?>

    @Query("SELECT * FROM evaluaciones WHERE id = :id")
    suspend fun obtenerPorId(id: Long): EvaluacionEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertar(evaluacion: EvaluacionEntity): Long

    @Query("DELETE FROM evaluaciones WHERE id = :id")
    suspend fun eliminar(id: Long)
}

@Dao
interface EjercicioDao {
    @Query("SELECT * FROM ejercicios_respiracion ORDER BY id")
    fun observarTodos(): Flow<List<EjercicioEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodos(ejercicios: List<EjercicioEntity>)
}

@Dao
interface LineaAyudaDao {
    @Query("SELECT * FROM lineas_ayuda ORDER BY orden")
    fun observarTodas(): Flow<List<LineaAyudaEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodas(lineas: List<LineaAyudaEntity>)
}

@Dao
abstract class PsicologoDao {
    @Query("SELECT * FROM psicologos ORDER BY disponible DESC, nombre")
    abstract fun observarTodos(): Flow<List<PsicologoEntity>>

    /** Filtro local del directorio: no consulta la red, solo la caché de Room. */
    @Query("SELECT * FROM psicologos WHERE disponible = 1 ORDER BY nombre")
    abstract fun observarDisponibles(): Flow<List<PsicologoEntity>>

    @Query("SELECT * FROM psicologos WHERE id = :id")
    abstract suspend fun obtenerPorId(id: Long): PsicologoEntity?

    @Upsert
    abstract suspend fun guardar(psicologo: PsicologoEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    protected abstract suspend fun insertarTodos(psicologos: List<PsicologoEntity>)

    @Query("DELETE FROM psicologos")
    protected abstract suspend fun borrarTodos()

    /** Reemplaza la caché en una sola transacción: la UI nunca ve la tabla vacía a medias. */
    @Transaction
    open suspend fun reemplazarTodos(psicologos: List<PsicologoEntity>) {
        borrarTodos()
        insertarTodos(psicologos)
    }
}

@Dao
abstract class ContenidoDao {
    @Query("SELECT * FROM preguntas_dia ORDER BY orden, id")
    abstract fun observarPreguntas(): Flow<List<PreguntaDiaEntity>>

    @Query("SELECT * FROM consejos ORDER BY id")
    abstract fun observarConsejos(): Flow<List<ConsejoEntity>>

    @Query("SELECT * FROM consejos")
    protected abstract suspend fun consejosActuales(): List<ConsejoEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarPreguntas(preguntas: List<PreguntaDiaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarConsejos(consejos: List<ConsejoEntity>)

    @Query("DELETE FROM preguntas_dia")
    protected abstract suspend fun borrarPreguntas()

    @Query("DELETE FROM consejos")
    protected abstract suspend fun borrarConsejos()

    @Query("UPDATE consejos SET texto_traducido = :traduccion WHERE id = :id")
    abstract suspend fun guardarTraduccion(id: Long, traduccion: String)

    /**
     * Reemplaza el contenido en una transacción. Si el texto de un consejo no cambió, se conserva
     * su traducción para no volver a traducirlo.
     */
    @Transaction
    open suspend fun reemplazar(preguntas: List<PreguntaDiaEntity>, consejos: List<ConsejoEntity>) {
        val traducciones = consejosActuales().associateBy { it.id }
        borrarPreguntas()
        insertarPreguntas(preguntas)
        borrarConsejos()
        insertarConsejos(
            consejos.map { nuevo ->
                val anterior = traducciones[nuevo.id]
                if (anterior != null && anterior.textoOriginal == nuevo.textoOriginal) {
                    nuevo.copy(textoTraducido = anterior.textoTraducido)
                } else {
                    nuevo
                }
            }
        )
    }
}

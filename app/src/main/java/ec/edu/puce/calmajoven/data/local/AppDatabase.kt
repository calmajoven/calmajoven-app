package ec.edu.puce.calmajoven.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import ec.edu.puce.calmajoven.data.local.dao.EjercicioDao
import ec.edu.puce.calmajoven.data.local.dao.EvaluacionDao
import ec.edu.puce.calmajoven.data.local.dao.LineaAyudaDao
import ec.edu.puce.calmajoven.data.local.dao.PsicologoDao
import ec.edu.puce.calmajoven.data.local.entity.EjercicioEntity
import ec.edu.puce.calmajoven.data.local.entity.EvaluacionEntity
import ec.edu.puce.calmajoven.data.local.entity.LineaAyudaEntity
import ec.edu.puce.calmajoven.data.local.entity.PsicologoEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Database(
    entities = [
        EvaluacionEntity::class,
        EjercicioEntity::class,
        LineaAyudaEntity::class,
        PsicologoEntity::class
    ],
    version = 2,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun evaluacionDao(): EvaluacionDao
    abstract fun ejercicioDao(): EjercicioDao
    abstract fun lineaAyudaDao(): LineaAyudaDao
    abstract fun psicologoDao(): PsicologoDao

    companion object {
        private const val NOMBRE = "calmajoven.db"

        @Volatile
        private var INSTANCE: AppDatabase? = null

        /** Singleton con doble verificación: dos hilos nunca crean dos conexiones a la base. */
        fun getInstance(context: Context, scope: CoroutineScope): AppDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(context.applicationContext, AppDatabase::class.java, NOMBRE)
                    .addMigrations(MIGRACION_1_2)
                    .addCallback(SembrarDatosCallback(context.applicationContext, scope))
                    .build()
                    .also { INSTANCE = it }
            }
    }

    /**
     * Al crear la base por primera vez se insertan los ejercicios y las líneas de crisis.
     * Se usa el DAO (consultas validadas al compilar) y no SQL escrito a mano.
     */
    private class SembrarDatosCallback(
        private val context: Context,
        private val scope: CoroutineScope
    ) : Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            scope.launch {
                val base = getInstance(context, scope)
                base.ejercicioDao().insertarTodos(SemillaDatos.ejercicios)
                base.lineaAyudaDao().insertarTodas(SemillaDatos.lineasAyuda)
            }
        }
    }
}

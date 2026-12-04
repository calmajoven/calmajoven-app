package ec.edu.puce.calmajoven.data.local

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * v1 → v2: nueva columna opcional `horas_sueno`. Las evaluaciones guardadas se conservan
 * con valor NULL en lugar de borrar la base (nada de fallbackToDestructiveMigration).
 */
val MIGRACION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE evaluaciones ADD COLUMN horas_sueno REAL")
    }
}

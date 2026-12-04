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

/**
 * v2 → v3: puntos de las preguntas del día, enlace de chat del voluntario y dos tablas nuevas
 * de contenido dinámico. Las tablas nuevas se siembran para que la app funcione sin conexión.
 */
val MIGRACION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE evaluaciones ADD COLUMN puntos_dia INTEGER NOT NULL DEFAULT 0")
        db.execSQL("ALTER TABLE psicologos ADD COLUMN enlace_chat TEXT")
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `preguntas_dia` (`id` INTEGER NOT NULL, `texto` TEXT NOT NULL, " +
                "`orden` INTEGER NOT NULL, PRIMARY KEY(`id`))"
        )
        db.execSQL(
            "CREATE TABLE IF NOT EXISTS `consejos` (`id` INTEGER NOT NULL, `texto_original` TEXT NOT NULL, " +
                "`texto_traducido` TEXT, PRIMARY KEY(`id`))"
        )
        // Consultas parametrizadas: los textos nunca se concatenan dentro del SQL.
        SemillaDatos.preguntasDia.forEach {
            db.execSQL("INSERT OR REPLACE INTO preguntas_dia (id, texto, orden) VALUES (?, ?, ?)", arrayOf<Any>(it.id, it.texto, it.orden))
        }
        SemillaDatos.consejos.forEach {
            db.execSQL("INSERT OR REPLACE INTO consejos (id, texto_original) VALUES (?, ?)", arrayOf<Any>(it.id, it.textoOriginal))
        }
    }
}

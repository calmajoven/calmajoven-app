package ec.edu.puce.calmajoven.data.local

import androidx.room.Room
import androidx.room.testing.MigrationTestHelper
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MigracionTest {

    @get:Rule
    val helper = MigrationTestHelper(
        InstrumentationRegistry.getInstrumentation(),
        AppDatabase::class.java
    )

    @Test
    fun migracion1a2ConservaElHistorial() {
        helper.createDatabase(NOMBRE, 1).use { db ->
            db.execSQL(
                "INSERT INTO evaluaciones (apodo, edad, puntaje, diagnostico, recomendacion, fecha_registro) " +
                    "VALUES ('Sol', 17, 8, 'ALTO', 'ALTO', 1000)"
            )
        }

        // Valida el esquema resultante contra schemas/2.json.
        helper.runMigrationsAndValidate(NOMBRE, 2, true, MIGRACION_1_2).use { db ->
            db.query("SELECT apodo, puntaje, horas_sueno FROM evaluaciones").use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals("Sol", cursor.getString(0))
                assertEquals(8, cursor.getInt(1))
                assertTrue(cursor.isNull(2))
            }
        }
    }

    @Test
    fun roomAbreLaBaseMigradaConLaVersionActual() {
        helper.createDatabase(NOMBRE, 1).close()
        val contexto = InstrumentationRegistry.getInstrumentation().targetContext
        Room.databaseBuilder(contexto, AppDatabase::class.java, NOMBRE)
            .addMigrations(MIGRACION_1_2)
            .build()
            .apply { openHelper.writableDatabase.close() }
            .close()
    }

    private companion object {
        const val NOMBRE = "migracion-test.db"
    }
}

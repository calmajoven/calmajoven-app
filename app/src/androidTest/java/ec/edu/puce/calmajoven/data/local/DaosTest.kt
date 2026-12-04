package ec.edu.puce.calmajoven.data.local

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import ec.edu.puce.calmajoven.data.local.entity.ConsejoEntity
import ec.edu.puce.calmajoven.data.local.entity.EvaluacionEntity
import ec.edu.puce.calmajoven.data.local.entity.PreguntaDiaEntity
import ec.edu.puce.calmajoven.data.local.entity.PsicologoEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** DAOs contra una base SQLite real en memoria (se descarta al terminar cada prueba). */
@RunWith(AndroidJUnit4::class)
class DaosTest {

    private lateinit var db: AppDatabase

    @Before
    fun crearBase() {
        db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            AppDatabase::class.java
        ).build()
    }

    @After
    fun cerrarBase() = db.close()

    @Test
    fun evaluacionGuardaHorasDeSuenoYSeEliminaPorId() = runTest {
        val dao = db.evaluacionDao()
        val id = dao.insertar(evaluacion(fecha = 1L, horas = 5.5))
        dao.insertar(evaluacion(fecha = 2L, horas = null))

        val historial = dao.observarTodas().first()
        assertEquals(listOf(2L, 1L), historial.map { it.fechaRegistro })
        assertEquals(5.5, dao.obtenerPorId(id)!!.horasSueno!!, 0.0)

        dao.eliminar(id)
        assertNull(dao.obtenerPorId(id))
    }

    @Test
    fun filtroDeDisponiblesSoloDevuelveLosActivos() = runTest {
        val dao = db.psicologoDao()
        dao.reemplazarTodos(
            listOf(psicologo(1, "Ana", true), psicologo(2, "Beto", false), psicologo(3, "Carla", true))
        )
        assertEquals(listOf("Ana", "Carla"), dao.observarDisponibles().first().map { it.nombre })
        assertEquals(3, dao.observarTodos().first().size)
    }

    @Test
    fun sincronizarContenidoConservaLaTraduccionSiElTextoNoCambio() = runTest {
        val dao = db.contenidoDao()
        dao.insertarConsejos(listOf(ConsejoEntity(1, "Drink water.", null), ConsejoEntity(2, "Walk.", null)))
        dao.guardarTraduccion(1, "Toma agua.")
        dao.guardarTraduccion(2, "Camina.")

        dao.reemplazar(
            preguntas = listOf(PreguntaDiaEntity(9, "¿Nueva?", 1)),
            consejos = listOf(ConsejoEntity(1, "Drink water.", null), ConsejoEntity(2, "Walk outside.", null))
        )

        val consejos = dao.observarConsejos().first().associateBy { it.id }
        assertEquals("Toma agua.", consejos.getValue(1).textoTraducido)
        assertNull(consejos.getValue(2).textoTraducido)
        assertEquals(listOf(9L), dao.observarPreguntas().first().map { it.id })
    }

    private fun evaluacion(fecha: Long, horas: Double?) = EvaluacionEntity(
        apodo = "Sol",
        edad = null,
        puntaje = 5,
        diagnostico = "MODERADO",
        recomendacion = "MODERADO",
        fechaRegistro = fecha,
        horasSueno = horas
    )

    private fun psicologo(id: Long, nombre: String, disponible: Boolean) = PsicologoEntity(
        id = id,
        nombre = nombre,
        especialidad = "Ansiedad",
        horario = "Lun-Vie",
        modalidad = "Virtual",
        ciudad = "Quito",
        descripcion = "",
        disponible = disponible,
        sincronizadoEn = 0L
    )
}

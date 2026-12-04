package ec.edu.puce.calmajoven.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/** Historial privado de tests. `diagnostico` y `recomendacion` guardan códigos de NivelEstres. */
@Entity(
    tableName = "evaluaciones",
    indices = [Index(value = ["fecha_registro"])]
)
data class EvaluacionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "apodo") val apodo: String,
    @ColumnInfo(name = "edad") val edad: Int?,
    @ColumnInfo(name = "puntaje") val puntaje: Int,
    @ColumnInfo(name = "diagnostico") val diagnostico: String,
    @ColumnInfo(name = "recomendacion") val recomendacion: String,
    @ColumnInfo(name = "fecha_registro") val fechaRegistro: Long,
    // Añadida en la versión 2 de la base (ver MIGRACION_1_2).
    @ColumnInfo(name = "horas_sueno") val horasSueno: Double? = null,
    // Añadida en la versión 3 (MIGRACION_2_3).
    @ColumnInfo(name = "puntos_dia", defaultValue = "0") val puntosDia: Int = 0
)

/** Ejercicios disponibles sin conexión; se siembran al crear la base. */
@Entity(tableName = "ejercicios_respiracion")
data class EjercicioEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "titulo") val titulo: String,
    @ColumnInfo(name = "descripcion") val descripcion: String,
    @ColumnInfo(name = "pasos") val pasos: String,
    @ColumnInfo(name = "duracion_minutos") val duracionMinutos: Int,
    @ColumnInfo(name = "nivel_recomendado") val nivelRecomendado: String?
)

/** Líneas de crisis en Ecuador: deben poder marcarse aunque no haya datos móviles ni Wi-Fi. */
@Entity(
    tableName = "lineas_ayuda",
    indices = [Index(value = ["telefono"], unique = true)]
)
data class LineaAyudaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "telefono") val telefono: String,
    @ColumnInfo(name = "descripcion") val descripcion: String,
    @ColumnInfo(name = "es_principal") val esPrincipal: Boolean,
    @ColumnInfo(name = "orden") val orden: Int
)

/**
 * Caché del directorio remoto. La llave primaria es el id que asigna el servidor (no se
 * autogenera) para que cada sincronización actualice el mismo registro en lugar de duplicarlo.
 */
@Entity(tableName = "psicologos")
data class PsicologoEntity(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "nombre") val nombre: String,
    @ColumnInfo(name = "especialidad") val especialidad: String,
    @ColumnInfo(name = "horario") val horario: String,
    @ColumnInfo(name = "modalidad") val modalidad: String,
    @ColumnInfo(name = "ciudad") val ciudad: String,
    @ColumnInfo(name = "descripcion") val descripcion: String,
    @ColumnInfo(name = "disponible") val disponible: Boolean,
    @ColumnInfo(name = "sincronizado_en") val sincronizadoEn: Long,
    // Añadida en la versión 3 (MIGRACION_2_3).
    @ColumnInfo(name = "enlace_chat") val enlaceChat: String? = null
)

/** Preguntas del día; se siembran al crear la base y se reemplazan al sincronizar. */
@Entity(tableName = "preguntas_dia")
data class PreguntaDiaEntity(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "texto") val texto: String,
    @ColumnInfo(name = "orden") val orden: Int
)

/** Consejos en su idioma original y la traducción hecha en el teléfono (null hasta traducirlo). */
@Entity(tableName = "consejos")
data class ConsejoEntity(
    @PrimaryKey val id: Long,
    @ColumnInfo(name = "texto_original") val textoOriginal: String,
    @ColumnInfo(name = "texto_traducido") val textoTraducido: String?
)

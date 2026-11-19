package ec.edu.puce.calmajoven.data.local

import ec.edu.puce.calmajoven.data.local.entity.EjercicioEntity
import ec.edu.puce.calmajoven.data.local.entity.LineaAyudaEntity
import ec.edu.puce.calmajoven.domain.model.NivelEstres

/** Contenido inicial que la app necesita aunque nunca se haya conectado a internet. */
internal object SemillaDatos {

    val ejercicios = listOf(
        EjercicioEntity(
            titulo = "Respirar 4 Tiempos",
            descripcion = "Baja el ritmo del cuerpo en menos de dos minutos.",
            pasos = "1. Inhala por la nariz contando hasta 4.\n" +
                "2. Sostén el aire contando hasta 4.\n" +
                "3. Exhala por la boca contando hasta 4.\n" +
                "4. Espera 4 segundos y repite cuatro veces.",
            duracionMinutos = 2,
            nivelRecomendado = NivelEstres.MODERADO.codigo
        ),
        EjercicioEntity(
            titulo = "Técnica de Relajación",
            descripcion = "Suelta la tensión músculo por músculo.",
            pasos = "1. Siéntate cómodo y cierra los ojos.\n" +
                "2. Aprieta los puños 5 segundos y suéltalos.\n" +
                "3. Repite con hombros, cara y piernas.\n" +
                "4. Nota la diferencia entre tensión y calma.",
            duracionMinutos = 5,
            nivelRecomendado = NivelEstres.ALTO.codigo
        ),
        EjercicioEntity(
            titulo = "Anclaje 5-4-3-2-1",
            descripcion = "Vuelve al presente cuando la mente se acelera.",
            pasos = "1. Nombra 5 cosas que ves.\n" +
                "2. Toca 4 cosas a tu alrededor.\n" +
                "3. Escucha 3 sonidos.\n" +
                "4. Identifica 2 olores y 1 sabor.",
            duracionMinutos = 3,
            nivelRecomendado = NivelEstres.ALTO.codigo
        ),
        EjercicioEntity(
            titulo = "Pausa de gratitud",
            descripcion = "Cierra el día notando lo que salió bien.",
            pasos = "1. Respira hondo tres veces.\n" +
                "2. Piensa en tres cosas buenas de hoy, aunque sean pequeñas.\n" +
                "3. Escríbelas o dilas en voz baja.",
            duracionMinutos = 3,
            nivelRecomendado = NivelEstres.CALMA.codigo
        )
    )

    val lineasAyuda = listOf(
        LineaAyudaEntity(
            nombre = "ECU 911",
            telefono = "911",
            descripcion = "Emergencias y atención en crisis las 24 horas.",
            esPrincipal = true,
            orden = 0
        ),
        LineaAyudaEntity(
            nombre = "Ministerio de Salud Pública",
            telefono = "171",
            descripcion = "Línea de salud del MSP con orientación en salud mental.",
            esPrincipal = false,
            orden = 1
        )
    )
}

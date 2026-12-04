package ec.edu.puce.calmajoven.data.remote

import ec.edu.puce.calmajoven.data.remote.dto.ConsejoDto
import ec.edu.puce.calmajoven.data.remote.dto.PreguntaDiaDto
import retrofit2.http.GET

/**
 * Contenido dinámico publicado como JSON en el repositorio (carpeta contenido/). Se edita con
 * un commit y la app lo descarga sin reinstalarse.
 */
interface ContenidoApiService {

    @GET("preguntas.json")
    suspend fun obtenerPreguntas(): List<PreguntaDiaDto>

    @GET("consejos.json")
    suspend fun obtenerConsejos(): List<ConsejoDto>
}

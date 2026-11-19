package ec.edu.puce.calmajoven.data.remote

import ec.edu.puce.calmajoven.data.remote.dto.PsicologoDto
import ec.edu.puce.calmajoven.data.remote.dto.SolicitudChatDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

/** Contrato HTTP declarativo. Las funciones suspend no bloquean el hilo que las llama. */
interface CalmaJovenApiService {

    @GET("psicologos")
    suspend fun obtenerPsicologos(): List<PsicologoDto>

    @GET("psicologos/{id}")
    suspend fun obtenerPsicologo(@Path("id") id: String): PsicologoDto

    @POST("solicitudes")
    suspend fun crearSolicitud(@Body solicitud: SolicitudChatDto): SolicitudChatDto

    @DELETE("solicitudes/{id}")
    suspend fun eliminarSolicitud(@Path("id") id: String): SolicitudChatDto
}

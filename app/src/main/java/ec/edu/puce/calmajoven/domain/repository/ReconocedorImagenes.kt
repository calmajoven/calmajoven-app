package ec.edu.puce.calmajoven.domain.repository

import ec.edu.puce.calmajoven.domain.model.ResultadoReconocimiento

/** Contrato del reconocimiento de imágenes: el dominio no sabe que detrás está ML Kit. */
interface ReconocedorImagenes {
    suspend fun reconocer(uriImagen: String): ResultadoReconocimiento
}

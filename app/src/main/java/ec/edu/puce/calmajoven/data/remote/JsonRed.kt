package ec.edu.puce.calmajoven.data.remote

import kotlinx.serialization.json.Json

/**
 * Configuración JSON compartida por Retrofit y el servidor simulado.
 * `encodeDefaults = true` envía también los campos con su valor por defecto (apodo vacío,
 * estado PENDIENTE): si se omiten, MockAPI los rellena con datos inventados.
 * `explicitNulls = false` evita enviar `"id": null` al crear recursos.
 */
val JsonRed: Json = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
    explicitNulls = false
    encodeDefaults = true
}

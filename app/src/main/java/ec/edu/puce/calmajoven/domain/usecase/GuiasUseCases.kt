package ec.edu.puce.calmajoven.domain.usecase

import ec.edu.puce.calmajoven.domain.model.EjercicioRespiracion
import ec.edu.puce.calmajoven.domain.model.EjerciciosParaTi
import ec.edu.puce.calmajoven.domain.repository.EjercicioRepository
import ec.edu.puce.calmajoven.domain.repository.EvaluacionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn

/**
 * Combina los ejercicios con el último diagnóstico y coloca primero los recomendados para ese
 * nivel. El ordenamiento corre en Dispatchers.Default para no ocupar el hilo principal.
 */
class ObtenerEjerciciosRecomendadosUseCase(
    private val ejercicios: EjercicioRepository,
    private val evaluaciones: EvaluacionRepository,
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    operator fun invoke(): Flow<EjerciciosParaTi> =
        combine(ejercicios.observarEjercicios(), evaluaciones.observarUltima()) { lista, ultima ->
            val nivel = ultima?.diagnostico
            EjerciciosParaTi(
                ultimoNivel = nivel,
                ejercicios = lista.sortedWith(
                    compareByDescending<EjercicioRespiracion> {
                        nivel != null && it.nivelRecomendado == nivel
                    }.thenBy { it.duracionMinutos }
                )
            )
        }.flowOn(dispatcher)
}

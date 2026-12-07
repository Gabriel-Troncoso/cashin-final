package org.ucb.cashin.tipocambio.domain

data class TipoCambio(val bolivianos: Double, val actualizadoEn: Long, val desdeCache: Boolean = false)

interface TipoCambioRepository {
    suspend fun obtener(): TipoCambio
}

class ObtenerTipoCambioUseCase(private val repository: TipoCambioRepository) {
    suspend operator fun invoke(): TipoCambio = repository.obtener()
}

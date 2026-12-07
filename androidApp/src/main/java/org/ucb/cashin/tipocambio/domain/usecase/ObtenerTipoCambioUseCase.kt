package org.ucb.cashin.tipocambio.domain.usecase

import org.ucb.cashin.tipocambio.domain.repository.TipoCambioRepository
import org.ucb.cashin.tipocambio.domain.model.TipoCambio


class ObtenerTipoCambioUseCase(private val repository: TipoCambioRepository) {
    suspend operator fun invoke(): TipoCambio = repository.obtener()
}

package org.ucb.cashin.tipocambio.domain.repository

import org.ucb.cashin.tipocambio.domain.model.TipoCambio


interface TipoCambioRepository {
    suspend fun obtener(): TipoCambio
}

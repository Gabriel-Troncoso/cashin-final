package org.ucb.cashin.tipocambio.domain.model



data class TipoCambio(val bolivianos: Double, val actualizadoEn: Long, val desdeCache: Boolean = false)

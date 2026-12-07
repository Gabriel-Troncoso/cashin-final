package org.ucb.cashin.tipocambio.presentation.state

import org.ucb.cashin.tipocambio.domain.model.TipoCambio

/** La tasa a mostrar (de internet o la guardada en Room), si se está cargando y si falló. */
data class TipoCambioUiState(val tasa: TipoCambio? = null, val cargando: Boolean = false, val error: Boolean = false)

package org.ucb.cashin.moneda.presentation.state

import org.ucb.cashin.moneda.domain.model.ConversionMoneda

/** La moneda con la que se muestran todos los montos de la app. */
data class MonedaUiState(
    val conversion: ConversionMoneda = ConversionMoneda(),
)

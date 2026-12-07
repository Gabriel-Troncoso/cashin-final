package org.ucb.cashin.tipocambio.presentation.state

/** Acciones que la pantalla del tipo de cambio envía al ViewModel. */
sealed interface TipoCambioEvent {
    data object Actualizar : TipoCambioEvent
}

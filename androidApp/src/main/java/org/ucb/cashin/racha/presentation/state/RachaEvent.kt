package org.ucb.cashin.racha.presentation.state

/** Acciones que la pantalla de racha envía al ViewModel. */
sealed interface RachaEvent {
    data object Cargar : RachaEvent
    data object Anotar : RachaEvent
    data object Volver : RachaEvent
}

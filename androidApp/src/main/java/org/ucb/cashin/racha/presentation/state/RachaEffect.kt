package org.ucb.cashin.racha.presentation.state

/** Navegación que la pantalla de racha hace una sola vez. */
sealed interface RachaEffect {
    data object NavegarAAnotar : RachaEffect
    data object NavegarAtras : RachaEffect
}

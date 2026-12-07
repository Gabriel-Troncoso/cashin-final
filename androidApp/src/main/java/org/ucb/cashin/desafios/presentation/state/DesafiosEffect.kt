package org.ucb.cashin.desafios.presentation.state

/** Navegación que la pantalla de Desafíos hace una sola vez. */
sealed interface DesafiosEffect {
    data object NavegarAtras : DesafiosEffect
}

package org.ucb.cashin.registros.presentation.state

/** Lo que el Historial hace una sola vez: navegar. */
sealed interface HistorialEffect {
    data class NavegarARegistro(val registroId: String) : HistorialEffect
    data object NavegarAAnotar : HistorialEffect
    data object NavegarAtras : HistorialEffect
}

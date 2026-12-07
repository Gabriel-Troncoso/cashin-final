package org.ucb.cashin.deudas.presentation.state

/** Lo que el detalle de una deuda hace una sola vez. */
sealed interface DetalleDeudaEffect {
    data object NavegarAEditar : DetalleDeudaEffect
    data object NavegarAtras : DetalleDeudaEffect
    /** La deuda se eliminó: se vuelve a la lista. */
    data object Eliminada : DetalleDeudaEffect
}

package org.ucb.cashin.deudas.presentation.state

/** Lo que el formulario de una deuda hace una sola vez. */
sealed interface FormularioDeudaEffect {
    /** La deuda se guardó: se navega a su detalle. */
    data class Guardada(val deudaId: String) : FormularioDeudaEffect
    /** Ir a la deuda abierta con la misma persona, con el monto ya escrito. */
    data class SumarA(val deudaId: String, val monto: String) : FormularioDeudaEffect
    data object NavegarAtras : FormularioDeudaEffect
}

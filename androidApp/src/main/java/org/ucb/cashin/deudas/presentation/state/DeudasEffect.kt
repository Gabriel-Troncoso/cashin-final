package org.ucb.cashin.deudas.presentation.state

import org.ucb.cashin.model.TipoDeuda

/** Navegación que la lista de deudas hace una sola vez. */
sealed interface DeudasEffect {
    data class AbrirDeuda(val deudaId: String) : DeudasEffect
    /** Nueva deuda del tipo de la pestaña abierta. */
    data class NuevaDeuda(val tipo: TipoDeuda) : DeudasEffect
    data object NavegarAtras : DeudasEffect
}

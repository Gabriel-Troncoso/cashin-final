package org.ucb.cashin.deudas.presentation.state

import org.ucb.cashin.model.TipoDeuda

/** Acciones que la lista de deudas envía al ViewModel. */
sealed interface DeudasEvent {
    data object Cargar : DeudasEvent
    data class CambiarTipo(val tipo: TipoDeuda) : DeudasEvent
    data object AlternarPagadas : DeudasEvent
    data class AbrirDeuda(val deudaId: String) : DeudasEvent
    data object Nueva : DeudasEvent
    data object Volver : DeudasEvent
}

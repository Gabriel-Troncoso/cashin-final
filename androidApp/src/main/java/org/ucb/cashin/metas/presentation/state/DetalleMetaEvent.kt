package org.ucb.cashin.metas.presentation.state

import org.ucb.cashin.model.TipoAporte

/** Acciones que la pantalla de una meta envía al ViewModel. */
sealed interface DetalleMetaEvent {
    data object Cargar : DetalleMetaEvent
    data object Editar : DetalleMetaEvent
    data object Volver : DetalleMetaEvent
    data class AbrirDialogo(val tipo: TipoAporte) : DetalleMetaEvent
    data object CerrarDialogo : DetalleMetaEvent
    data class CambiarMontoAporte(val valor: String) : DetalleMetaEvent
    data class CambiarNotaAporte(val valor: String) : DetalleMetaEvent
    data object GuardarAporte : DetalleMetaEvent
    data object Completar : DetalleMetaEvent
    /** La pantalla ya pidió confirmación. */
    data object Cancelar : DetalleMetaEvent
}

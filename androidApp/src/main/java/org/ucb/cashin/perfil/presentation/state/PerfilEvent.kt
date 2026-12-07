package org.ucb.cashin.perfil.presentation.state

import org.ucb.cashin.perfil.presentation.screen.OpcionPerfil

/** Acciones que la pantalla Perfil envía al ViewModel. */
sealed interface PerfilEvent {
    data object Cargar : PerfilEvent
    data object Editar : PerfilEvent
    data object AbrirRacha : PerfilEvent
    data class ElegirOpcion(val opcion: OpcionPerfil) : PerfilEvent
    /** La pantalla ya pidió confirmación. */
    data object CerrarSesion : PerfilEvent
}

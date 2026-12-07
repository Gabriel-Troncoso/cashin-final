package org.ucb.cashin.perfil.presentation.state

import org.ucb.cashin.model.Moneda
import org.ucb.cashin.perfil.presentation.screen.AvatarCashi

/** Acciones que "Editar perfil" envía al ViewModel. */
sealed interface EditarPerfilEvent {
    data object Cargar : EditarPerfilEvent
    data class ElegirAvatar(val avatar: AvatarCashi) : EditarPerfilEvent
    data class CambiarNombre(val valor: String) : EditarPerfilEvent
    data class CambiarMoneda(val moneda: Moneda) : EditarPerfilEvent
    /** Tocar el día elegido otra vez lo quita. */
    data class CambiarDiaCobro(val dia: Int?) : EditarPerfilEvent
    data object Guardar : EditarPerfilEvent
    data object CambiarContrasena : EditarPerfilEvent
    data object Volver : EditarPerfilEvent
}

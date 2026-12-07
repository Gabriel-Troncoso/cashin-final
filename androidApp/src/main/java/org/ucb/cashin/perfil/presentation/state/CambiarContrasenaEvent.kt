package org.ucb.cashin.perfil.presentation.state

/** Acciones que "Cambiar contraseña" envía al ViewModel. */
sealed interface CambiarContrasenaEvent {
    data class CambiarNueva(val valor: String) : CambiarContrasenaEvent
    data class CambiarRepetida(val valor: String) : CambiarContrasenaEvent
    data object Guardar : CambiarContrasenaEvent
    data object Volver : CambiarContrasenaEvent
}

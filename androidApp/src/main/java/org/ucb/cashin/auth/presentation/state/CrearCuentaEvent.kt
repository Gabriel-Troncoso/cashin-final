package org.ucb.cashin.auth.presentation.state

/** Acciones que la pantalla Crear cuenta envía al ViewModel. */
sealed interface CrearCuentaEvent {
    data class CambiarNombre(val valor: String) : CrearCuentaEvent
    data class CambiarCorreo(val valor: String) : CrearCuentaEvent
    data class CambiarContrasena(val valor: String) : CrearCuentaEvent
    data class CambiarConfirmar(val valor: String) : CrearCuentaEvent
    data object Crear : CrearCuentaEvent
    data object IrALogin : CrearCuentaEvent
    data object Volver : CrearCuentaEvent
}

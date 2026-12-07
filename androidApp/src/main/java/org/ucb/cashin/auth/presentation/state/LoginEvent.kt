package org.ucb.cashin.auth.presentation.state

/** Acciones que la pantalla de Login envía al ViewModel. */
sealed interface LoginEvent {
    data class CambiarCorreo(val valor: String) : LoginEvent
    data class CambiarContrasena(val valor: String) : LoginEvent
    data object Ingresar : LoginEvent
    data object IrACrearCuenta : LoginEvent
    data object Volver : LoginEvent
}

/** Cambios de estado que no necesitan ir a Firebase. */
internal fun reducirLogin(estado: LoginUiState, evento: LoginEvent): LoginUiState = when (evento) {
    is LoginEvent.CambiarCorreo -> estado.copy(correo = evento.valor, errorCorreo = null, error = null)
    is LoginEvent.CambiarContrasena -> estado.copy(contrasena = evento.valor, errorContrasena = null, error = null)
    LoginEvent.Ingresar, LoginEvent.IrACrearCuenta, LoginEvent.Volver -> estado
}

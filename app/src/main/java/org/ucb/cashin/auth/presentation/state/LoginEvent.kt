package org.ucb.cashin.auth.presentation.state

internal sealed interface LoginEvent {
    data class CambiarCorreo(val valor: String) : LoginEvent
    data class CambiarContrasena(val valor: String) : LoginEvent
    data object Ingresar : LoginEvent
}

internal fun reducirLogin(estado: LoginUiState, intencion: LoginEvent): LoginUiState = when (intencion) {
    is LoginEvent.CambiarCorreo -> estado.copy(correo = intencion.valor, errorCorreo = null, error = null)
    is LoginEvent.CambiarContrasena -> estado.copy(contrasena = intencion.valor, errorContrasena = null, error = null)
    LoginEvent.Ingresar -> estado
}

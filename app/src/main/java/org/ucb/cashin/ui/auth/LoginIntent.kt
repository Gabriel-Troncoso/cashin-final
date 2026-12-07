package org.ucb.cashin.ui.auth

internal sealed interface LoginIntent {
    data class CambiarCorreo(val valor: String) : LoginIntent
    data class CambiarContrasena(val valor: String) : LoginIntent
    data object Ingresar : LoginIntent
}

internal fun reducirLogin(estado: LoginUiState, intencion: LoginIntent): LoginUiState = when (intencion) {
    is LoginIntent.CambiarCorreo -> estado.copy(correo = intencion.valor, errorCorreo = null, error = null)
    is LoginIntent.CambiarContrasena -> estado.copy(contrasena = intencion.valor, errorContrasena = null, error = null)
    LoginIntent.Ingresar -> estado
}

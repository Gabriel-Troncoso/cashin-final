package org.ucb.cashin.ui.auth

import org.ucb.cashin.R

internal sealed interface LoginIntent {
    data class CambiarCorreo(val valor: String) : LoginIntent
    data class CambiarContrasena(val valor: String) : LoginIntent
    data class GoogleResultado(val resultado: ResultadoGoogle) : LoginIntent
    data object Ingresar : LoginIntent
    data object GoogleInicio : LoginIntent
    data object GoogleSinConfigurar : LoginIntent
    data object AvisoVisto : LoginIntent
    data object CerrarCorreoConCuenta : LoginIntent
}

internal fun reducirLogin(estado: LoginUiState, intencion: LoginIntent): LoginUiState = when (intencion) {
    is LoginIntent.CambiarCorreo -> estado.copy(correo = intencion.valor, errorCorreo = null, error = null)
    is LoginIntent.CambiarContrasena -> estado.copy(contrasena = intencion.valor, errorContrasena = null, error = null)
    LoginIntent.GoogleInicio -> estado.copy(cargandoGoogle = true, error = null, avisoGoogle = null)
    LoginIntent.GoogleSinConfigurar -> estado.copy(avisoGoogle = R.string.login_google_sin_configurar)
    LoginIntent.AvisoVisto -> estado.copy(avisoGoogle = null)
    LoginIntent.CerrarCorreoConCuenta -> estado.copy(correoConCuenta = false)
    LoginIntent.Ingresar -> estado
    is LoginIntent.GoogleResultado -> when (intencion.resultado) {
        ResultadoGoogle.LISTO, ResultadoGoogle.CANCELADO -> estado.copy(cargandoGoogle = false)
        ResultadoGoogle.SIN_CONEXION -> estado.copy(cargandoGoogle = false, avisoGoogle = R.string.login_google_sin_conexion)
        ResultadoGoogle.SIN_CUENTA_GOOGLE -> estado.copy(cargandoGoogle = false, avisoGoogle = R.string.login_google_sin_cuenta)
        ResultadoGoogle.CUENTA_CON_CORREO -> estado.copy(cargandoGoogle = false, correoConCuenta = true)
        ResultadoGoogle.ERROR -> estado.copy(cargandoGoogle = false, avisoGoogle = R.string.login_google_error)
    }
}

package org.ucb.cashin.auth.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp

data class CrearCuentaUiState(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    val confirmar: String = "",
    @StringRes val errorNombre: Int? = null,
    @StringRes val errorCorreo: Int? = null,
    @StringRes val errorContrasena: Int? = null,
    @StringRes val errorConfirmar: Int? = null,
    val error: ErrorApp? = null,
    val cargando: Boolean = false,
    /** Distinto de null cuando Firebase envió el correo de verificación a esa dirección. */
    val correoConfirmacion: String? = null,
)

package org.ucb.cashin.auth.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp

data class LoginUiState(
    val correo: String = "",
    val contrasena: String = "",
    @StringRes val errorCorreo: Int? = null,
    @StringRes val errorContrasena: Int? = null,
    val error: ErrorApp? = null,
    val cargando: Boolean = false,
)

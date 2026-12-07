package org.ucb.cashin.perfil.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp

data class CambiarContrasenaUiState(
    val nueva: String = "",
    val repetida: String = "",
    @StringRes val errorNueva: Int? = null,
    @StringRes val errorRepetida: Int? = null,
    val guardando: Boolean = false,
    val error: ErrorApp? = null,
)

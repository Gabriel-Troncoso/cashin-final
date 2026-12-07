package org.ucb.cashin.auth.presentation.viewmodel

import org.ucb.cashin.auth.presentation.state.LoginEvent
import org.ucb.cashin.auth.presentation.state.LoginUiState
import org.ucb.cashin.auth.presentation.state.reducirLogin
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.R
import org.ucb.cashin.auth.domain.usecase.IngresarUseCase
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Validaciones


/** Ingresar con correo y contraseña. Al ingresar, CashinRaiz cambia sola a la app principal. */
class LoginViewModel(private val ingresarUsuario: IngresarUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    internal fun emitEvent(intencion: LoginEvent) {
        when (intencion) {
            LoginEvent.Ingresar -> ingresar()
            else -> _uiState.update { reducirLogin(it, intencion) }
        }
    }

    private fun ingresar() {
        val estado = _uiState.value
        if (estado.cargando) return
        val errorCorreo = if (Validaciones.correoValido(estado.correo)) null else R.string.validacion_correo
        val errorContrasena = if (estado.contrasena.isNotEmpty()) null else R.string.validacion_contrasena_vacia
        if (errorCorreo != null || errorContrasena != null) {
            _uiState.update { it.copy(errorCorreo = errorCorreo, errorContrasena = errorContrasena) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            ingresarUsuario(estado.correo, estado.contrasena)
                .onSuccess { _uiState.update { it.copy(cargando = false) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }
}

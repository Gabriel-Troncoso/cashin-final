package org.ucb.cashin.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.R
import org.ucb.cashin.auth.domain.usecase.IngresarUseCase
import org.ucb.cashin.auth.presentation.state.LoginEffect
import org.ucb.cashin.auth.presentation.state.LoginEvent
import org.ucb.cashin.auth.presentation.state.LoginUiState
import org.ucb.cashin.auth.presentation.state.reducirLogin
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Validaciones

/** Ingresar con correo y contraseña. Al ingresar, CashinRaiz cambia sola a la app principal. */
class LoginViewModel(private val ingresarUsuario: IngresarUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>()
    val effect: SharedFlow<LoginEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: LoginEvent) {
        when (evento) {
            LoginEvent.Ingresar -> ingresar()
            LoginEvent.IrACrearCuenta -> emitEffect(LoginEffect.NavegarACrearCuenta)
            LoginEvent.Volver -> emitEffect(LoginEffect.NavegarAtras)
            is LoginEvent.CambiarCorreo, is LoginEvent.CambiarContrasena -> _uiState.update { reducirLogin(it, evento) }
        }
    }

    private fun emitEffect(efecto: LoginEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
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

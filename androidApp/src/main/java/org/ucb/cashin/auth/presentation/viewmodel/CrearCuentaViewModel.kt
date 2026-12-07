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
import org.ucb.cashin.auth.domain.model.ResultadoRegistro
import org.ucb.cashin.auth.domain.usecase.RegistrarUseCase
import org.ucb.cashin.auth.presentation.state.CrearCuentaEffect
import org.ucb.cashin.auth.presentation.state.CrearCuentaEvent
import org.ucb.cashin.auth.presentation.state.CrearCuentaUiState
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Validaciones

/** Crear cuenta con nombre, correo y contraseña (el perfil se crea al entrar por primera vez). */
class CrearCuentaViewModel(private val registrar: RegistrarUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(CrearCuentaUiState())
    val uiState: StateFlow<CrearCuentaUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<CrearCuentaEffect>()
    val effect: SharedFlow<CrearCuentaEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: CrearCuentaEvent) {
        when (evento) {
            is CrearCuentaEvent.CambiarNombre ->
                _uiState.update { it.copy(nombre = evento.valor, errorNombre = null, error = null) }
            is CrearCuentaEvent.CambiarCorreo ->
                _uiState.update { it.copy(correo = evento.valor, errorCorreo = null, error = null) }
            is CrearCuentaEvent.CambiarContrasena ->
                _uiState.update { it.copy(contrasena = evento.valor, errorContrasena = null, error = null) }
            is CrearCuentaEvent.CambiarConfirmar ->
                _uiState.update { it.copy(confirmar = evento.valor, errorConfirmar = null, error = null) }
            CrearCuentaEvent.Crear -> crearCuenta()
            CrearCuentaEvent.IrALogin -> emitEffect(CrearCuentaEffect.NavegarALogin)
            CrearCuentaEvent.Volver -> emitEffect(CrearCuentaEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: CrearCuentaEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    private fun crearCuenta() {
        val s = _uiState.value
        if (s.cargando) return
        val errores = s.copy(
            errorNombre = if (Validaciones.nombreValido(s.nombre)) null else R.string.validacion_nombre,
            errorCorreo = if (Validaciones.correoValido(s.correo)) null else R.string.validacion_correo,
            errorContrasena = if (Validaciones.contrasenaValida(s.contrasena)) null else R.string.validacion_contrasena,
            errorConfirmar = if (s.confirmar == s.contrasena) null else R.string.validacion_no_coinciden,
        )
        if (listOf(errores.errorNombre, errores.errorCorreo, errores.errorContrasena, errores.errorConfirmar).any { it != null }) {
            _uiState.value = errores
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            registrar(s.nombre, s.correo, s.contrasena)
                .onSuccess { resultado ->
                    _uiState.update {
                        it.copy(
                            cargando = false,
                            correoConfirmacion = if (resultado == ResultadoRegistro.CONFIRMAR_CORREO) s.correo.trim() else null,
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }
}

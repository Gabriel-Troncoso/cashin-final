package org.ucb.cashin.perfil.presentation.viewmodel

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
import org.ucb.cashin.auth.domain.usecase.CambiarContrasenaUseCase
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Validaciones
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaEffect
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaEvent
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaUiState

/** Cambiar la contraseña con la sesión iniciada: se pide la nueva dos veces. Solo cuentas con correo. */
class CambiarContrasenaViewModel(private val cambiarContrasena: CambiarContrasenaUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(CambiarContrasenaUiState())
    val uiState: StateFlow<CambiarContrasenaUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<CambiarContrasenaEffect>()
    val effect: SharedFlow<CambiarContrasenaEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: CambiarContrasenaEvent) {
        when (evento) {
            is CambiarContrasenaEvent.CambiarNueva ->
                _uiState.update { it.copy(nueva = evento.valor, errorNueva = null, error = null) }
            is CambiarContrasenaEvent.CambiarRepetida ->
                _uiState.update { it.copy(repetida = evento.valor, errorRepetida = null, error = null) }
            CambiarContrasenaEvent.Guardar -> guardar()
            CambiarContrasenaEvent.Volver -> viewModelScope.launch { _effect.emit(CambiarContrasenaEffect.NavegarAtras) }
        }
    }

    private fun guardar() {
        val estado = _uiState.value
        if (estado.guardando) return
        val errorNueva = if (!Validaciones.contrasenaValida(estado.nueva)) R.string.validacion_contrasena else null
        val errorRepetida = if (estado.repetida != estado.nueva) R.string.validacion_no_coinciden else null
        if (errorNueva != null || errorRepetida != null) {
            _uiState.update { it.copy(errorNueva = errorNueva, errorRepetida = errorRepetida) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }
            cambiarContrasena(estado.nueva)
                .onSuccess {
                    _uiState.update { it.copy(guardando = false) }
                    _effect.emit(CambiarContrasenaEffect.Guardada)
                }
                .onFailure { e -> _uiState.update { it.copy(guardando = false, error = e.comoErrorApp()) } }
        }
    }
}

package org.ucb.cashin.perfil.presentation.viewmodel

import org.koin.compose.viewmodel.koinViewModel
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.R
import org.ucb.cashin.auth.domain.usecase.CambiarContrasenaUseCase
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.designsystem.components.CashinBoton
import org.ucb.cashin.designsystem.components.CashinCampoTexto
import org.ucb.cashin.designsystem.components.CashinTopBar
import org.ucb.cashin.designsystem.components.mensaje
import org.ucb.cashin.designsystem.theme.CashinColores
import org.ucb.cashin.designsystem.theme.CashinTheme
import org.ucb.cashin.designsystem.theme.Espacio
import org.ucb.cashin.core.util.Validaciones

data class CambiarContrasenaUiState(
    val nueva: String = "",
    val repetida: String = "",
    @StringRes val errorNueva: Int? = null,
    @StringRes val errorRepetida: Int? = null,
    val guardando: Boolean = false,
    val error: ErrorApp? = null,
    val guardada: Boolean = false,
)

/** Cambiar la contraseña con la sesión iniciada: se pide la nueva dos veces. Solo cuentas con correo. */
class CambiarContrasenaViewModel(private val cambiarContrasena: CambiarContrasenaUseCase) : ViewModel() {

    private val _uiState = MutableStateFlow(CambiarContrasenaUiState())
    val uiState: StateFlow<CambiarContrasenaUiState> = _uiState.asStateFlow()

    fun onNueva(valor: String) = _uiState.update { it.copy(nueva = valor, errorNueva = null, error = null) }

    fun onRepetida(valor: String) = _uiState.update { it.copy(repetida = valor, errorRepetida = null, error = null) }

    fun guardar() {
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
                .onSuccess { _uiState.update { it.copy(guardando = false, guardada = true) } }
                .onFailure { e -> _uiState.update { it.copy(guardando = false, error = e.comoErrorApp()) } }
        }
    }
}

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
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Validaciones
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.perfil.presentation.screen.AvatarCashi
import org.ucb.cashin.perfil.presentation.state.EditarPerfilEffect
import org.ucb.cashin.perfil.presentation.state.EditarPerfilEvent
import org.ucb.cashin.perfil.presentation.state.EditarPerfilUiState

/** Cambiar avatar, nombre, moneda y día de cobro. Se guarda todo junto con "Guardar cambios". */
class EditarPerfilViewModel(
    private val perfilRepository: PerfilUseCases,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EditarPerfilUiState())
    val uiState: StateFlow<EditarPerfilUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<EditarPerfilEffect>()
    val effect: SharedFlow<EditarPerfilEffect> = _effect.asSharedFlow()

    init { cargar() }

    fun emitEvent(evento: EditarPerfilEvent) {
        when (evento) {
            EditarPerfilEvent.Cargar -> cargar()
            is EditarPerfilEvent.ElegirAvatar -> onAvatar(evento.avatar)
            is EditarPerfilEvent.CambiarNombre -> onNombre(evento.valor)
            is EditarPerfilEvent.CambiarMoneda -> onMoneda(evento.moneda)
            is EditarPerfilEvent.CambiarDiaCobro -> onDiaCobro(evento.dia)
            EditarPerfilEvent.Guardar -> guardar()
            EditarPerfilEvent.CambiarContrasena -> emitEffect(EditarPerfilEffect.NavegarACambiarContrasena)
            EditarPerfilEvent.Volver -> emitEffect(EditarPerfilEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: EditarPerfilEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, errorCarga = null) }
            perfilRepository.obtener()
                .onSuccess { perfil ->
                    _uiState.update {
                        it.copy(
                            perfil = perfil,
                            avatar = AvatarCashi.de(perfil.avatar),
                            nombre = perfil.nombre,
                            moneda = perfil.moneda,
                            diaCobro = perfil.diaCobro,
                            cargando = false,
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, errorCarga = e.comoErrorApp()) } }
        }
    }

    private fun onAvatar(avatar: AvatarCashi) = _uiState.update { it.copy(avatar = avatar) }

    /** El nombre no puede pasar de 80 caracteres. */
    private fun onNombre(valor: String) =
        _uiState.update { it.copy(nombre = valor.take(Validaciones.MAX_NOMBRE), errorNombre = null) }

    private fun onMoneda(moneda: Moneda) = _uiState.update { it.copy(moneda = moneda) }

    /** Tocar el día elegido otra vez lo quita. */
    private fun onDiaCobro(dia: Int?) = _uiState.update {
        it.copy(diaCobro = if (dia == it.diaCobro) null else dia?.takeIf { d -> d in 1..31 })
    }

    private fun guardar() {
        val estado = _uiState.value
        val perfil = estado.perfil ?: return
        if (estado.guardando) return
        if (!Validaciones.nombreValido(estado.nombre)) {
            _uiState.update { it.copy(errorNombre = R.string.validacion_nombre) }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGuardar = null) }
            perfilRepository.actualizarTodo(
                id = perfil.id,
                nombre = estado.nombre.trim(),
                moneda = estado.moneda,
                avatar = estado.avatar.clave,
                diaCobro = estado.diaCobro,
                diaCobroCambio = estado.diaCobro != perfil.diaCobro,
            )
                .onSuccess {
                    _uiState.update { it.copy(guardando = false) }
                    _effect.emit(EditarPerfilEffect.Guardado)
                }
                .onFailure { e -> _uiState.update { it.copy(guardando = false, errorGuardar = e.comoErrorApp()) } }
        }
    }
}

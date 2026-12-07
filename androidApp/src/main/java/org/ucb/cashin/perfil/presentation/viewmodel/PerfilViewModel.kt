package org.ucb.cashin.perfil.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.auth.domain.usecase.CerrarSesionUseCase
import org.ucb.cashin.auth.domain.usecase.ObtenerCorreoActualUseCase
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.perfil.presentation.state.PerfilEffect
import org.ucb.cashin.perfil.presentation.state.PerfilEvent
import org.ucb.cashin.perfil.presentation.state.PerfilUiState
import org.ucb.cashin.recordatorio.domain.usecase.ActividadRecordatorioUseCases

/**
 * El perfil con avatar, nivel, XP, racha y los números de todo lo que hizo en la app.
 * Lo que se edita está en "Editar perfil". Cerrar sesión.
 */
class PerfilViewModel(
    obtenerCorreoActual: ObtenerCorreoActualUseCase,
    private val cerrarSesionUsuario: CerrarSesionUseCase,
    private val perfilRepository: PerfilUseCases,
    private val recordatorio: ActividadRecordatorioUseCases,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PerfilUiState(correo = obtenerCorreoActual().orEmpty()))
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<PerfilEffect>()
    val effect: SharedFlow<PerfilEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: PerfilEvent) {
        when (evento) {
            PerfilEvent.Cargar -> cargar()
            PerfilEvent.Editar -> emitEffect(PerfilEffect.NavegarAEditar)
            PerfilEvent.AbrirRacha -> emitEffect(PerfilEffect.NavegarARacha)
            is PerfilEvent.ElegirOpcion -> emitEffect(PerfilEffect.NavegarAOpcion(evento.opcion))
            PerfilEvent.CerrarSesion -> cerrarSesion()
        }
    }

    private fun emitEffect(efecto: PerfilEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** Trae el perfil y sus números. Se pide cada vez que se abre la pestaña, así todo está al día. */
    private fun cargar() {
        viewModelScope.launch {
            val ajuste = recordatorio.ajuste()
            _uiState.update { it.copy(cargando = it.perfil == null, errorCarga = null, recordatorio = ajuste) }
            val estadisticas = async { perfilRepository.estadisticas() }
            perfilRepository.obtener()
                .onSuccess { perfil ->
                    _uiState.update {
                        it.copy(perfil = perfil, racha = perfil.rachaVigente(Formato.hoy()), cargando = false, errorCarga = null)
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, errorCarga = e.comoErrorApp()) } }
            // Los números son un extra: si fallan, el resto del perfil se ve igual.
            estadisticas.await().onSuccess { numeros -> _uiState.update { it.copy(estadisticas = numeros) } }
        }
    }

    /** Al cerrar sesión, CashinRaiz vuelve sola a la pantalla de Bienvenida. */
    private fun cerrarSesion() {
        viewModelScope.launch {
            _uiState.update { it.copy(cerrandoSesion = true, error = null) }
            cerrarSesionUsuario()
                .onFailure { e -> _uiState.update { it.copy(cerrandoSesion = false, error = e.comoErrorApp()) } }
        }
    }
}

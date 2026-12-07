package org.ucb.cashin.deudas.presentation.viewmodel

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
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.deudas.domain.usecase.DeudaUseCases
import org.ucb.cashin.deudas.presentation.state.DeudasEffect
import org.ucb.cashin.deudas.presentation.state.DeudasEvent
import org.ucb.cashin.deudas.presentation.state.DeudasUiState

/** Lista de deudas en dos pestañas, "Debo" y "Me deben", con lo que falta de cada lado. */
class DeudasViewModel(private val deudaRepository: DeudaUseCases) : ViewModel() {

    private val _uiState = MutableStateFlow(DeudasUiState())
    val uiState: StateFlow<DeudasUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<DeudasEffect>()
    val effect: SharedFlow<DeudasEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: DeudasEvent) {
        when (evento) {
            DeudasEvent.Cargar -> cargar()
            is DeudasEvent.CambiarTipo -> _uiState.update { it.copy(tipo = evento.tipo, mostrarPagadas = false) }
            DeudasEvent.AlternarPagadas -> _uiState.update { it.copy(mostrarPagadas = !it.mostrarPagadas) }
            is DeudasEvent.AbrirDeuda -> emitEffect(DeudasEffect.AbrirDeuda(evento.deudaId))
            DeudasEvent.Nueva -> emitEffect(DeudasEffect.NuevaDeuda(_uiState.value.tipo))
            DeudasEvent.Volver -> emitEffect(DeudasEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: DeudasEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** Se llama cada vez que se abre la pantalla. Si ya hay datos, se actualizan sin mostrar la carga. */
    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = it.deudas.isEmpty(), error = null, hoy = Formato.hoy()) }
            deudaRepository.listar()
                .onSuccess { lista -> _uiState.update { it.copy(deudas = lista, cargando = false) } }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }
}

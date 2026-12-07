package org.ucb.cashin.tipocambio.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.tipocambio.domain.usecase.ObtenerTipoCambioUseCase
import org.ucb.cashin.tipocambio.presentation.state.TipoCambioEvent
import org.ucb.cashin.tipocambio.presentation.state.TipoCambioUiState

class TipoCambioViewModel(private val obtener: ObtenerTipoCambioUseCase) : ViewModel() {
    private val _uiState = MutableStateFlow(TipoCambioUiState())
    val uiState: StateFlow<TipoCambioUiState> = _uiState.asStateFlow()

    init { emitEvent(TipoCambioEvent.Actualizar) }

    fun emitEvent(evento: TipoCambioEvent) {
        when (evento) {
            TipoCambioEvent.Actualizar -> actualizar()
        }
    }

    private fun actualizar() {
        if (_uiState.value.cargando) return
        _uiState.update { it.copy(cargando = true, error = false) }
        viewModelScope.launch {
            try {
                _uiState.value = TipoCambioUiState(tasa = obtener())
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                _uiState.update { it.copy(cargando = false, error = true) }
            }
        }
    }
}

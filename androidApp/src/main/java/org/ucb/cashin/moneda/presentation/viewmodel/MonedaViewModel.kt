package org.ucb.cashin.moneda.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.moneda.domain.usecase.ObtenerConversionMonedaUseCase
import org.ucb.cashin.moneda.presentation.state.MonedaEvent
import org.ucb.cashin.moneda.presentation.state.MonedaUiState

/** Carga la moneda del perfil y el tipo de cambio para mostrar los montos en Bs o $us. */
class MonedaViewModel(
    private val obtenerConversion: ObtenerConversionMonedaUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MonedaUiState())
    val uiState: StateFlow<MonedaUiState> = _uiState.asStateFlow()

    fun emitEvent(evento: MonedaEvent) {
        when (evento) {
            MonedaEvent.Cargar -> cargar()
        }
    }

    private fun cargar() {
        viewModelScope.launch {
            val conversion = obtenerConversion()
            _uiState.update { it.copy(conversion = conversion) }
        }
    }
}

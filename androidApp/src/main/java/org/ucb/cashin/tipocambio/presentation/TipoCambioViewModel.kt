package org.ucb.cashin.tipocambio.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.tipocambio.domain.usecase.ObtenerTipoCambioUseCase
import org.ucb.cashin.tipocambio.domain.model.TipoCambio

data class TipoCambioUiState(val tasa: TipoCambio? = null, val cargando: Boolean = false, val error: Boolean = false)

enum class TipoCambioEvent { ACTUALIZAR }

class TipoCambioViewModel(private val obtener: ObtenerTipoCambioUseCase) : ViewModel() {
    private val estado = MutableStateFlow(TipoCambioUiState())
    val uiState = estado.asStateFlow()

    init { procesar(TipoCambioEvent.ACTUALIZAR) }

    fun procesar(evento: TipoCambioEvent) = when (evento) {
        TipoCambioEvent.ACTUALIZAR -> actualizar()
    }

    private fun actualizar() {
        if (estado.value.cargando) return
        estado.update { it.copy(cargando = true, error = false) }
        viewModelScope.launch {
            try {
                estado.value = TipoCambioUiState(tasa = obtener())
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                estado.update { it.copy(cargando = false, error = true) }
            }
        }
    }
}

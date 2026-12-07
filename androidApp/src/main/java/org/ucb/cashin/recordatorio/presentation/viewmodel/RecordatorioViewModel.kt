package org.ucb.cashin.recordatorio.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.recordatorio.domain.repository.ProgramadorRecordatorio
import org.ucb.cashin.recordatorio.domain.usecase.GuardarAjusteUseCase
import org.ucb.cashin.recordatorio.domain.usecase.ObtenerAjusteUseCase
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioEffect
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioEvent
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioUiState

class RecordatorioViewModel(
    private val obtener: ObtenerAjusteUseCase,
    private val guardar: GuardarAjusteUseCase,
    private val local: ProgramadorRecordatorio,
) : ViewModel() {
    private val _uiState = MutableStateFlow(RecordatorioUiState())
    val uiState: StateFlow<RecordatorioUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<RecordatorioEffect>()
    val effect: SharedFlow<RecordatorioEffect> = _effect.asSharedFlow()

    init { emitEvent(RecordatorioEvent.Cargar) }

    fun emitEvent(evento: RecordatorioEvent) {
        if (evento == RecordatorioEvent.RevisarPermiso) {
            _uiState.update { it.copy(sinPermiso = it.ajuste.activo && !local.puedeNotificar()) }
            return
        }
        if (_uiState.value.ocupado) return
        when (evento) {
            is RecordatorioEvent.Activo -> _uiState.update { it.copy(ajuste = it.ajuste.copy(activo = evento.valor)) }
            is RecordatorioEvent.Hora -> _uiState.update {
                it.copy(ajuste = it.ajuste.copy(hora = evento.hora, minuto = evento.minuto))
            }
            is RecordatorioEvent.Laborables -> _uiState.update {
                it.copy(ajuste = it.ajuste.copy(soloLaborables = evento.valor))
            }
            RecordatorioEvent.Cargar -> ejecutar {
                val ajuste = obtener()
                _uiState.update { it.copy(ajuste = ajuste, sinPermiso = ajuste.activo && !local.puedeNotificar()) }
            }
            RecordatorioEvent.Guardar -> ejecutar {
                guardar(_uiState.value.ajuste)
                local.programar()
                _effect.emit(RecordatorioEffect.Guardado)
            }
            RecordatorioEvent.RevisarPermiso -> Unit
        }
    }

    private fun ejecutar(operacion: suspend () -> Unit) {
        _uiState.update { it.copy(ocupado = true, error = false) }
        viewModelScope.launch {
            try {
                operacion()
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                _uiState.update { it.copy(error = true) }
            } finally {
                _uiState.update { it.copy(ocupado = false) }
            }
        }
    }
}

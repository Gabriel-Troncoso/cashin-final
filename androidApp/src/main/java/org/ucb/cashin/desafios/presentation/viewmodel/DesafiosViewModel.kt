package org.ucb.cashin.desafios.presentation.viewmodel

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
import org.ucb.cashin.desafios.domain.usecase.DesafioUseCases
import org.ucb.cashin.desafios.domain.usecase.RenovadorDesafios
import org.ucb.cashin.desafios.presentation.state.DesafiosEffect
import org.ucb.cashin.desafios.presentation.state.DesafiosEvent
import org.ucb.cashin.desafios.presentation.state.DesafiosUiState
import org.ucb.cashin.model.EstadoDesafio

/**
 * Los desafíos llegan solos. Al abrir, se evalúan los activos (cumplido o
 * fallido, con su XP) y el renovador asigna los de la semana o el mes si todavía no llegaron.
 */
class DesafiosViewModel(
    private val desafioRepository: DesafioUseCases,
    private val renovadorDesafios: RenovadorDesafios,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DesafiosUiState())
    val uiState: StateFlow<DesafiosUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<DesafiosEffect>()
    val effect: SharedFlow<DesafiosEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: DesafiosEvent) {
        when (evento) {
            DesafiosEvent.Cargar -> cargar()
            is DesafiosEvent.Descartar -> descartar(evento.desafioId)
            DesafiosEvent.ResultadoVisto ->
                _uiState.update { it.copy(resultadosPorMostrar = it.resultadosPorMostrar.drop(1)) }
            DesafiosEvent.NuevosVistos -> _uiState.update { it.copy(nuevos = emptySet()) }
            DesafiosEvent.Volver -> viewModelScope.launch { _effect.emit(DesafiosEffect.NavegarAtras) }
        }
    }

    /**
     * Primero evalúa (cierra lo de la semana o mes pasado y suma XP), luego asigna lo nuevo
     * y al final trae activos, progreso e historial.
     */
    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = it.activos.isEmpty() && it.historial.isEmpty(), error = null) }

            val evaluados = desafioRepository.evaluar().getOrElse { e -> return@launch mostrarError(e) }
            val llegaron = renovadorDesafios.renovar()
            val activos = desafioRepository.listarActivos().getOrElse { e -> return@launch mostrarError(e) }
            val progreso = desafioRepository.progreso().getOrElse { e -> return@launch mostrarError(e) }
            val historial = desafioRepository.listarHistorial().getOrElse { e -> return@launch mostrarError(e) }

            _uiState.update {
                it.copy(
                    cargando = false,
                    activos = activos.sortedWith(compareBy({ d -> d.periodo.ordinal }, { d -> d.titulo })),
                    progreso = progreso.associateBy { p -> p.desafioId },
                    historial = historial,
                    nuevos = it.nuevos + llegaron.map { d -> d.id },
                    resultadosPorMostrar = it.resultadosPorMostrar + evaluados
                        .filter { d -> d.estado == EstadoDesafio.CUMPLIDO || d.estado == EstadoDesafio.FALLIDO },
                )
            }
        }
    }

    /** Descarta un desafío activo. La pantalla ya pidió confirmación. No llega otro hasta el próximo periodo. */
    private fun descartar(desafioId: String) {
        if (_uiState.value.descartando != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(descartando = desafioId, errorAccion = null) }
            desafioRepository.descartar(desafioId)
                .onSuccess {
                    _uiState.update { it.copy(descartando = null) }
                    cargar()
                }
                .onFailure { e -> _uiState.update { it.copy(descartando = null, errorAccion = e.comoErrorApp()) } }
        }
    }

    private fun mostrarError(e: Throwable) =
        _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
}

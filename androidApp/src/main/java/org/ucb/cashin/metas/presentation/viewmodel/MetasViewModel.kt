package org.ucb.cashin.metas.presentation.viewmodel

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
import org.ucb.cashin.metas.domain.usecase.ListarMetasUseCase
import org.ucb.cashin.metas.presentation.state.MetasEffect
import org.ucb.cashin.metas.presentation.state.MetasEvent
import org.ucb.cashin.metas.presentation.state.MetasUiState
import org.ucb.cashin.model.EstadoMeta

/** Lista de metas con su avance, separando las completadas. */
class MetasViewModel(
    private val listarMetas: ListarMetasUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MetasUiState())
    val uiState: StateFlow<MetasUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<MetasEffect>()
    val effect: SharedFlow<MetasEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: MetasEvent) {
        when (evento) {
            MetasEvent.Cargar -> cargar()
            MetasEvent.AlternarCompletadas -> _uiState.update { it.copy(verCompletadas = !it.verCompletadas) }
            MetasEvent.NuevaMeta -> emitEffect(MetasEffect.NuevaMeta)
            is MetasEvent.AbrirMeta -> emitEffect(MetasEffect.AbrirMeta(evento.id))
        }
    }

    private fun emitEffect(efecto: MetasEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** Se llama cada vez que se abre la pestaña (después de crear una meta o anotar un ahorro). */
    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = it.sinMetas, error = null) }
            listarMetas()
                .onSuccess { lista ->
                    val (completadas, activas) = lista.partition { meta -> meta.estado == EstadoMeta.COMPLETADA }
                    _uiState.update { it.copy(activas = activas, completadas = completadas, cargando = false) }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }
}

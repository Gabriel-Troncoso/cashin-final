package org.ucb.cashin.planificados.presentation.viewmodel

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
import org.ucb.cashin.categorias.domain.usecase.CategoriaUseCases
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.RegistroPlanificado
import org.ucb.cashin.model.sePuedeMarcar
import org.ucb.cashin.planificados.domain.usecase.PlanificadoUseCases
import org.ucb.cashin.planificados.presentation.state.PlanificadoConCategoria
import org.ucb.cashin.planificados.presentation.state.PlanificadosEffect
import org.ucb.cashin.planificados.presentation.state.PlanificadosEvent
import org.ucb.cashin.planificados.presentation.state.PlanificadosUiState

/**
 * Lista de pagos e ingresos esperados.
 * "Ya lo pagué / cobré" crea la anotación y mueve la próxima fecha (una sola vez por periodo).
 */
class PlanificadosViewModel(
    private val planificadoRepository: PlanificadoUseCases,
    private val categoriaRepository: CategoriaUseCases,
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlanificadosUiState())
    val uiState: StateFlow<PlanificadosUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<PlanificadosEffect>()
    val effect: SharedFlow<PlanificadosEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: PlanificadosEvent) {
        when (evento) {
            PlanificadosEvent.Cargar -> cargar()
            PlanificadosEvent.Nuevo -> emitEffect(PlanificadosEffect.NavegarANuevo)
            PlanificadosEvent.Volver -> emitEffect(PlanificadosEffect.NavegarAtras)
            is PlanificadosEvent.RegistrarPago -> registrarPago(evento.planificado)
            is PlanificadosEvent.Quitar -> quitar(evento.planificado)
        }
    }

    private fun emitEffect(efecto: PlanificadosEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** Se llama cada vez que se abre la pantalla (por ejemplo al volver de crear uno). */
    private fun cargar() {
        viewModelScope.launch { recargar() }
    }

    /**
     * Un toque crea la anotación y deja el planificado listo para el siguiente periodo.
     * No hace nada si todavía no toca o si ya hay otro en proceso.
     */
    private fun registrarPago(planificado: RegistroPlanificado) {
        val estado = _uiState.value
        if (estado.procesandoId != null) return
        if (!planificado.sePuedeMarcar(Formato.hoy())) return

        viewModelScope.launch {
            _uiState.update { it.copy(procesandoId = planificado.id, errorAccion = null, avisoAccion = null) }
            planificadoRepository.registrarPago(planificado)
                .onSuccess { registro ->
                    if (registro == null) {
                        // Otro toque u otro celular ya marcó este periodo.
                        _uiState.update { it.copy(avisoAccion = R.string.planificados_ya_estaba_anotado) }
                    } else {
                        _effect.emit(PlanificadosEffect.PagoAnotado(planificado.tipo))
                    }
                    recargar()
                }
                .onFailure { e -> _uiState.update { it.copy(errorAccion = e.comoErrorApp()) } }
            _uiState.update { it.copy(procesandoId = null) }
        }
    }

    /** Lo quita de la lista (queda CANCELADO). La pantalla ya pidió confirmación. */
    private fun quitar(planificado: RegistroPlanificado) {
        if (_uiState.value.procesandoId != null) return
        viewModelScope.launch {
            _uiState.update { it.copy(procesandoId = planificado.id, errorAccion = null, avisoAccion = null) }
            planificadoRepository.quitar(planificado.id)
                .onSuccess { recargar() }
                .onFailure { e -> _uiState.update { it.copy(errorAccion = e.comoErrorApp()) } }
            _uiState.update { it.copy(procesandoId = null) }
        }
    }

    /** Trae categorías y planificados. Si ya hay datos, se actualizan sin mostrar la carga otra vez. */
    private suspend fun recargar() {
        _uiState.update { it.copy(cargando = it.planificados.isEmpty(), error = null) }

        val categorias = categoriaRepository.listarTodas().getOrElse { e ->
            mostrarError(e)
            return
        }
        planificadoRepository.listar()
            .onSuccess { lista ->
                val categoriaPorId = categorias.associateBy { it.id }
                _uiState.update {
                    it.copy(
                        planificados = lista.map { p -> PlanificadoConCategoria(p, categoriaPorId[p.categoriaId]) },
                        cargando = false,
                    )
                }
            }
            .onFailure { e -> mostrarError(e) }
    }

    private fun mostrarError(e: Throwable) =
        _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
}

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
import org.ucb.cashin.R
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.metas.domain.usecase.MetaUseCases
import org.ucb.cashin.metas.presentation.state.DetalleMetaEffect
import org.ucb.cashin.metas.presentation.state.DetalleMetaEvent
import org.ucb.cashin.metas.presentation.state.DetalleMetaUiState
import org.ucb.cashin.metas.presentation.state.alcanzada
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.TipoAporte

/**
 * Anotar un ahorro o un retiro (el retiro no supera lo ahorrado).
 * Ver el avance de la meta con barra, monto y porcentaje.
 * Al llegar al 100 % se puede marcar como completada.
 */
class DetalleMetaViewModel(
    private val metaRepository: MetaUseCases,
    private val metaId: String,
) : ViewModel() {

    private val _uiState = MutableStateFlow(DetalleMetaUiState())
    val uiState: StateFlow<DetalleMetaUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<DetalleMetaEffect>()
    val effect: SharedFlow<DetalleMetaEffect> = _effect.asSharedFlow()

    fun emitEvent(evento: DetalleMetaEvent) {
        when (evento) {
            DetalleMetaEvent.Cargar -> cargar()
            DetalleMetaEvent.Editar -> emitEffect(DetalleMetaEffect.NavegarAEditar)
            DetalleMetaEvent.Volver -> emitEffect(DetalleMetaEffect.NavegarAtras)
            is DetalleMetaEvent.AbrirDialogo -> abrirDialogo(evento.tipo)
            DetalleMetaEvent.CerrarDialogo -> cerrarDialogo()
            is DetalleMetaEvent.CambiarMontoAporte ->
                _uiState.update { it.copy(montoAporte = evento.valor, errorMontoAporte = null, errorAporte = null) }
            is DetalleMetaEvent.CambiarNotaAporte ->
                _uiState.update { it.copy(notaAporte = evento.valor.take(MAX_NOTA)) }
            DetalleMetaEvent.GuardarAporte -> guardarAporte()
            DetalleMetaEvent.Completar -> completarMeta()
            DetalleMetaEvent.Cancelar -> cancelarMeta()
        }
    }

    private fun emitEffect(efecto: DetalleMetaEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** Carga el avance y los movimientos anotados de la meta. */
    private fun cargar() {
        viewModelScope.launch { recargar() }
    }

    private suspend fun recargar() {
        _uiState.update { it.copy(cargando = it.avance == null, error = null) }
        val avance = metaRepository.obtenerAvance(metaId).getOrElse { e ->
            _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
            return
        }
        val aportes = metaRepository.listarAportes(metaId).getOrElse { e ->
            _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
            return
        }
        _uiState.update {
            it.copy(
                avance = avance,
                aportes = aportes,
                cargando = false,
            )
        }
    }

    private fun abrirDialogo(tipo: TipoAporte) {
        if (_uiState.value.completada) return
        _uiState.update {
            it.copy(dialogoTipo = tipo, montoAporte = "", notaAporte = "", errorMontoAporte = null, errorAporte = null)
        }
    }

    private fun cerrarDialogo() {
        if (_uiState.value.guardandoAporte) return
        _uiState.update { it.copy(dialogoTipo = null) }
    }

    /**
     * Guarda el ahorro o retiro con fecha de hoy (hora de Bolivia).
     * Un retiro mayor a lo ahorrado se frena aquí.
     */
    private fun guardarAporte() {
        val estado = _uiState.value
        val tipo = estado.dialogoTipo ?: return
        val avance = estado.avance ?: return
        if (estado.guardandoAporte) return

        val monto = Formato.parsearMonto(estado.montoAporte)?.takeIf { it.signum() > 0 }
        if (monto == null) {
            _uiState.update { it.copy(errorMontoAporte = R.string.validacion_monto) }
            return
        }
        if (tipo == TipoAporte.RETIRO && monto > avance.totalAhorrado) {
            _uiState.update { it.copy(errorMontoAporte = R.string.metas_error_retiro) }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardandoAporte = true, errorAporte = null) }
            metaRepository.anotarAporte(
                NuevoAporteMeta(
                    metaId = metaId,
                    tipo = tipo,
                    monto = monto,
                    fecha = Formato.hoy(),
                    nota = estado.notaAporte.trim().ifBlank { null },
                ),
            )
                .onSuccess {
                    _uiState.update { it.copy(guardandoAporte = false, dialogoTipo = null) }
                    recargar()
                }
                .onFailure { e ->
                    _uiState.update { it.copy(guardandoAporte = false, errorAporte = e.comoErrorApp()) }
                }
        }
    }

    /**
     * "Marcar como completada": solo cuando ya llegó al objetivo.
     * La marca COMPLETADA y suma +100 XP una sola vez.
     * Si responde false, todavía no llega al objetivo (o ya no estaba activa): se avisa y se recarga.
     */
    private fun completarMeta() {
        val avance = _uiState.value.avance ?: return
        if (!avance.alcanzada || _uiState.value.cambiandoEstado) return
        viewModelScope.launch {
            _uiState.update { it.copy(cambiandoEstado = true, errorEstado = null, avisoNoLlega = false) }
            metaRepository.completar(metaId)
                .onSuccess { completada ->
                    _uiState.update {
                        it.copy(cambiandoEstado = false, recienCompletada = completada, avisoNoLlega = !completada)
                    }
                    cargar()
                }
                .onFailure { e -> _uiState.update { it.copy(cambiandoEstado = false, errorEstado = e.comoErrorApp()) } }
        }
    }

    /** Quita la meta (queda CANCELADA). La pantalla ya pidió confirmación. */
    private fun cancelarMeta() {
        if (_uiState.value.cambiandoEstado) return
        viewModelScope.launch {
            _uiState.update { it.copy(cambiandoEstado = true, errorEstado = null) }
            metaRepository.cambiarEstado(metaId, EstadoMeta.CANCELADA)
                .onSuccess {
                    _uiState.update { it.copy(cambiandoEstado = false) }
                    _effect.emit(DetalleMetaEffect.Cancelada)
                }
                .onFailure { e -> _uiState.update { it.copy(cambiandoEstado = false, errorEstado = e.comoErrorApp()) } }
        }
    }

    companion object {
        /** Largo máximo de la nota de un aporte. */
        const val MAX_NOTA = 200
    }
}

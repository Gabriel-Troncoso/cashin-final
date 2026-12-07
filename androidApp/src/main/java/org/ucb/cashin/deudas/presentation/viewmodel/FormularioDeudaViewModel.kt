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
import org.ucb.cashin.designsystem.components.mensajeRes
import org.ucb.cashin.deudas.domain.usecase.DeudaUseCases
import org.ucb.cashin.deudas.presentation.state.FormularioDeudaEffect
import org.ucb.cashin.deudas.presentation.state.FormularioDeudaEvent
import org.ucb.cashin.deudas.presentation.state.FormularioDeudaUiState
import org.ucb.cashin.model.CambiosDeuda
import org.ucb.cashin.model.NuevaDeuda
import org.ucb.cashin.model.TipoDeuda
import org.ucb.cashin.reglas.movimientosDe

/**
 * Crear o editar una deuda. Al crear, si ya hay una deuda abierta con la misma persona,
 * se ofrece sumar el préstamo a esa deuda (la pantalla lleva al detalle con "Prestar más" abierto).
 */
class FormularioDeudaViewModel(private val deudaRepository: DeudaUseCases) : ViewModel() {

    private val _uiState = MutableStateFlow(FormularioDeudaUiState())
    val uiState: StateFlow<FormularioDeudaUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<FormularioDeudaEffect>()
    val effect: SharedFlow<FormularioDeudaEffect> = _effect.asSharedFlow()

    private var iniciado = false

    fun emitEvent(evento: FormularioDeudaEvent) {
        when (evento) {
            is FormularioDeudaEvent.Iniciar -> iniciar(evento.deudaId, evento.tipo)
            is FormularioDeudaEvent.CambiarTipo ->
                _uiState.update { if (it.tieneMovimientos) it else it.copy(tipo = evento.tipo, ignorarSugerencia = false) }
            is FormularioDeudaEvent.CambiarContraparte ->
                _uiState.update { it.copy(contraparte = evento.texto.take(80), ignorarSugerencia = false) }
            is FormularioDeudaEvent.CambiarMonto -> _uiState.update { it.copy(montoTexto = evento.texto) }
            is FormularioDeudaEvent.CambiarDescripcion -> _uiState.update { it.copy(descripcion = evento.texto.take(200)) }
            is FormularioDeudaEvent.CambiarFechaInicio -> _uiState.update { it.copy(fechaInicio = evento.fecha) }
            is FormularioDeudaEvent.CambiarFechaLimite -> _uiState.update { it.copy(fechaLimite = evento.fecha) }
            is FormularioDeudaEvent.SumarA ->
                emitEffect(FormularioDeudaEffect.SumarA(evento.deudaId, _uiState.value.montoTexto))
            FormularioDeudaEvent.CrearOtra -> _uiState.update { it.copy(ignorarSugerencia = true) }
            FormularioDeudaEvent.Guardar -> guardar()
            FormularioDeudaEvent.Volver -> emitEffect(FormularioDeudaEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: FormularioDeudaEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** [deudaId] null = nueva deuda del [tipo] de la pestaña desde donde se abrió. */
    private fun iniciar(deudaId: String?, tipo: TipoDeuda) {
        if (iniciado) return
        iniciado = true
        _uiState.update { it.copy(editandoId = deudaId, tipo = tipo, cargando = deudaId != null) }
        viewModelScope.launch {
            val deudas = deudaRepository.listar().getOrDefault(emptyList())
            _uiState.update { it.copy(deudas = deudas) }
            if (deudaId == null) return@launch

            val deuda = deudaRepository.obtener(deudaId).getOrElse { e ->
                _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
                return@launch
            }
            val guardados = deudaRepository.movimientos(deudaId).getOrElse { e ->
                _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
                return@launch
            }
            val inicial = deuda.montoInicial ?: deuda.montoTotal
            val inicio = deuda.fechaInicio ?: Formato.hoy()
            _uiState.update {
                it.copy(
                    tipo = deuda.tipo,
                    contraparte = deuda.contraparte,
                    montoTexto = Formato.montoParaCampo(inicial),
                    montoOriginal = inicial,
                    descripcion = deuda.descripcion.orEmpty(),
                    fechaInicio = inicio,
                    fechaLimite = deuda.fechaLimite,
                    movimientos = movimientosDe(inicial, inicio, null, guardados.aumentos, guardados.abonos),
                    tieneMovimientos = guardados.aumentos.isNotEmpty() || guardados.abonos.isNotEmpty(),
                    cargando = false,
                )
            }
        }
    }

    private fun guardar() {
        val estado = _uiState.value
        _uiState.update { it.copy(intento = true, errorGuardar = null) }
        val monto = estado.monto
        if (!estado.valido || estado.guardando || monto == null) return
        val descripcion = estado.descripcion.trim().ifBlank { null }
        val contraparte = estado.contraparte.trim()

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            val resultado: Result<String> = if (estado.editandoId != null) {
                deudaRepository.editar(
                    estado.editandoId,
                    CambiosDeuda(estado.tipo, contraparte, descripcion, monto, estado.fechaInicio, estado.fechaLimite),
                ).map { estado.editandoId }
            } else {
                deudaRepository.crear(
                    NuevaDeuda(estado.tipo, contraparte, descripcion, monto, estado.fechaInicio, estado.fechaLimite),
                ).map { it.id }
            }
            resultado
                .onSuccess { id ->
                    _uiState.update { it.copy(guardando = false) }
                    _effect.emit(FormularioDeudaEffect.Guardada(id))
                }
                .onFailure { e ->
                    _uiState.update { it.copy(guardando = false, errorGuardar = e.comoErrorApp().mensajeRes()) }
                }
        }
    }
}

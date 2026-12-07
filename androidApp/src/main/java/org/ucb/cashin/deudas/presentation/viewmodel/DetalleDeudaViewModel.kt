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
import org.ucb.cashin.deudas.presentation.state.DetalleDeudaEffect
import org.ucb.cashin.deudas.presentation.state.DetalleDeudaEvent
import org.ucb.cashin.deudas.presentation.state.DetalleDeudaUiState
import org.ucb.cashin.deudas.presentation.state.HojaDeuda
import org.ucb.cashin.model.EstadoDeuda
import org.ucb.cashin.model.NuevoAbonoDeuda
import org.ucb.cashin.model.NuevoAumentoDeuda
import org.ucb.cashin.model.ResumenDeuda
import org.ucb.cashin.reglas.TipoMovimiento
import org.ucb.cashin.reglas.deudaContraria
import org.ucb.cashin.reglas.lineaDeTiempo
import org.ucb.cashin.reglas.movimientosDe

/**
 * Detalle de una deuda con su línea de tiempo. Se puede anotar un abono, sumar un préstamo
 * a la misma deuda y borrar solo el último movimiento. El total y el estado se recalculan.
 */
class DetalleDeudaViewModel(private val deudaRepository: DeudaUseCases) : ViewModel() {

    private val _uiState = MutableStateFlow(DetalleDeudaUiState())
    val uiState: StateFlow<DetalleDeudaUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<DetalleDeudaEffect>()
    val effect: SharedFlow<DetalleDeudaEffect> = _effect.asSharedFlow()

    private var deudaId: String = ""

    fun emitEvent(evento: DetalleDeudaEvent) {
        when (evento) {
            is DetalleDeudaEvent.Cargar -> cargar(evento.deudaId)
            DetalleDeudaEvent.Reintentar -> cargar(deudaId)
            DetalleDeudaEvent.Editar -> emitEffect(DetalleDeudaEffect.NavegarAEditar)
            DetalleDeudaEvent.Volver -> emitEffect(DetalleDeudaEffect.NavegarAtras)
            is DetalleDeudaEvent.AbrirHoja -> abrirHoja(evento.hoja, evento.monto)
            DetalleDeudaEvent.CerrarHoja -> _uiState.update { it.copy(hoja = HojaDeuda.NINGUNA, errorGuardar = null) }
            is DetalleDeudaEvent.CambiarMonto -> _uiState.update { it.copy(montoTexto = evento.texto, errorGuardar = null) }
            is DetalleDeudaEvent.CambiarFecha -> _uiState.update { it.copy(fecha = evento.fecha, errorGuardar = null) }
            is DetalleDeudaEvent.CambiarNota -> _uiState.update { it.copy(nota = evento.texto.take(200)) }
            DetalleDeudaEvent.Todo -> _uiState.update {
                it.copy(montoTexto = it.deuda?.pendiente?.toPlainString().orEmpty().replace('.', ','), errorGuardar = null)
            }
            is DetalleDeudaEvent.CambiarLimite -> _uiState.update { it.copy(cambiarLimite = evento.activo) }
            is DetalleDeudaEvent.CambiarNuevaFechaLimite -> _uiState.update { it.copy(nuevaFechaLimite = evento.fecha) }
            DetalleDeudaEvent.Guardar -> guardar()
            is DetalleDeudaEvent.PedirBorrar -> _uiState.update { it.copy(confirmarBorrar = evento.movimiento, errorGuardar = null) }
            DetalleDeudaEvent.CancelarBorrar -> _uiState.update { it.copy(confirmarBorrar = null) }
            DetalleDeudaEvent.ConfirmarBorrar -> confirmarBorrar()
            DetalleDeudaEvent.PedirEliminar -> _uiState.update { it.copy(confirmarEliminar = true) }
            DetalleDeudaEvent.CancelarEliminar -> _uiState.update { it.copy(confirmarEliminar = false) }
            DetalleDeudaEvent.ConfirmarEliminar -> confirmarEliminar()
            DetalleDeudaEvent.CerrarCelebracion -> _uiState.update { it.copy(celebrar = false) }
            DetalleDeudaEvent.LimpiarError -> _uiState.update { it.copy(errorGuardar = null) }
        }
    }

    private fun emitEffect(efecto: DetalleDeudaEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    private fun cargar(id: String) {
        deudaId = id
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = it.deuda == null, error = null, hoy = Formato.hoy()) }
            recargar().onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }

    /** Lee la deuda, sus movimientos y las demás deudas (para el aviso de la misma persona). */
    private suspend fun recargar(): Result<ResumenDeuda> {
        val deuda = deudaRepository.obtener(deudaId).getOrElse { return Result.failure(it) }
        val guardados = deudaRepository.movimientos(deudaId).getOrElse { return Result.failure(it) }
        val todas = deudaRepository.listar().getOrDefault(emptyList())
        val linea = lineaDeTiempo(
            movimientosDe(
                montoInicial = deuda.montoInicial ?: deuda.montoTotal,
                fechaInicio = deuda.fechaInicio ?: Formato.hoy(),
                notaInicio = deuda.descripcion,
                aumentos = guardados.aumentos,
                abonos = guardados.abonos,
            ),
        )
        _uiState.update {
            it.copy(deuda = deuda, linea = linea, contraria = deudaContraria(deuda, todas), cargando = false)
        }
        return Result.success(deuda)
    }

    /** Abre la hoja. [monto] llega desde "Sumar a la de Amy" en el formulario. */
    private fun abrirHoja(hoja: HojaDeuda, monto: String?) = _uiState.update {
        it.copy(
            hoja = hoja,
            montoTexto = monto.orEmpty(),
            fecha = it.hoy,
            nota = "",
            cambiarLimite = false,
            nuevaFechaLimite = it.deuda?.fechaLimite,
            errorGuardar = null,
        )
    }

    private fun guardar() {
        val estado = _uiState.value
        val deuda = estado.deuda ?: return
        val monto = estado.montoIngresado
        if (estado.guardando || monto == null || estado.validacion?.valido != true) return
        val nota = estado.nota.trim().ifBlank { null }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, errorGuardar = null) }
            val resultado = when (estado.hoja) {
                HojaDeuda.ABONO -> deudaRepository.anotarAbono(NuevoAbonoDeuda(deuda.deudaId, monto, estado.fecha, nota)).map { }
                HojaDeuda.AUMENTO -> deudaRepository.anotarAumento(NuevoAumentoDeuda(deuda.deudaId, monto, estado.fecha, nota)).map { }
                HojaDeuda.NINGUNA -> Result.success(Unit)
            }
            resultado.onFailure { e ->
                _uiState.update { it.copy(guardando = false, errorGuardar = e.comoErrorApp().mensajeRes()) }
                return@launch
            }
            // La fecha límite es aparte: si falla, el préstamo ya quedó guardado.
            if (estado.hoja == HojaDeuda.AUMENTO && estado.cambiarLimite && estado.nuevaFechaLimite != deuda.fechaLimite) {
                deudaRepository.cambiarFechaLimite(deuda.deudaId, estado.nuevaFechaLimite)
            }
            val antes = deuda.estado
            val nueva = recargar().getOrNull()
            _uiState.update {
                it.copy(
                    guardando = false,
                    hoja = HojaDeuda.NINGUNA,
                    celebrar = antes == EstadoDeuda.PENDIENTE && nueva?.estado == EstadoDeuda.PAGADA,
                )
            }
        }
    }

    /** Solo el último movimiento se puede borrar. */
    private fun confirmarBorrar() {
        val movimiento = _uiState.value.confirmarBorrar ?: return
        val id = movimiento.id ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(confirmarBorrar = null, guardando = true) }
            val resultado = if (movimiento.tipo == TipoMovimiento.ABONO) deudaRepository.borrarAbono(id) else deudaRepository.borrarAumento(id)
            resultado.onFailure { e ->
                _uiState.update { it.copy(guardando = false, errorGuardar = e.comoErrorApp().mensajeRes()) }
                return@launch
            }
            recargar()
            _uiState.update { it.copy(guardando = false) }
        }
    }

    private fun confirmarEliminar() {
        viewModelScope.launch {
            _uiState.update { it.copy(confirmarEliminar = false, guardando = true) }
            deudaRepository.eliminar(deudaId)
                .onSuccess {
                    _uiState.update { it.copy(guardando = false) }
                    _effect.emit(DetalleDeudaEffect.Eliminada)
                }
                .onFailure { e -> _uiState.update { it.copy(guardando = false, errorGuardar = e.comoErrorApp().mensajeRes()) } }
        }
    }
}

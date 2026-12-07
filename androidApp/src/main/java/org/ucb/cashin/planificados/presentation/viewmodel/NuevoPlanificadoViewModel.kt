package org.ucb.cashin.planificados.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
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
import org.ucb.cashin.model.NuevoPlanificado
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.planificados.domain.usecase.PlanificadoUseCases
import org.ucb.cashin.planificados.presentation.state.NuevoPlanificadoEffect
import org.ucb.cashin.planificados.presentation.state.NuevoPlanificadoEvent
import org.ucb.cashin.planificados.presentation.state.NuevoPlanificadoUiState

/** Anotar un pago o ingreso esperado (nombre, monto, frecuencia y próxima fecha). */
class NuevoPlanificadoViewModel(
    private val planificadoRepository: PlanificadoUseCases,
    private val categoriaRepository: CategoriaUseCases,
) : ViewModel() {

    private val _uiState = MutableStateFlow(NuevoPlanificadoUiState())
    val uiState: StateFlow<NuevoPlanificadoUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<NuevoPlanificadoEffect>()
    val effect: SharedFlow<NuevoPlanificadoEffect> = _effect.asSharedFlow()

    private var cargaDeCategorias: Job? = null

    fun emitEvent(evento: NuevoPlanificadoEvent) {
        when (evento) {
            is NuevoPlanificadoEvent.CambiarTipo -> cambiarTipo(evento.tipo)
            is NuevoPlanificadoEvent.CambiarNombre ->
                _uiState.update { it.copy(nombre = evento.valor.take(MAX_NOMBRE), errorNombre = null, error = null) }
            is NuevoPlanificadoEvent.CambiarMonto ->
                _uiState.update { it.copy(monto = evento.valor, errorMonto = null, error = null) }
            is NuevoPlanificadoEvent.ElegirCategoria ->
                _uiState.update { it.copy(categoriaId = evento.categoria.id, errorCategoria = null, error = null) }
            NuevoPlanificadoEvent.ReintentarCategorias -> cargarCategorias()
            is NuevoPlanificadoEvent.CambiarMedioPago ->
                _uiState.update { it.copy(medioPago = evento.medioPago, errorMedioPago = null, error = null) }
            is NuevoPlanificadoEvent.CambiarFrecuencia ->
                _uiState.update { it.copy(frecuencia = evento.frecuencia, errorFrecuencia = null, error = null) }
            is NuevoPlanificadoEvent.CambiarFecha ->
                _uiState.update { it.copy(proximaFecha = evento.fecha, errorFecha = null, error = null) }
            NuevoPlanificadoEvent.Guardar -> guardar()
            NuevoPlanificadoEvent.Volver -> viewModelScope.launch { _effect.emit(NuevoPlanificadoEffect.NavegarAtras) }
        }
    }

    /** Categorías activas del tipo elegido (las archivadas no se ofrecen). Sin tipo no hay nada que cargar. */
    private fun cargarCategorias() {
        val tipo = _uiState.value.tipo ?: return
        cargaDeCategorias?.cancel()
        cargaDeCategorias = viewModelScope.launch {
            _uiState.update { it.copy(cargandoCategorias = true, errorCategorias = null) }
            categoriaRepository.listar(tipo)
                .onSuccess { lista -> _uiState.update { it.copy(categorias = lista, cargandoCategorias = false) } }
                .onFailure { e -> _uiState.update { it.copy(cargandoCategorias = false, errorCategorias = e.comoErrorApp()) } }
        }
    }

    /** Al cambiar de tipo, la categoría elegida ya no sirve y se cargan las del nuevo tipo. */
    private fun cambiarTipo(tipo: TipoRegistro) {
        if (tipo == _uiState.value.tipo) return
        _uiState.update {
            it.copy(
                tipo = tipo,
                errorTipo = null,
                categorias = emptyList(),
                categoriaId = null,
                errorCategoria = null,
                error = null,
            )
        }
        cargarCategorias()
    }

    /**
     * Todo es obligatorio: tipo, nombre, monto mayor a 0, categoría, medio de pago,
     * frecuencia y una fecha desde hoy en adelante. Si falta algo, se marca todo a la vez.
     */
    private fun guardar() {
        val estado = _uiState.value
        if (estado.guardando) return

        val tipo = estado.tipo
        val nombre = estado.nombre.trim()
        val monto = Formato.parsearMonto(estado.monto)?.takeIf { it.signum() > 0 }
        val categoriaId = estado.categoriaId
        val medioPago = estado.medioPago
        val frecuencia = estado.frecuencia
        val fecha = estado.proximaFecha
        val fechaPasada = fecha != null && fecha.isBefore(Formato.hoy())

        if (tipo == null || nombre.isEmpty() || monto == null || categoriaId == null ||
            medioPago == null || frecuencia == null || fecha == null || fechaPasada
        ) {
            _uiState.update {
                it.copy(
                    errorTipo = if (tipo == null) R.string.validacion_tipo else null,
                    errorNombre = if (nombre.isEmpty()) R.string.planificados_error_nombre else null,
                    errorMonto = if (monto == null) R.string.validacion_monto else null,
                    // Sin tipo no se muestran categorías: basta con el error del tipo.
                    errorCategoria = if (tipo != null && categoriaId == null) R.string.validacion_categoria else null,
                    errorMedioPago = if (medioPago == null) R.string.validacion_medio_pago else null,
                    errorFrecuencia = if (frecuencia == null) R.string.validacion_frecuencia else null,
                    errorFecha = when {
                        fecha == null -> R.string.validacion_fecha
                        fechaPasada -> R.string.planificados_error_fecha_pasada
                        else -> null
                    },
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }
            planificadoRepository.crear(
                NuevoPlanificado(
                    categoriaId = categoriaId,
                    tipo = tipo,
                    nombre = nombre,
                    monto = monto,
                    medioPago = medioPago,
                    frecuencia = frecuencia,
                    proximaFecha = fecha,
                ),
            )
                .onSuccess {
                    _uiState.update { it.copy(guardando = false) }
                    _effect.emit(NuevoPlanificadoEffect.Guardado)
                }
                .onFailure { e -> _uiState.update { it.copy(guardando = false, error = e.comoErrorApp()) } }
        }
    }

    companion object {
        /** Largo máximo del nombre de un pago o ingreso esperado. */
        const val MAX_NOMBRE = 60
    }
}

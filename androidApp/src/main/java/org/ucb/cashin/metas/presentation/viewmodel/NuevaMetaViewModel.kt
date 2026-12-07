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
import org.ucb.cashin.metas.presentation.state.NuevaMetaEffect
import org.ucb.cashin.metas.presentation.state.NuevaMetaEvent
import org.ucb.cashin.metas.presentation.state.NuevaMetaUiState
import org.ucb.cashin.model.NuevaMeta
import java.math.BigDecimal
import java.time.LocalDate

/**
 * Crear una meta de ahorro.
 * Con un [metaId], el mismo formulario sirve para editarla.
 * Obligatorios: nombre, monto objetivo y descripción. Opcional: fecha límite.
 */
class NuevaMetaViewModel(
    private val metaRepository: MetaUseCases,
    private val metaId: String? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        NuevaMetaUiState(esEdicion = metaId != null, cargandoMeta = metaId != null),
    )
    val uiState: StateFlow<NuevaMetaUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<NuevaMetaEffect>()
    val effect: SharedFlow<NuevaMetaEffect> = _effect.asSharedFlow()

    /** En edición: la fecha límite que ya tenía (se puede mantener aunque ya haya pasado). */
    private var fechaOriginal: LocalDate? = null

    init {
        if (metaId != null) cargarMeta()
    }

    fun emitEvent(evento: NuevaMetaEvent) {
        when (evento) {
            NuevaMetaEvent.Cargar -> cargarMeta()
            is NuevaMetaEvent.CambiarNombre ->
                _uiState.update { it.copy(nombre = evento.valor.take(MAX_NOMBRE), errorNombre = null, error = null) }
            is NuevaMetaEvent.CambiarMonto ->
                _uiState.update { it.copy(montoObjetivo = evento.valor, errorMonto = null, error = null) }
            is NuevaMetaEvent.CambiarFecha ->
                _uiState.update { it.copy(fechaLimite = evento.fecha, errorFecha = null, error = null) }
            is NuevaMetaEvent.CambiarDescripcion ->
                _uiState.update { it.copy(descripcion = evento.valor.take(MAX_DESCRIPCION), errorDescripcion = null, error = null) }
            NuevaMetaEvent.Guardar -> guardar()
            NuevaMetaEvent.Volver -> viewModelScope.launch { _effect.emit(NuevaMetaEffect.NavegarAtras) }
        }
    }

    /** Edición: trae la meta y llena el formulario con sus datos. */
    private fun cargarMeta() {
        val id = metaId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoMeta = true, errorMeta = null) }
            metaRepository.obtener(id)
                .onSuccess { meta ->
                    fechaOriginal = meta.fechaLimite
                    _uiState.update {
                        it.copy(
                            cargandoMeta = false,
                            nombre = meta.nombre,
                            montoObjetivo = montoParaEditar(meta.montoObjetivo),
                            fechaLimite = meta.fechaLimite,
                            descripcion = meta.descripcion.orEmpty(),
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(cargandoMeta = false, errorMeta = e.comoErrorApp()) } }
        }
    }

    /**
     * Revisa todo a la vez y marca cada campo que falta.
     * La fecha es opcional; si se elige una nueva, tiene que ser después de hoy.
     */
    private fun guardar() {
        val estado = _uiState.value
        if (estado.guardando || estado.cargandoMeta) return

        val nombre = estado.nombre.trim()
        val monto = Formato.parsearMonto(estado.montoObjetivo)?.takeIf { it.signum() > 0 }
        val descripcion = estado.descripcion.trim()
        val fecha = estado.fechaLimite
        val fechaInvalida = fecha != null && fecha != fechaOriginal && !fecha.isAfter(Formato.hoy())

        if (nombre.isEmpty() || monto == null || descripcion.isEmpty() || fechaInvalida) {
            _uiState.update {
                it.copy(
                    errorNombre = if (nombre.isEmpty()) R.string.metas_error_nombre else null,
                    errorMonto = if (monto == null) R.string.validacion_monto else null,
                    errorDescripcion = if (descripcion.isEmpty()) R.string.metas_error_descripcion else null,
                    errorFecha = if (fechaInvalida) R.string.metas_error_fecha else null,
                )
            }
            return
        }

        val datos = NuevaMeta(
            nombre = nombre,
            descripcion = descripcion,
            montoObjetivo = monto,
            fechaLimite = fecha,
        )

        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true, error = null) }
            val resultado = if (metaId == null) metaRepository.crear(datos) else metaRepository.actualizar(metaId, datos)
            resultado
                .onSuccess { meta ->
                    _uiState.update { it.copy(guardando = false) }
                    _effect.emit(NuevaMetaEffect.Guardada(meta.id))
                }
                .onFailure { e -> _uiState.update { it.copy(guardando = false, error = e.comoErrorApp()) } }
        }
    }

    /** 2500.00 → "2500": el monto como se escribe en el campo, con coma como en el resto de la app. */
    private fun montoParaEditar(monto: BigDecimal): String =
        monto.stripTrailingZeros().toPlainString().replace('.', ',')

    companion object {
        /** Largo máximo del nombre y de la descripción de una meta. */
        const val MAX_NOMBRE = 60
        const val MAX_DESCRIPCION = 200
    }
}

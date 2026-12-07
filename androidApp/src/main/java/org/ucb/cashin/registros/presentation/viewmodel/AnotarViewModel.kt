package org.ucb.cashin.registros.presentation.viewmodel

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
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.MedioPago
import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.RecompensaAnotar
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.calcularRecompensa
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.recordatorio.domain.usecase.ActividadRecordatorioUseCases
import org.ucb.cashin.registros.domain.usecase.RegistroUseCases
import org.ucb.cashin.registros.presentation.state.AnotarEffect
import org.ucb.cashin.registros.presentation.state.AnotarEvent
import org.ucb.cashin.registros.presentation.state.AnotarUiState
import java.math.BigDecimal

/**
 * Anotar un gasto o un ingreso en pocos segundos.
 * Con un [registroId], el mismo formulario sirve para corregir o borrar esa anotación.
 */
class AnotarViewModel(
    private val registroRepository: RegistroUseCases,
    private val categoriaRepository: CategoriaUseCases,
    private val perfilRepository: PerfilUseCases,
    private val registroId: String? = null,
    /** Recordatorio diario: se le avisa que hoy ya se anotó (para no recordar de más). */
    private val recordatorio: ActividadRecordatorioUseCases? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(
        AnotarUiState(esEdicion = registroId != null, cargandoRegistro = registroId != null),
    )
    val uiState: StateFlow<AnotarUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<AnotarEffect>()
    val effect: SharedFlow<AnotarEffect> = _effect.asSharedFlow()

    private var cargaDeCategorias: Job? = null

    /** En modo edición: la anotación tal como estaba antes de cambiarla. */
    private var original: Registro? = null

    init {
        if (registroId != null) cargarRegistro() else cargarCategorias()
    }

    fun emitEvent(evento: AnotarEvent) {
        when (evento) {
            is AnotarEvent.CambiarTipo -> onTipoCambio(evento.tipo)
            is AnotarEvent.CambiarMonto -> onMontoCambio(evento.valor)
            is AnotarEvent.ElegirCategoria -> onCategoriaElegida(evento.categoria)
            is AnotarEvent.CambiarMedioPago -> onMedioPagoCambio(evento.medioPago)
            is AnotarEvent.CambiarNota -> onNotaCambio(evento.valor)
            AnotarEvent.Guardar -> guardar()
            AnotarEvent.Eliminar -> eliminar()
            AnotarEvent.ReintentarCategorias -> cargarCategorias()
            AnotarEvent.ReintentarRegistro -> cargarRegistro()
            AnotarEvent.Volver -> emitEffect(AnotarEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: AnotarEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** Modo edición: trae la anotación y llena el formulario con sus datos. */
    private fun cargarRegistro() {
        val id = registroId ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(cargandoRegistro = true, errorRegistro = null) }
            registroRepository.obtener(id)
                .onSuccess { registro ->
                    original = registro
                    _uiState.update {
                        it.copy(
                            cargandoRegistro = false,
                            tipo = registro.tipo,
                            monto = montoParaEditar(registro.monto),
                            categoriaId = registro.categoriaId,
                            medioPago = registro.medioPago,
                            nota = registro.nota.orEmpty(),
                        )
                    }
                    cargarCategorias()
                }
                .onFailure { e -> _uiState.update { it.copy(cargandoRegistro = false, errorRegistro = e.comoErrorApp()) } }
        }
    }

    /** Trae las categorías del tipo elegido. Si el usuario cambia de tipo, se olvida la carga anterior. */
    private fun cargarCategorias() {
        val tipo = _uiState.value.tipo
        cargaDeCategorias?.cancel()
        cargaDeCategorias = viewModelScope.launch {
            _uiState.update { it.copy(cargandoCategorias = true, errorCategorias = null) }
            categoriaRepository.listar(tipo)
                .onSuccess { lista -> _uiState.update { it.copy(categorias = lista, cargandoCategorias = false) } }
                .onFailure { e -> _uiState.update { it.copy(cargandoCategorias = false, errorCategorias = e.comoErrorApp()) } }
        }
    }

    /**
     * Al pasar de Gasto a Ingreso (o al revés) el formulario vuelve a quedar vacío:
     * lo que se escribió para un gasto no tiene por qué servir para un ingreso.
     */
    private fun onTipoCambio(tipo: TipoRegistro) {
        if (tipo == _uiState.value.tipo) return
        _uiState.update {
            it.copy(
                tipo = tipo,
                monto = "",
                categorias = emptyList(),
                categoriaId = null,
                medioPago = null,
                nota = "",
                errorMonto = null,
                errorCategoria = null,
                errorMedioPago = null,
                error = null,
            )
        }
        cargarCategorias()
    }

    private fun onMontoCambio(valor: String) =
        _uiState.update { it.copy(monto = valor, errorMonto = null, error = null) }

    private fun onCategoriaElegida(categoria: Categoria) =
        _uiState.update { it.copy(categoriaId = categoria.id, errorCategoria = null, error = null) }

    private fun onMedioPagoCambio(medioPago: MedioPago) =
        _uiState.update { it.copy(medioPago = medioPago, errorMedioPago = null, error = null) }

    /** La nota no puede pasar de 200 caracteres. */
    private fun onNotaCambio(valor: String) =
        _uiState.update { it.copy(nota = valor.take(MAX_NOTA)) }

    /**
     * Revisa el formulario y, si está bien, guarda la anotación nueva o los cambios.
     * Son obligatorios: monto mayor a 0, categoría y medio de pago. Si falta algo,
     * se marcan todos los campos que faltan a la vez (no uno por uno).
     */
    private fun guardar() {
        val estado = _uiState.value
        if (estado.cargando || estado.eliminando) return

        val monto = Formato.parsearMonto(estado.monto)?.takeIf { it.signum() > 0 }
        val categoriaId = estado.categoriaId
        val medioPago = estado.medioPago
        if (monto == null || categoriaId == null || medioPago == null) {
            _uiState.update {
                it.copy(
                    errorMonto = if (monto == null) R.string.validacion_monto else null,
                    errorCategoria = if (categoriaId == null) R.string.validacion_categoria else null,
                    errorMedioPago = if (medioPago == null) R.string.validacion_medio_pago else null,
                )
            }
            return
        }

        val anterior = original
        if (estado.esEdicion && anterior == null) return

        val datos = NuevoRegistro(
            categoriaId = categoriaId,
            tipo = estado.tipo,
            monto = monto,
            medioPago = medioPago,
            nota = estado.nota.trim().ifBlank { null },
        )

        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            // El perfil de antes permite saber cuánto XP y racha dio esta anotación.
            val perfilAntes = if (anterior == null) perfilRepository.obtener().getOrNull() else null
            val resultado = if (anterior == null) {
                registroRepository.crear(datos)
            } else {
                // Al corregir se mantiene la fecha original: la anotación no se mueve a "ahora".
                registroRepository.actualizar(
                    id = anterior.id,
                    cambios = datos.copy(fechaHora = anterior.fechaHora, planificadoId = anterior.planificadoId),
                )
            }
            resultado
                .onSuccess { _ ->
                    val recompensa = if (anterior == null) recompensaDeEstaAnotacion(perfilAntes, estado.tipo) else null
                    if (anterior == null) recordatorio?.let { it.conocer(Formato.hoy(), recompensa?.racha ?: it.racha()) }
                    limpiarFormulario()
                    _effect.emit(AnotarEffect.Guardado(recompensa))
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }

    /** Modo edición: borra la anotación (la pantalla ya pidió confirmación). */
    private fun eliminar() {
        val id = registroId ?: return
        if (_uiState.value.eliminando || _uiState.value.cargando) return
        viewModelScope.launch {
            _uiState.update { it.copy(eliminando = true, error = null) }
            registroRepository.eliminar(id)
                .onSuccess { _ ->
                    _uiState.update { it.copy(eliminando = false) }
                    _effect.emit(AnotarEffect.Eliminado)
                }
                .onFailure { e -> _uiState.update { it.copy(eliminando = false, error = e.comoErrorApp()) } }
        }
    }

    /**
     * Deja el formulario vacío para la siguiente anotación, manteniendo el tipo y sus categorías.
     * El medio de pago también vuelve a vacío: en cada anotación se elige de nuevo.
     */
    private fun limpiarFormulario() =
        _uiState.update {
            AnotarUiState(
                esEdicion = it.esEdicion,
                tipo = it.tipo,
                categorias = it.categorias,
                cargandoCategorias = it.cargandoCategorias,
                errorCategorias = it.errorCategorias,
            )
        }

    private suspend fun recompensaDeEstaAnotacion(antes: Perfil?, tipo: TipoRegistro): RecompensaAnotar =
        calcularRecompensa(
            antes = antes,
            despues = perfilRepository.obtener().getOrNull(),
            hoy = Formato.hoy(),
            tipo = tipo,
            ganoXp = ganoXpConEsteRegistro(),
        )

    /** Solo las 5 primeras anotaciones del día dan XP. */
    private suspend fun ganoXpConEsteRegistro(): Boolean =
        registroRepository.contarCreadosHoy()
            .map { cantidad -> cantidad <= MAX_REGISTROS_CON_XP }
            .getOrDefault(false)

    /** 20.50 → "20,5": el monto como se escribe en el campo, con coma como en el resto de la app. */
    private fun montoParaEditar(monto: BigDecimal): String =
        monto.stripTrailingZeros().toPlainString().replace('.', ',')

    companion object {
        const val MAX_NOTA = 200
        private const val MAX_REGISTROS_CON_XP = 5
    }
}

package org.ucb.cashin.registros.presentation.viewmodel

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
import org.ucb.cashin.categorias.domain.usecase.CategoriaUseCases
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.registros.domain.usecase.RegistroUseCases
import org.ucb.cashin.registros.presentation.state.ClaveMovimientos
import org.ucb.cashin.registros.presentation.state.DiaHistorial
import org.ucb.cashin.registros.presentation.state.FiltroPeriodo
import org.ucb.cashin.registros.presentation.state.FiltroTipo
import org.ucb.cashin.registros.presentation.state.HistorialEffect
import org.ucb.cashin.registros.presentation.state.HistorialEvent
import org.ucb.cashin.registros.presentation.state.HistorialUiState
import org.ucb.cashin.registros.presentation.state.RangoFechas
import org.ucb.cashin.registros.presentation.state.RegistroConCategoria
import org.ucb.cashin.registros.presentation.state.ResumenFiltro
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

/** Junta cada anotación con su categoría. Si la categoría no aparece, queda vacía. */
fun unirConCategorias(registros: List<Registro>, categorias: List<Categoria>): List<RegistroConCategoria> {
    val categoriaPorId = categorias.associateBy { it.id }
    return registros.map { RegistroConCategoria(it, categoriaPorId[it.categoriaId]) }
}

/**
 * Anotaciones de la más reciente a la más antigua, agrupadas por día.
 * Filtros por tipo, categoría y fechas (hoy, esta semana, un mes o un rango personalizado).
 * Los filtros se aplican sobre lo que ya se cargó, sin volver a leer Firestore.
 */
class HistorialViewModel(
    private val registroRepository: RegistroUseCases,
    private val categoriaRepository: CategoriaUseCases,
) : ViewModel() {

    private val _uiState = MutableStateFlow(HistorialUiState())
    val uiState: StateFlow<HistorialUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<HistorialEffect>()
    val effect: SharedFlow<HistorialEffect> = _effect.asSharedFlow()

    /** Todas las anotaciones del usuario, sin filtrar. */
    private var todas: List<RegistroConCategoria> = emptyList()

    fun emitEvent(evento: HistorialEvent) {
        when (evento) {
            HistorialEvent.Cargar -> cargar()
            is HistorialEvent.CambiarFiltro -> onFiltroCambio(evento.filtro)
            is HistorialEvent.CambiarCategoria -> onCategoriaCambio(evento.categoriaId)
            is HistorialEvent.CambiarPeriodo -> onPeriodoCambio(evento.periodo)
            is HistorialEvent.CambiarMes -> onMesCambio(evento.mes)
            is HistorialEvent.CambiarRango -> onRangoCambio(evento.desde, evento.hasta)
            is HistorialEvent.FiltrarDesdeReporte -> filtrarDesdeReporte(evento.tipo, evento.mes, evento.categoriaId)
            is HistorialEvent.AbrirRegistro -> emitEffect(HistorialEffect.NavegarARegistro(evento.registroId))
            HistorialEvent.Anotar -> emitEffect(HistorialEffect.NavegarAAnotar)
            HistorialEvent.Volver -> emitEffect(HistorialEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: HistorialEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /**
     * Carga el historial. Se pide cada vez que se abre la pantalla, así siempre
     * muestra lo último. Si ya hay datos, se actualizan sin mostrar la carga otra vez.
     * Los filtros elegidos se mantienen.
     */
    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = !it.hayAnotaciones, error = null) }

            // Se piden todas, incluso las archivadas, para que el historial siga completo.
            val categorias = categoriaRepository.listarTodas().getOrElse { e ->
                mostrarError(e)
                return@launch
            }
            val registros = registroRepository.listar().getOrElse { e ->
                mostrarError(e)
                return@launch
            }

            todas = unirConCategorias(registros, categorias)
            val meses = todas.map { mesDe(it) }.distinct()

            _uiState.update {
                it.copy(
                    mesesDisponibles = meses,
                    // Se mantiene el mes elegido; si ya no tiene anotaciones, se muestra el más reciente.
                    mes = it.mes?.takeIf { mes -> mes in meses } ?: meses.firstOrNull(),
                    movimientos = todas
                        .groupingBy { a -> ClaveMovimientos(a.registro.tipo, mesDe(a), a.registro.categoriaId) }
                        .eachCount(),
                    hayAnotaciones = todas.isNotEmpty(),
                    cargando = false,
                )
            }
            aplicarFiltros()
        }
    }

    private fun onFiltroCambio(filtro: FiltroTipo) {
        _uiState.update { it.copy(filtro = filtro) }
        aplicarFiltros()
    }

    /** Null = todas las categorías. */
    private fun onCategoriaCambio(categoriaId: String?) {
        _uiState.update { it.copy(categoriaId = categoriaId) }
        aplicarFiltros()
    }

    /** Hoy o esta semana. El mes y el rango personalizado tienen su propia función. */
    private fun onPeriodoCambio(periodo: FiltroPeriodo) {
        _uiState.update { it.copy(periodo = periodo) }
        aplicarFiltros()
    }

    private fun onMesCambio(mes: YearMonth) {
        _uiState.update { it.copy(periodo = FiltroPeriodo.MES, mes = mes) }
        aplicarFiltros()
    }

    /**
     * Desde Reportes: "Ver movimientos" de una categoría en un mes. Deja puestos el tipo, el mes
     * y la categoría para que la lista muestre justo eso.
     */
    private fun filtrarDesdeReporte(tipo: TipoRegistro, mes: YearMonth, categoriaId: String) {
        _uiState.update {
            it.copy(
                filtro = if (tipo == TipoRegistro.GASTO) FiltroTipo.GASTOS else FiltroTipo.INGRESOS,
                periodo = FiltroPeriodo.MES,
                mes = mes,
                categoriaId = categoriaId,
            )
        }
        aplicarFiltros()
    }

    /** Fechas elegidas en el calendario. Si vienen al revés, se ordenan. */
    private fun onRangoCambio(desde: LocalDate, hasta: LocalDate) {
        val rango = if (desde.isAfter(hasta)) RangoFechas(hasta, desde) else RangoFechas(desde, hasta)
        _uiState.update { it.copy(periodo = FiltroPeriodo.PERSONALIZADO, rango = rango) }
        aplicarFiltros()
    }

    /**
     * Arma los días con las anotaciones que cumplen todos los filtros.
     * También recalcula las categorías que se pueden elegir según el tipo.
     */
    private fun aplicarFiltros() {
        _uiState.update { estado ->
            val delTipo = todas.filter { cumpleTipo(it, estado.filtro) }

            val categorias = delTipo
                .mapNotNull { it.categoria }
                .distinctBy { it.id }
                .sortedBy { it.nombre.lowercase() }

            // Si la categoría elegida no tiene anotaciones del tipo actual, se vuelve a "todas".
            val categoriaId = estado.categoriaId?.takeIf { id -> categorias.any { it.id == id } }
            val hoy = Formato.hoy()

            val visibles = delTipo.filter { anotacion ->
                (categoriaId == null || anotacion.registro.categoriaId == categoriaId) &&
                        cumplePeriodo(Formato.fechaDe(anotacion.registro.fechaHora), estado, hoy)
            }

            estado.copy(
                dias = agruparPorDia(visibles),
                categoriasDisponibles = categorias,
                categoriaId = categoriaId,
                resumenFiltro = resumenDe(estado, categoriaId, delTipo, visibles, categorias),
            )
        }
    }

    /** El resumen solo tiene sentido con un tipo, una categoría y un mes elegidos. */
    private fun resumenDe(
        estado: HistorialUiState,
        categoriaId: String?,
        delTipo: List<RegistroConCategoria>,
        visibles: List<RegistroConCategoria>,
        categorias: List<Categoria>,
    ): ResumenFiltro? {
        val mes = estado.mes
        if (categoriaId == null || mes == null || estado.periodo != FiltroPeriodo.MES || estado.filtro == FiltroTipo.TODO) return null
        val anterior = mes.minusMonths(1)
        return ResumenFiltro(
            nombre = categorias.firstOrNull { it.id == categoriaId }?.nombre.orEmpty(),
            mes = mes,
            total = visibles.fold(BigDecimal.ZERO) { suma, a -> suma + a.registro.monto },
            cantidad = visibles.size,
            anterior = delTipo
                .filter { it.registro.categoriaId == categoriaId && mesDe(it) == anterior }
                .fold(BigDecimal.ZERO) { suma, a -> suma + a.registro.monto },
            esGasto = estado.filtro == FiltroTipo.GASTOS,
        )
    }

    private fun cumpleTipo(anotacion: RegistroConCategoria, filtro: FiltroTipo): Boolean = when (filtro) {
        FiltroTipo.TODO -> true
        FiltroTipo.GASTOS -> anotacion.registro.tipo == TipoRegistro.GASTO
        FiltroTipo.INGRESOS -> anotacion.registro.tipo == TipoRegistro.INGRESO
    }

    /** Todas las fechas se comparan en hora de Bolivia. */
    private fun cumplePeriodo(fecha: LocalDate, estado: HistorialUiState, hoy: LocalDate): Boolean =
        when (estado.periodo) {
            FiltroPeriodo.HOY -> fecha == hoy
            FiltroPeriodo.SEMANA -> RangoFechas.semanaDe(hoy).contiene(fecha)
            FiltroPeriodo.MES -> YearMonth.from(fecha) == estado.mes
            FiltroPeriodo.PERSONALIZADO -> estado.rango?.contiene(fecha) ?: true
        }

    /** Mes de la anotación en hora de Bolivia. */
    private fun mesDe(anotacion: RegistroConCategoria): YearMonth =
        YearMonth.from(Formato.fechaDe(anotacion.registro.fechaHora))

    private fun mostrarError(e: Throwable) =
        _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }

    /** Agrupa por día en hora de Bolivia. Como la lista ya viene ordenada, los días también. */
    private fun agruparPorDia(anotaciones: List<RegistroConCategoria>): List<DiaHistorial> =
        anotaciones
            .groupBy { Formato.fechaDe(it.registro.fechaHora) }
            .map { (fecha, delDia) -> DiaHistorial(fecha, delDia) }
}

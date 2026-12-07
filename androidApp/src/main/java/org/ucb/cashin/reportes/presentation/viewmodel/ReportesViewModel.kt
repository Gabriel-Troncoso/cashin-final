package org.ucb.cashin.reportes.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.categorias.domain.usecase.CategoriaUseCases
import org.ucb.cashin.planificados.domain.usecase.PlanificadoUseCases
import org.ucb.cashin.reportes.domain.usecase.ReporteUseCases
import org.ucb.cashin.inicio.domain.usecase.ResumenUseCases
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.IngresoCategoriaMes
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.reglas.DesgloseGastos
import org.ucb.cashin.reglas.desglosarGastos
import org.ucb.cashin.reportes.presentation.state.ReportesEffect
import org.ucb.cashin.reportes.presentation.state.ReportesEvent
import org.ucb.cashin.reportes.presentation.state.ReportesUiState
import org.ucb.cashin.reportes.presentation.state.VistaReporte
import org.ucb.cashin.reglas.dividirGastoDelMes
import org.ucb.cashin.reglas.fraseGastos
import org.ucb.cashin.reglas.fraseIngresos
import org.ucb.cashin.reglas.fraseMeses
import org.ucb.cashin.reglas.reportePorCategoria
import org.ucb.cashin.reglas.ultimosMeses
import org.ucb.cashin.core.util.Formato
import java.time.YearMonth

/**
 * Gastos e ingresos por categoría, comparación con el mes anterior y los últimos 6 meses.
 * Los datos de todos los meses se leen una vez; cambiar de mes o de vista solo recalcula.
 */
class ReportesViewModel(
    private val resumenRepository: ResumenUseCases,
    private val reporteRepository: ReporteUseCases,
    private val planificadoRepository: PlanificadoUseCases,
    private val categoriaRepository: CategoriaUseCases,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReportesUiState())
    val uiState: StateFlow<ReportesUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<ReportesEffect>()
    val effect: SharedFlow<ReportesEffect> = _effect.asSharedFlow()

    private var gastoPorCategoria: List<GastoCategoriaMes> = emptyList()
    private var ingresoPorCategoria: List<IngresoCategoriaMes> = emptyList()
    private var historial: List<TotalesMes> = emptyList()
    private var desglose: DesgloseGastos? = null
    private var importancias: Map<String, Int> = emptyMap()

    fun emitEvent(evento: ReportesEvent) {
        when (evento) {
            ReportesEvent.Cargar -> cargar()
            is ReportesEvent.CambiarVista -> onVistaCambio(evento.vista)
            ReportesEvent.MesAnterior -> moverMes(-1)
            ReportesEvent.MesSiguiente -> moverMes(1)
            is ReportesEvent.TocarCategoria -> onCategoriaTocada(evento.categoriaId)
            is ReportesEvent.VerMovimientos ->
                emitEffect(ReportesEffect.MostrarMovimientos(evento.tipo, evento.mes, evento.categoriaId))
            ReportesEvent.Anotar -> emitEffect(ReportesEffect.NavegarAAnotar)
        }
    }

    private fun emitEffect(efecto: ReportesEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /** Se pide cada vez que se abre la pestaña. Si ya hay datos, se actualizan sin mostrar la carga. */
    private fun cargar() {
        viewModelScope.launch {
            val yaHabia = _uiState.value.gastos != null
            _uiState.update { it.copy(cargando = !yaHabia, error = null) }

            val gastos = async { resumenRepository.gastoPorCategoria() }
            val ingresos = async { reporteRepository.ingresoPorCategoria() }
            val meses = async { resumenRepository.historialMensual() }
            val planificados = async { planificadoRepository.listar() }
            val categorias = async { categoriaRepository.listarConArchivadas(TipoRegistro.GASTO) }

            gastoPorCategoria = gastos.await().getOrElse { return@launch mostrarError(it) }
            ingresoPorCategoria = ingresos.await().getOrElse { return@launch mostrarError(it) }
            historial = meses.await().getOrElse { return@launch mostrarError(it) }

            // Lo de pagos fijos es un extra: si falla, se muestra todo lo demás.
            importancias = categorias.await().getOrNull()?.associate { it.id to it.importancia }.orEmpty()
            desglose = planificados.await().getOrNull()?.let { lista ->
                desglosarGastos(lista, gastoPorCategoria, importancias, Formato.hoy())
            }

            val hoy = YearMonth.from(Formato.hoy())
            val primero = historial.minOfOrNull { YearMonth.from(it.mes) } ?: hoy
            _uiState.update {
                it.copy(
                    mesActual = hoy,
                    primerMes = minOf(primero, hoy),
                    mes = it.mes.coerceIn(minOf(primero, hoy), hoy),
                    cargando = false,
                )
            }
            recalcular()
        }
    }

    private fun onVistaCambio(vista: VistaReporte) {
        _uiState.update { it.copy(vista = vista, seleccionadaId = null) }
    }

    /** Tocar una porción o una fila la elige; tocarla otra vez la suelta. */
    private fun onCategoriaTocada(categoriaId: String) {
        _uiState.update { it.copy(seleccionadaId = if (it.seleccionadaId == categoriaId) null else categoriaId) }
    }

    private fun moverMes(pasos: Long) {
        _uiState.update {
            val nuevo = it.mes.plusMonths(pasos)
            if (nuevo < it.primerMes || nuevo > it.mesActual) it else it.copy(mes = nuevo, seleccionadaId = null)
        }
        recalcular()
    }

    /** Arma los tres reportes del mes elegido con lo que ya se cargó. */
    private fun recalcular() {
        _uiState.update { estado ->
            val gastos = reportePorCategoria(gastoPorCategoria, estado.mes)
            val ingresos = reportePorCategoria(ingresoPorCategoria, estado.mes)
            val serie = ultimosMeses(historial, estado.mes)
            val sobrante = serie.lastOrNull()?.takeIf { it.mes == estado.mes }?.sobrante
            estado.copy(
                gastos = gastos,
                ingresos = ingresos,
                meses = serie,
                division = desglose?.let { dividirGastoDelMes(gastos, it, importancias) }
                    ?.takeIf { gastos.total.signum() > 0 },
                fraseGastos = fraseGastos(gastos),
                fraseIngresos = fraseIngresos(ingresos, sobrante),
                fraseMeses = fraseMeses(serie),
            )
        }
    }

    private fun mostrarError(e: Throwable) =
        _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
}

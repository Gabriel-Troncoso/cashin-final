package org.ucb.cashin.registros.presentation.state

import org.ucb.cashin.model.TipoRegistro
import java.time.LocalDate
import java.time.YearMonth

/** Acciones que la pantalla Historial envía al ViewModel. */
sealed interface HistorialEvent {
    data object Cargar : HistorialEvent
    data class CambiarFiltro(val filtro: FiltroTipo) : HistorialEvent
    /** Null = todas las categorías. */
    data class CambiarCategoria(val categoriaId: String?) : HistorialEvent
    /** Hoy o esta semana. El mes y el rango personalizado tienen su propio evento. */
    data class CambiarPeriodo(val periodo: FiltroPeriodo) : HistorialEvent
    data class CambiarMes(val mes: YearMonth) : HistorialEvent
    data class CambiarRango(val desde: LocalDate, val hasta: LocalDate) : HistorialEvent
    /** Desde Reportes: "Ver movimientos" de una categoría en un mes. */
    data class FiltrarDesdeReporte(val tipo: TipoRegistro, val mes: YearMonth, val categoriaId: String) : HistorialEvent
    data class AbrirRegistro(val registroId: String) : HistorialEvent
    data object Anotar : HistorialEvent
    data object Volver : HistorialEvent
}

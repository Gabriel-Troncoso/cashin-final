package org.ucb.cashin.reportes.presentation.state

import org.ucb.cashin.model.TipoRegistro
import java.time.YearMonth

/** Acciones que la pestaña Reportes envía al ViewModel. */
sealed interface ReportesEvent {
    data object Cargar : ReportesEvent
    data class CambiarVista(val vista: VistaReporte) : ReportesEvent
    data object MesAnterior : ReportesEvent
    data object MesSiguiente : ReportesEvent
    /** Tocar una porción o una fila la elige; tocarla otra vez la suelta. */
    data class TocarCategoria(val categoriaId: String) : ReportesEvent
    data class VerMovimientos(val tipo: TipoRegistro, val mes: YearMonth, val categoriaId: String) : ReportesEvent
    data object Anotar : ReportesEvent
}

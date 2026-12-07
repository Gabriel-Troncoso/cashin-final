package org.ucb.cashin.reportes.presentation.state

import org.ucb.cashin.model.TipoRegistro
import java.time.YearMonth

/** Lo que Reportes hace una sola vez: ir a los movimientos filtrados o a Anotar. */
sealed interface ReportesEffect {
    data class MostrarMovimientos(val tipo: TipoRegistro, val mes: YearMonth, val categoriaId: String) : ReportesEffect
    data object NavegarAAnotar : ReportesEffect
}

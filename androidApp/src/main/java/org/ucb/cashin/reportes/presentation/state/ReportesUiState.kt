package org.ucb.cashin.reportes.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.reglas.DivisionGastoMes
import org.ucb.cashin.reglas.FraseReporte
import org.ucb.cashin.reglas.MesResumen
import org.ucb.cashin.reglas.ReporteCategorias
import java.time.YearMonth

/** Las tres vistas de la pestaña Reportes. */
enum class VistaReporte { GASTOS, INGRESOS, MESES }

/** Todo lo que la pestaña Reportes necesita para dibujarse. */
data class ReportesUiState(
    val vista: VistaReporte = VistaReporte.GASTOS,
    val mes: YearMonth = YearMonth.from(Formato.hoy()),
    /** No se puede pasar de este mes (no hay reportes del futuro). */
    val mesActual: YearMonth = YearMonth.from(Formato.hoy()),
    /** Primer mes con anotaciones: no se puede ir más atrás. */
    val primerMes: YearMonth = YearMonth.from(Formato.hoy()),
    val gastos: ReporteCategorias? = null,
    val ingresos: ReporteCategorias? = null,
    val meses: List<MesResumen> = emptyList(),
    /** Null si no se pudo leer lo de pagos fijos: la tarjeta simplemente no se muestra. */
    val division: DivisionGastoMes? = null,
    val fraseGastos: FraseReporte? = null,
    val fraseIngresos: FraseReporte? = null,
    val fraseMeses: FraseReporte? = null,
    /** Categoría tocada en la dona (Gastos o Ingresos). Null = ninguna. */
    val seleccionadaId: String? = null,
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
) {
    val puedeRetroceder: Boolean get() = mes > primerMes
    val puedeAvanzar: Boolean get() = mes < mesActual

    /** El reporte de la vista elegida (null en Meses). */
    val reporteVisible: ReporteCategorias?
        get() = when (vista) {
            VistaReporte.GASTOS -> gastos
            VistaReporte.INGRESOS -> ingresos
            VistaReporte.MESES -> null
        }

    val tipoVisible: TipoRegistro get() = if (vista == VistaReporte.INGRESOS) TipoRegistro.INGRESO else TipoRegistro.GASTO
}

package org.ucb.cashin.prediccion

import org.ucb.cashin.model.TotalesMes
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

/** Un mes de la historia del usuario y su total (gastos o ingresos). */
data class PuntoMensual(
    val mes: YearMonth,
    val valor: Double,
)

/** Máximo de meses completos que se toman del historial. */
const val MAX_MESES_SERIE = 12

/**
 * Convierte las filas de `v_totales_mes` en una serie de totales históricos.
 *
 * - Usa solo **meses completos**: el mes actual queda fuera porque todavía no terminó.
 * - Rellena con 0 los meses sin anotaciones entre el primer mes con datos y el mes anterior al actual
 *   (un mes sin anotar también es información).
 * - Devuelve como máximo los últimos [MAX_MESES_SERIE] meses, del más antiguo al más reciente.
 *
 * [campo] elige qué se mide: `{ it.totalGastos }` o `{ it.totalIngresos }`.
 */
fun construirSerie(
    totales: List<TotalesMes>,
    hoy: LocalDate,
    campo: (TotalesMes) -> BigDecimal,
): List<PuntoMensual> {
    val mesActual = YearMonth.from(hoy)

    val porMes: Map<YearMonth, Double> = totales
        .filter { YearMonth.from(it.mes) < mesActual }
        .groupBy { YearMonth.from(it.mes) }
        .mapValues { (_, filas) -> filas.sumOf { campo(it).toDouble() } }

    if (porMes.isEmpty()) return emptyList()

    val primero = porMes.keys.min()
    val ultimo = mesActual.minusMonths(1)

    return generateSequence(primero) { it.plusMonths(1) }
        .takeWhile { it <= ultimo }
        .map { mes -> PuntoMensual(mes, porMes[mes] ?: 0.0) }
        .toList()
        .takeLast(MAX_MESES_SERIE)
}
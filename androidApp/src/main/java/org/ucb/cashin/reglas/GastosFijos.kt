package org.ucb.cashin.reglas

import org.ucb.cashin.model.EstadoPlanificado
import org.ucb.cashin.model.Frecuencia
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.RegistroPlanificado
import org.ucb.cashin.model.TipoRegistro
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.LocalDate
import java.time.YearMonth

/** Gasto de costumbre de una categoría, separado en pagos fijos y lo variable. */
data class DesgloseCategoria(
    val categoriaId: String,
    val fijo: BigDecimal,
    val variable: BigDecimal,
)

/** Montos mensuales: lo comprometido en pagos fijos y lo variable. */
data class DesgloseGastos(
    val porCategoria: List<DesgloseCategoria>,
) {
    val fijoMensual: BigDecimal get() = porCategoria.fold(CERO) { suma, c -> suma + c.fijo }
    val variableMensual: BigDecimal get() = porCategoria.fold(CERO) { suma, c -> suma + c.variable }
    val comprometidoMensual: BigDecimal get() = fijoMensual + variableMensual
}

private val CERO: BigDecimal = BigDecimal.ZERO.setScale(2)
private val DOCE = BigDecimal.valueOf(12)

/**
 * Cuánto cuesta por mes un pago planificado. Null si no es un compromiso mensual:
 * un ingreso, un pago único o uno pausado o cancelado.
 */
fun RegistroPlanificado.montoMensual(): BigDecimal? {
    if (tipo != TipoRegistro.GASTO || estado != EstadoPlanificado.ACTIVO) return null
    val vecesPorAnio = when (frecuencia) {
        Frecuencia.UNICA -> return null
        Frecuencia.SEMANAL -> 52L
        Frecuencia.QUINCENAL -> 26L // la app avanza cada 2 semanas
        Frecuencia.MENSUAL -> 12L
        Frecuencia.ANUAL -> 1L
    }
    return (monto * BigDecimal.valueOf(vecesPorAnio)).divide(DOCE, 2, RoundingMode.HALF_UP)
}

/**
 * Separa el gasto de costumbre en fijo y variable, por categoría.
 *
 * - Fijo: la suma mensual de sus planificados activos, aunque aún no estén en el historial.
 * - Variable: máx(0, promedio histórico de la categoría − fijo). Así, un alquiler anotado a mano
 *   que luego se volvió planificado no se cuenta dos veces.
 */
fun desglosarGastos(
    planificados: List<RegistroPlanificado>,
    gastoPorCategoria: List<GastoCategoriaMes>,
    hoy: LocalDate,
): DesgloseGastos {
    val fijos: Map<String, BigDecimal> = planificados
        .mapNotNull { p -> p.montoMensual()?.let { p.categoriaId to it } }
        .groupBy({ it.first }, { it.second })
        .mapValues { (_, montos) -> montos.fold(CERO) { suma, monto -> suma + monto } }
    val promedios: Map<String, BigDecimal> = promediosPorCategoria(gastoPorCategoria, hoy)
        .associate { it.categoriaId to BigDecimal.valueOf(it.promedio).setScale(2, RoundingMode.HALF_UP) }

    val categorias = (fijos.keys + promedios.keys).map { id ->
        val fijo = fijos[id] ?: CERO
        val variable = ((promedios[id] ?: CERO) - fijo).max(CERO)
        DesgloseCategoria(id, fijo, variable)
    }
    return DesgloseGastos(categorias)
}

/** Para el promedio se miran como máximo los últimos 3 meses completos. */
internal const val MESES_PROMEDIO_CATEGORIA = 3

/** Gasto promedio mensual de una categoría en los últimos meses completos. */
internal data class PromedioCategoria(val categoriaId: String, val promedio: Double)

/**
 * Promedio mensual de cada categoría en los últimos [MESES_PROMEDIO_CATEGORIA] meses completos
 * (sin el actual). Se divide entre los meses de esa ventana desde el primer mes con datos,
 * así un mes sin gastos en la categoría cuenta como 0. Sin meses completos → lista vacía.
 */
internal fun promediosPorCategoria(
    gastoPorCategoria: List<GastoCategoriaMes>,
    hoy: LocalDate,
): List<PromedioCategoria> {
    val mesActual = YearMonth.from(hoy)
    val completos = gastoPorCategoria.filter { YearMonth.from(it.mes) < mesActual }
    if (completos.isEmpty()) return emptyList()

    val primerMes = completos.minOf { YearMonth.from(it.mes) }
    val inicioVentana = maxOf(primerMes, mesActual.minusMonths(MESES_PROMEDIO_CATEGORIA.toLong()))
    val mesesVentana = generateSequence(inicioVentana) { it.plusMonths(1) }.takeWhile { it < mesActual }.count()

    return completos
        .filter { YearMonth.from(it.mes) >= inicioVentana }
        .groupBy { it.categoriaId }
        .map { (categoriaId, filas) -> PromedioCategoria(categoriaId, filas.sumOf { it.total.toDouble() } / mesesVentana) }
}

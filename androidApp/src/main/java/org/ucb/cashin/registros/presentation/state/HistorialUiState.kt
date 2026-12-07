package org.ucb.cashin.registros.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.TipoRegistro
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

/** Una anotación junto con su categoría, lista para mostrarse. */
data class RegistroConCategoria(
    val registro: Registro,
    val categoria: Categoria?,
)

/** Las anotaciones de un mismo día. */
data class DiaHistorial(
    val fecha: LocalDate,
    val registros: List<RegistroConCategoria>,
) {
    /** Ingresos menos gastos de ese día, contando solo lo que se está mostrando. */
    val total: BigDecimal
        get() = registros.fold(BigDecimal.ZERO) { suma, anotacion ->
            if (anotacion.registro.tipo == TipoRegistro.INGRESO) suma + anotacion.registro.monto
            else suma - anotacion.registro.monto
        }
}

/**
 * Resumen arriba de la lista cuando se filtra una categoría en un mes (por ejemplo, al llegar desde
 * Reportes): "Alimentación en noviembre · Bs 640,00 · 14 movimientos · ▲ 18 % vs. octubre".
 */
data class ResumenFiltro(
    val nombre: String,
    val mes: YearMonth,
    val total: BigDecimal,
    val cantidad: Int,
    /** Lo de la misma categoría el mes anterior (0 si no hubo). */
    val anterior: BigDecimal,
    /** En gastos, subir es malo; en ingresos, es bueno. */
    val esGasto: Boolean,
) {
    /** % entero de cambio frente al mes anterior, sin signo. Null si el mes anterior no hubo nada. */
    val cambioPorcentaje: Int?
        get() = if (anterior.signum() == 0) null
        else (total - anterior).abs().multiply(BigDecimal(100)).divide(anterior, 0, RoundingMode.HALF_UP).toInt()
}

/** Qué tipo de anotaciones muestra el historial. */
enum class FiltroTipo { TODO, GASTOS, INGRESOS }

/** Qué fechas muestra el historial. */
enum class FiltroPeriodo { HOY, SEMANA, MES, PERSONALIZADO }

/** Rango de fechas elegido en el calendario, con ambos extremos incluidos. */
data class RangoFechas(
    val desde: LocalDate,
    val hasta: LocalDate,
) {
    fun contiene(fecha: LocalDate): Boolean = !fecha.isBefore(desde) && !fecha.isAfter(hasta)

    companion object {
        /** Semana de lunes a domingo que contiene a [fecha]. */
        fun semanaDe(fecha: LocalDate): RangoFechas {
            val lunes = fecha.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
            return RangoFechas(desde = lunes, hasta = lunes.plusDays(6))
        }
    }
}

/** Para contar las anotaciones de una categoría en un mes ("Ver 14 movimientos" en Reportes). */
data class ClaveMovimientos(
    val tipo: TipoRegistro,
    val mes: YearMonth,
    val categoriaId: String,
)

/** Todo lo que la pantalla Historial necesita para dibujarse. */
data class HistorialUiState(
    val dias: List<DiaHistorial> = emptyList(),
    val filtro: FiltroTipo = FiltroTipo.TODO,
    val periodo: FiltroPeriodo = FiltroPeriodo.MES,
    /** Mes que se está viendo cuando el periodo es MES. Null solo mientras no hay ninguna anotación. */
    val mes: YearMonth? = null,
    /** Meses que tienen al menos una anotación, del más reciente al más antiguo. */
    val mesesDisponibles: List<YearMonth> = emptyList(),
    /** Fechas elegidas en el calendario cuando el periodo es PERSONALIZADO. */
    val rango: RangoFechas? = null,
    /** Categoría elegida. Null = todas. */
    val categoriaId: String? = null,
    /** Categorías que tienen anotaciones del tipo elegido, ordenadas por nombre. */
    val categoriasDisponibles: List<Categoria> = emptyList(),
    /** Solo con una categoría y un mes elegidos; si no, null y arriba va Cashi. */
    val resumenFiltro: ResumenFiltro? = null,
    /** Cuántas anotaciones hay de cada categoría en cada mes, sin filtros. */
    val movimientos: Map<ClaveMovimientos, Int> = emptyMap(),
    /** False si el usuario todavía no anotó nada (distinto de "el filtro no encontró nada"). */
    val hayAnotaciones: Boolean = false,
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
) {
    /** Cuántas anotaciones tiene una categoría en un mes. */
    fun cantidadDe(tipo: TipoRegistro, mes: YearMonth, categoriaId: String): Int =
        movimientos[ClaveMovimientos(tipo, mes, categoriaId)] ?: 0
}

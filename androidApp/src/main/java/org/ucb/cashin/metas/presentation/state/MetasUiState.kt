package org.ucb.cashin.metas.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.AvanceMeta
import java.math.BigDecimal
import java.math.RoundingMode

/** Todo lo que la pestaña Metas necesita para dibujarse. */
data class MetasUiState(
    /** Metas ACTIVAS (las alcanzadas que aún no se marcaron como completadas también van aquí). */
    val activas: List<AvanceMeta> = emptyList(),
    /** Metas marcadas como COMPLETADAS, en su sección plegable. */
    val completadas: List<AvanceMeta> = emptyList(),
    /** Si la sección "Completadas" está abierta. */
    val verCompletadas: Boolean = false,
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
) {
    val sinMetas: Boolean get() = activas.isEmpty() && completadas.isEmpty()
}

/** Si lo ahorrado ya llegó al objetivo. */
val AvanceMeta.alcanzada: Boolean
    get() = totalAhorrado >= montoObjetivo

/** Lo que falta para el objetivo (nunca negativo). */
val AvanceMeta.faltante: BigDecimal
    get() = (montoObjetivo - totalAhorrado).max(BigDecimal.ZERO)

/** Porcentaje entero de avance, de 0 a 100 (se calcula con BigDecimal, sin Float). */
val AvanceMeta.porcentaje: Int
    get() {
        if (montoObjetivo.signum() <= 0) return 0
        return totalAhorrado
            .multiply(BigDecimal(100))
            .divide(montoObjetivo, 0, RoundingMode.DOWN)
            .toInt()
            .coerceIn(0, 100)
    }

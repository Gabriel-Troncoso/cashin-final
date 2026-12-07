package org.ucb.cashin.inicio.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.AvanceMeta
import java.math.BigDecimal

/** Todo lo que la pantalla de Inicio necesita para dibujarse. */
data class InicioUiState(
    val nombre: String = "",
    val mensajeCashi: String? = null,
    val totalGastos: BigDecimal = BigDecimal.ZERO,
    val totalIngresos: BigDecimal = BigDecimal.ZERO,
    val racha: Int = 0,
    val anotoHoy: Boolean = false,
    val nivel: Int = 1,
    val xp: Int = 0,
    /** La meta que se muestra en Inicio; null si no tiene ninguna activa. */
    val metaPrincipal: AvanceMeta? = null,
    /** Si se pudieron leer las metas: sin esto no se invita a crear la primera por error. */
    val metasDisponibles: Boolean = false,
    /** Ya completó alguna: entonces no es su "primera meta". */
    val tieneMetasCompletadas: Boolean = false,
    /** Nivel al que se acaba de subir (celebración); null si no subió. */
    val subioANivel: Int? = null,
    /** XP ganados desde la última vez que se vio Inicio, para la celebración. */
    val xpGanado: Int? = null,
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
) {
    /** Ingresos menos gastos del mes. Es solo una diferencia de anotaciones, no un saldo. */
    val diferencia: BigDecimal get() = totalIngresos - totalGastos

    /** Hoy todavía no anotó y tiene una racha que puede perder. */
    val rachaEnRiesgo: Boolean get() = !anotoHoy && racha > 0
}

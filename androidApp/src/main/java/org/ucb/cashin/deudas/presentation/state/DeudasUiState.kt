package org.ucb.cashin.deudas.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.EstadoDeuda
import org.ucb.cashin.model.ResumenDeuda
import org.ucb.cashin.model.TipoDeuda
import org.ucb.cashin.reglas.totalPendiente
import java.math.BigDecimal
import java.time.LocalDate

/** Todo lo que la lista de deudas necesita para dibujarse. */
data class DeudasUiState(
    val deudas: List<ResumenDeuda> = emptyList(),
    val tipo: TipoDeuda = TipoDeuda.DEBO,
    val mostrarPagadas: Boolean = false,
    val hoy: LocalDate = Formato.hoy(),
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
) {
    val totalDebo: BigDecimal get() = totalPendiente(deudas, TipoDeuda.DEBO)
    val totalMeDeben: BigDecimal get() = totalPendiente(deudas, TipoDeuda.ME_DEBEN)

    /** Pendientes del tipo elegido: primero las vencidas y las que vencen antes; las sin fecha al final. */
    val pendientes: List<ResumenDeuda>
        get() = deudas
            .filter { it.tipo == tipo && it.estado == EstadoDeuda.PENDIENTE }
            .sortedWith(compareBy<ResumenDeuda> { it.fechaLimite ?: LocalDate.MAX }.thenByDescending { it.pendiente })

    /** Pagadas del tipo elegido, la más reciente primero. */
    val pagadas: List<ResumenDeuda>
        get() = deudas
            .filter { it.tipo == tipo && it.estado == EstadoDeuda.PAGADA }
            .sortedByDescending { it.fechaCancelacion ?: LocalDate.MIN }
}

package org.ucb.cashin.deudas.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.EstadoDeuda
import org.ucb.cashin.model.ResumenDeuda
import org.ucb.cashin.reglas.MovimientoDeuda
import org.ucb.cashin.reglas.PasoDeuda
import org.ucb.cashin.reglas.ValidacionMovimiento
import org.ucb.cashin.reglas.ultimoBorrable
import org.ucb.cashin.reglas.validarAbono
import org.ucb.cashin.reglas.validarAumento
import java.math.BigDecimal
import java.time.LocalDate

/** Qué hoja de abajo está abierta. */
enum class HojaDeuda { NINGUNA, ABONO, AUMENTO }

/** Todo lo que el detalle de una deuda necesita para dibujarse. */
data class DetalleDeudaUiState(
    val deuda: ResumenDeuda? = null,
    /** Del más antiguo al más nuevo, con el saldo después de cada uno. */
    val linea: List<PasoDeuda> = emptyList(),
    /** Deuda pendiente con la misma persona en el otro sentido ("También le debes Bs 20 a Amy"). */
    val contraria: ResumenDeuda? = null,
    val hoy: LocalDate = Formato.hoy(),
    val cargando: Boolean = true,
    val error: ErrorApp? = null,

    // Hoja abierta (abono o aumento)
    val hoja: HojaDeuda = HojaDeuda.NINGUNA,
    val montoTexto: String = "",
    val fecha: LocalDate = Formato.hoy(),
    val nota: String = "",
    val cambiarLimite: Boolean = false,
    val nuevaFechaLimite: LocalDate? = null,
    val guardando: Boolean = false,
    /** Error de Firebase o de conexión al guardar o borrar. */
    @StringRes val errorGuardar: Int? = null,

    val confirmarBorrar: MovimientoDeuda? = null,
    val confirmarEliminar: Boolean = false,
    /** Se acaba de pagar todo: se muestra la celebración. */
    val celebrar: Boolean = false,
) {
    val pagada: Boolean get() = deuda?.estado == EstadoDeuda.PAGADA
    val borrable: MovimientoDeuda? get() = ultimoBorrable(linea)
    val movimientos: List<MovimientoDeuda> get() = linea.map { it.movimiento }
    val montoIngresado: BigDecimal? get() = Formato.parsearMonto(montoTexto, original = deuda?.pendiente)

    /** Revisión en vivo de lo que se está escribiendo en la hoja (null si todavía no escribió nada). */
    val validacion: ValidacionMovimiento?
        get() {
            val d = deuda ?: return null
            if (montoTexto.isBlank()) return null
            val inicio = d.fechaInicio ?: return null
            return when (hoja) {
                HojaDeuda.ABONO -> validarAbono(movimientos, montoIngresado, fecha, inicio, hoy)
                HojaDeuda.AUMENTO -> validarAumento(montoIngresado, fecha, inicio, hoy)
                HojaDeuda.NINGUNA -> null
            }
        }
}

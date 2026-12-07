package org.ucb.cashin.deudas.presentation.state

import org.ucb.cashin.reglas.MovimientoDeuda
import java.time.LocalDate

/** Acciones que el detalle de una deuda envía al ViewModel. */
sealed interface DetalleDeudaEvent {
    data class Cargar(val deudaId: String) : DetalleDeudaEvent
    data object Reintentar : DetalleDeudaEvent
    data object Editar : DetalleDeudaEvent
    data object Volver : DetalleDeudaEvent

    /** Abre la hoja. [monto] llega desde "Sumar a la de Amy" en el formulario. */
    data class AbrirHoja(val hoja: HojaDeuda, val monto: String? = null) : DetalleDeudaEvent
    data object CerrarHoja : DetalleDeudaEvent
    data class CambiarMonto(val texto: String) : DetalleDeudaEvent
    data class CambiarFecha(val fecha: LocalDate) : DetalleDeudaEvent
    data class CambiarNota(val texto: String) : DetalleDeudaEvent
    /** "Todo · Bs 70": llena lo que falta. */
    data object Todo : DetalleDeudaEvent
    data class CambiarLimite(val activo: Boolean) : DetalleDeudaEvent
    data class CambiarNuevaFechaLimite(val fecha: LocalDate?) : DetalleDeudaEvent
    data object Guardar : DetalleDeudaEvent

    data class PedirBorrar(val movimiento: MovimientoDeuda) : DetalleDeudaEvent
    data object CancelarBorrar : DetalleDeudaEvent
    data object ConfirmarBorrar : DetalleDeudaEvent
    data object PedirEliminar : DetalleDeudaEvent
    data object CancelarEliminar : DetalleDeudaEvent
    data object ConfirmarEliminar : DetalleDeudaEvent

    data object CerrarCelebracion : DetalleDeudaEvent
    data object LimpiarError : DetalleDeudaEvent
}

package org.ucb.cashin.planificados.presentation.state

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.Frecuencia
import org.ucb.cashin.model.MedioPago
import org.ucb.cashin.model.TipoRegistro
import java.time.LocalDate

/** Acciones que el formulario de un pago o ingreso esperado envía al ViewModel. */
sealed interface NuevoPlanificadoEvent {
    data class CambiarTipo(val tipo: TipoRegistro) : NuevoPlanificadoEvent
    data class CambiarNombre(val valor: String) : NuevoPlanificadoEvent
    data class CambiarMonto(val valor: String) : NuevoPlanificadoEvent
    data class ElegirCategoria(val categoria: Categoria) : NuevoPlanificadoEvent
    data object ReintentarCategorias : NuevoPlanificadoEvent
    data class CambiarMedioPago(val medioPago: MedioPago) : NuevoPlanificadoEvent
    data class CambiarFrecuencia(val frecuencia: Frecuencia) : NuevoPlanificadoEvent
    data class CambiarFecha(val fecha: LocalDate) : NuevoPlanificadoEvent
    data object Guardar : NuevoPlanificadoEvent
    data object Volver : NuevoPlanificadoEvent
}

package org.ucb.cashin.deudas.presentation.state

import org.ucb.cashin.model.TipoDeuda
import java.time.LocalDate

/** Acciones que el formulario de una deuda envía al ViewModel. */
sealed interface FormularioDeudaEvent {
    /** [deudaId] null = nueva deuda del [tipo] de la pestaña desde donde se abrió. */
    data class Iniciar(val deudaId: String?, val tipo: TipoDeuda) : FormularioDeudaEvent
    data class CambiarTipo(val tipo: TipoDeuda) : FormularioDeudaEvent
    data class CambiarContraparte(val texto: String) : FormularioDeudaEvent
    data class CambiarMonto(val texto: String) : FormularioDeudaEvent
    data class CambiarDescripcion(val texto: String) : FormularioDeudaEvent
    data class CambiarFechaInicio(val fecha: LocalDate) : FormularioDeudaEvent
    data class CambiarFechaLimite(val fecha: LocalDate?) : FormularioDeudaEvent
    /** "Sumar a la de Amy": lleva al detalle de esa deuda con "Prestar más" abierto. */
    data class SumarA(val deudaId: String) : FormularioDeudaEvent
    data object CrearOtra : FormularioDeudaEvent
    data object Guardar : FormularioDeudaEvent
    data object Volver : FormularioDeudaEvent
}

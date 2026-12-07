package org.ucb.cashin.registros.presentation.state

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.MedioPago
import org.ucb.cashin.model.TipoRegistro

/** Acciones que la pantalla Anotar envía al ViewModel. */
sealed interface AnotarEvent {
    data class CambiarTipo(val tipo: TipoRegistro) : AnotarEvent
    data class CambiarMonto(val valor: String) : AnotarEvent
    data class ElegirCategoria(val categoria: Categoria) : AnotarEvent
    data class CambiarMedioPago(val medioPago: MedioPago) : AnotarEvent
    data class CambiarNota(val valor: String) : AnotarEvent
    data object Guardar : AnotarEvent
    /** Solo en modo edición; la pantalla ya pidió confirmación. */
    data object Eliminar : AnotarEvent
    data object ReintentarCategorias : AnotarEvent
    data object ReintentarRegistro : AnotarEvent
    data object Volver : AnotarEvent
}

package org.ucb.cashin.metas.presentation.state

import java.time.LocalDate

/** Acciones que el formulario de una meta envía al ViewModel. */
sealed interface NuevaMetaEvent {
    /** Edición: volver a traer la meta si falló. */
    data object Cargar : NuevaMetaEvent
    data class CambiarNombre(val valor: String) : NuevaMetaEvent
    data class CambiarMonto(val valor: String) : NuevaMetaEvent
    /** Null = sin fecha límite. */
    data class CambiarFecha(val fecha: LocalDate?) : NuevaMetaEvent
    data class CambiarDescripcion(val valor: String) : NuevaMetaEvent
    data object Guardar : NuevaMetaEvent
    data object Volver : NuevaMetaEvent
}

package org.ucb.cashin.desafios.presentation.state

/** Acciones que la pantalla de Desafíos envía al ViewModel. */
sealed interface DesafiosEvent {
    data object Cargar : DesafiosEvent
    /** La pantalla ya pidió confirmación. */
    data class Descartar(val desafioId: String) : DesafiosEvent
    /** La animación del primer resultado pendiente ya se vio. */
    data object ResultadoVisto : DesafiosEvent
    /** El aviso de desafíos nuevos ya se vio. */
    data object NuevosVistos : DesafiosEvent
    data object Volver : DesafiosEvent
}

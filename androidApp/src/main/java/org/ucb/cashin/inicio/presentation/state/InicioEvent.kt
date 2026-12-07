package org.ucb.cashin.inicio.presentation.state

/** Acciones que la pantalla de Inicio envía al ViewModel. */
sealed interface InicioEvent {
    data object Cargar : InicioEvent
    data class AbrirMeta(val metaId: String) : InicioEvent
    data object NuevaMeta : InicioEvent
    /** Abre Desafíos y da por visto el aviso de desafíos nuevos. */
    data object AbrirDesafios : InicioEvent
    data object AbrirRacha : InicioEvent
    /** La animación del primer desafío cerrado ya se vio. */
    data object ResultadoVisto : InicioEvent
    /** Desde la animación: "Otro reto" la cierra y abre Desafíos. */
    data object OtroReto : InicioEvent
}

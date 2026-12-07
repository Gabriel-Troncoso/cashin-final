package org.ucb.cashin.inicio.presentation.state

/** Acciones que la pantalla de Inicio envía al ViewModel. */
sealed interface InicioEvent {
    data object Cargar : InicioEvent
    data class AbrirMeta(val metaId: String) : InicioEvent
    data object NuevaMeta : InicioEvent
    data object AbrirRacha : InicioEvent
}

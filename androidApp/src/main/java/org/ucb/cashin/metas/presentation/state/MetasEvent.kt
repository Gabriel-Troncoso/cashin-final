package org.ucb.cashin.metas.presentation.state

/** Acciones que la pestaña Metas envía al ViewModel. */
sealed interface MetasEvent {
    data object Cargar : MetasEvent
    data object AlternarCompletadas : MetasEvent
    data object NuevaMeta : MetasEvent
    data class AbrirMeta(val id: String) : MetasEvent
}

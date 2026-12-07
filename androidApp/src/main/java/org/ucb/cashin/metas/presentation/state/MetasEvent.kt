package org.ucb.cashin.metas.presentation.state

sealed interface MetasEvent {
    data object Cargar : MetasEvent
    data object AlternarCompletadas : MetasEvent
    data object NuevaMeta : MetasEvent
    data class AbrirMeta(val id: String) : MetasEvent
}

sealed interface MetasEffect {
    data object NuevaMeta : MetasEffect
    data class AbrirMeta(val id: String) : MetasEffect
}

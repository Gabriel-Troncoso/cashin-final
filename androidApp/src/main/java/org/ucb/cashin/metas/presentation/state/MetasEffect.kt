package org.ucb.cashin.metas.presentation.state

/** Navegación que la pestaña Metas hace una sola vez. */
sealed interface MetasEffect {
    data object NuevaMeta : MetasEffect
    data class AbrirMeta(val id: String) : MetasEffect
}

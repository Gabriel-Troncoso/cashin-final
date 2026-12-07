package org.ucb.cashin.inicio.presentation.state

/** Navegación que la pantalla de Inicio hace una sola vez. */
sealed interface InicioEffect {
    data class NavegarAMeta(val metaId: String) : InicioEffect
    data object NavegarANuevaMeta : InicioEffect
    data object NavegarADesafios : InicioEffect
    data object NavegarARacha : InicioEffect
}

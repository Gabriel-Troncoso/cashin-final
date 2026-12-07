package org.ucb.cashin.perfil.presentation.state

import org.ucb.cashin.perfil.presentation.screen.OpcionPerfil

/** Lo que el Perfil hace una sola vez: navegar. Al cerrar sesión, CashinRaiz vuelve sola a Bienvenida. */
sealed interface PerfilEffect {
    data object NavegarAEditar : PerfilEffect
    data object NavegarARacha : PerfilEffect
    data class NavegarAOpcion(val opcion: OpcionPerfil) : PerfilEffect
}

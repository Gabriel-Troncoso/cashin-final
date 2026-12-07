package org.ucb.cashin.perfil.presentation.state

/** Lo que "Editar perfil" hace una sola vez: avisar que guardó o navegar. */
sealed interface EditarPerfilEffect {
    data object Guardado : EditarPerfilEffect
    data object NavegarACambiarContrasena : EditarPerfilEffect
    data object NavegarAtras : EditarPerfilEffect
}

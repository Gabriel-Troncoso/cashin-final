package org.ucb.cashin.perfil.presentation.state

/** Lo que "Cambiar contraseña" hace una sola vez: avisar que guardó o volver. */
sealed interface CambiarContrasenaEffect {
    data object Guardada : CambiarContrasenaEffect
    data object NavegarAtras : CambiarContrasenaEffect
}

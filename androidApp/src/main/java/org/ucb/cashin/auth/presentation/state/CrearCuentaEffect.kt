package org.ucb.cashin.auth.presentation.state

/** Lo que Crear cuenta hace una sola vez: navegar. */
sealed interface CrearCuentaEffect {
    data object NavegarALogin : CrearCuentaEffect
    data object NavegarAtras : CrearCuentaEffect
}

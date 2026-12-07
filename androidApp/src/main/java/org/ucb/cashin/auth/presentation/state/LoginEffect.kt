package org.ucb.cashin.auth.presentation.state

/** Lo que el Login hace una sola vez: navegar. Al ingresar, CashinRaiz cambia sola a la app principal. */
sealed interface LoginEffect {
    data object NavegarACrearCuenta : LoginEffect
    data object NavegarAtras : LoginEffect
}

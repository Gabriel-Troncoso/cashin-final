package org.ucb.cashin.planificados.presentation.state

/** Lo que el formulario de un pago o ingreso esperado hace una sola vez. */
sealed interface NuevoPlanificadoEffect {
    data object Guardado : NuevoPlanificadoEffect
    data object NavegarAtras : NuevoPlanificadoEffect
}

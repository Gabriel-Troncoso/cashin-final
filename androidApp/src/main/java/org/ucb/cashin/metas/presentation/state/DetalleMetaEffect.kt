package org.ucb.cashin.metas.presentation.state

/** Lo que la pantalla de una meta hace una sola vez. */
sealed interface DetalleMetaEffect {
    data object NavegarAEditar : DetalleMetaEffect
    data object NavegarAtras : DetalleMetaEffect
    /** La meta se canceló: se vuelve atrás. */
    data object Cancelada : DetalleMetaEffect
}

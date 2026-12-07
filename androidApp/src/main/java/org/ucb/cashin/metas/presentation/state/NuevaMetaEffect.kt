package org.ucb.cashin.metas.presentation.state

/** Lo que el formulario de una meta hace una sola vez. */
sealed interface NuevaMetaEffect {
    /** La meta se guardó: se avisa a quien abrió el formulario. */
    data class Guardada(val metaId: String) : NuevaMetaEffect
    data object NavegarAtras : NuevaMetaEffect
}

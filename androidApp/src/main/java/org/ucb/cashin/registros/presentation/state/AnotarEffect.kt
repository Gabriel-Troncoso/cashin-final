package org.ucb.cashin.registros.presentation.state

import org.ucb.cashin.model.RecompensaAnotar

/** Lo que Anotar hace una sola vez después de una acción. */
sealed interface AnotarEffect {
    /** [recompensa] es lo ganado con una anotación nueva; null al corregir una que ya existía. */
    data class Guardado(val recompensa: RecompensaAnotar?) : AnotarEffect
    data object Eliminado : AnotarEffect
    data object NavegarAtras : AnotarEffect
}

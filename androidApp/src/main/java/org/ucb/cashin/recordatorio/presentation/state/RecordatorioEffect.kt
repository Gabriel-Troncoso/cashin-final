package org.ucb.cashin.recordatorio.presentation.state

/** Efectos de un solo uso del recordatorio. */
sealed interface RecordatorioEffect {
    /** Se guardó y se reprogramó el aviso: la pantalla se cierra. */
    data object Guardado : RecordatorioEffect
}

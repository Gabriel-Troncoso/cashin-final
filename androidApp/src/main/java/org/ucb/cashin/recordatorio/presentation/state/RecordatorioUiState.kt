package org.ucb.cashin.recordatorio.presentation.state

import org.ucb.cashin.reglas.AjusteRecordatorio

/** Todo lo que la pantalla del recordatorio necesita para dibujarse. */
data class RecordatorioUiState(
    val ajuste: AjusteRecordatorio = AjusteRecordatorio(),
    val sinPermiso: Boolean = false,
    val ocupado: Boolean = false,
    val error: Boolean = false,
)

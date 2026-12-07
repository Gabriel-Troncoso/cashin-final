package org.ucb.cashin.racha.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.DiaRacha

data class RachaUiState(
    val racha: Int = 0,
    val rachaMaxima: Int = 0,
    val anotoHoy: Boolean = false,
    val nivel: Int = 1,
    val xp: Int = 0,
    val semana: List<DiaRacha> = emptyList(),
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
)

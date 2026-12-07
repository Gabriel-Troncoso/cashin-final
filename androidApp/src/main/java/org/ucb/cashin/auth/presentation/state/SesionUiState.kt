package org.ucb.cashin.auth.presentation.state

import org.ucb.cashin.auth.domain.model.EstadoSesion

/** Si hay sesión o no. Esta pantalla no recibe eventos: el estado cambia solo al iniciar o cerrar sesión. */
data class SesionUiState(
    val estado: EstadoSesion = EstadoSesion.CARGANDO,
)

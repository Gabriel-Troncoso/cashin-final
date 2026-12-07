package org.ucb.cashin.perfil.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.perfil.presentation.screen.AvatarCashi

/** Todo lo que "Editar perfil" necesita para dibujarse. */
data class EditarPerfilUiState(
    val perfil: Perfil? = null,
    val avatar: AvatarCashi = AvatarCashi.FELIZ,
    val nombre: String = "",
    val moneda: Moneda = Moneda.BOB,
    /** Null = no dijo qué día le pagan. */
    val diaCobro: Int? = null,
    val cargando: Boolean = true,
    val errorCarga: ErrorApp? = null,
    @StringRes val errorNombre: Int? = null,
    val guardando: Boolean = false,
    val errorGuardar: ErrorApp? = null,
)

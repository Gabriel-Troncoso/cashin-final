package org.ucb.cashin.perfil.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.EstadisticasPerfil
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.reglas.AjusteRecordatorio

/** Todo lo que la pantalla Perfil necesita para dibujarse. */
data class PerfilUiState(
    val correo: String = "",
    val perfil: Perfil? = null,
    val racha: Int = 0,
    /** Null si todavía no se pudieron contar : se muestra "—". */
    val estadisticas: EstadisticasPerfil? = null,
    val recordatorio: AjusteRecordatorio = AjusteRecordatorio(),
    val cargando: Boolean = true,
    val errorCarga: ErrorApp? = null,
    val cerrandoSesion: Boolean = false,
    val error: ErrorApp? = null,
)

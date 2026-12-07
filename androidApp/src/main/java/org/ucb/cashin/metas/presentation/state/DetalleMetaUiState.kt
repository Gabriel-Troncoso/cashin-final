package org.ucb.cashin.metas.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.TipoAporte

/** Todo lo que la pantalla de una meta necesita para dibujarse. */
data class DetalleMetaUiState(
    val avance: AvanceMeta? = null,
    /** Ahorros y retiros, del más reciente al más antiguo. */
    val aportes: List<AporteMeta> = emptyList(),
    val cargando: Boolean = true,
    val error: ErrorApp? = null,

    /** Diálogo "Anoté un ahorro / retiro": null = cerrado. */
    val dialogoTipo: TipoAporte? = null,
    val montoAporte: String = "",
    val notaAporte: String = "",
    @StringRes val errorMontoAporte: Int? = null,
    val errorAporte: ErrorApp? = null,
    val guardandoAporte: Boolean = false,
    /** Completar o cancelar la meta en curso. */
    val cambiandoEstado: Boolean = false,
    val errorEstado: ErrorApp? = null,
    /** Se acaba de completar en esta pantalla: celebra "+100 XP". */
    val recienCompletada: Boolean = false,
    /** Todavía no llega al objetivo. */
    val avisoNoLlega: Boolean = false,
) {
    /** Ya está marcada como completada: no se anotan más ahorros ni retiros. */
    val completada: Boolean
        get() = avance?.estado == EstadoMeta.COMPLETADA
}

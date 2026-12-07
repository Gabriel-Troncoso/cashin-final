package org.ucb.cashin.metas.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import java.time.LocalDate

/** Todo lo que el formulario de una meta (nueva o editada) necesita para dibujarse. */
data class NuevaMetaUiState(
    val esEdicion: Boolean = false,
    val nombre: String = "",
    val montoObjetivo: String = "",
    /** Lo único opcional: una meta puede no tener fecha límite. */
    val fechaLimite: LocalDate? = null,
    val descripcion: String = "",
    /** En edición: mientras se trae la meta, o si falló. */
    val cargandoMeta: Boolean = false,
    val errorMeta: ErrorApp? = null,
    @StringRes val errorNombre: Int? = null,
    @StringRes val errorMonto: Int? = null,
    @StringRes val errorFecha: Int? = null,
    @StringRes val errorDescripcion: Int? = null,
    val error: ErrorApp? = null,
    val guardando: Boolean = false,
) {
    /** Hay al menos un campo marcado en rojo (para el aviso junto al botón). */
    val hayErrores: Boolean
        get() = errorNombre != null || errorMonto != null || errorFecha != null || errorDescripcion != null
}

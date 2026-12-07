package org.ucb.cashin.planificados.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.RegistroPlanificado

/** Un pago o ingreso esperado junto con su categoría, listo para mostrarse. */
data class PlanificadoConCategoria(
    val planificado: RegistroPlanificado,
    val categoria: Categoria?,
)

/** Todo lo que la pantalla Pagos e ingresos esperados necesita para dibujarse. */
data class PlanificadosUiState(
    val planificados: List<PlanificadoConCategoria> = emptyList(),
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
    /** Error de "Ya lo pagué" o "Quitar" (la lista sigue visible). */
    val errorAccion: ErrorApp? = null,
    /** Aviso que no es un error de Firebase, por ejemplo "ese periodo ya estaba anotado". */
    @StringRes val avisoAccion: Int? = null,
    /**
     * Id del planificado que se está procesando. Sigue puesto hasta que la lista
     * se vuelve a cargar, así nadie puede tocar dos veces sobre datos viejos.
     */
    val procesandoId: String? = null,
)

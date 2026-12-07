package org.ucb.cashin.registros.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.MedioPago
import org.ucb.cashin.model.TipoRegistro

/** Todo lo que la pantalla Anotar (o Editar) necesita para dibujarse. */
data class AnotarUiState(
    val esEdicion: Boolean = false,
    val tipo: TipoRegistro = TipoRegistro.GASTO,
    val monto: String = "",
    val categorias: List<Categoria> = emptyList(),
    val categoriaId: String? = null,
    /** Empieza vacío a propósito: el usuario tiene que elegir el medio de pago. */
    val medioPago: MedioPago? = null,
    val nota: String = "",
    val cargandoRegistro: Boolean = false,
    val errorRegistro: ErrorApp? = null,
    val cargandoCategorias: Boolean = true,
    val errorCategorias: ErrorApp? = null,
    @StringRes val errorMonto: Int? = null,
    @StringRes val errorCategoria: Int? = null,
    @StringRes val errorMedioPago: Int? = null,
    val error: ErrorApp? = null,
    val cargando: Boolean = false,
    val eliminando: Boolean = false,
)

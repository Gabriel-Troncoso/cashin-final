package org.ucb.cashin.planificados.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.Frecuencia
import org.ucb.cashin.model.MedioPago
import org.ucb.cashin.model.TipoRegistro
import java.time.LocalDate

/**
 * Todo lo que el formulario de un pago o ingreso esperado necesita para dibujarse.
 * Tipo, medio de pago, frecuencia y fecha empiezan vacíos a propósito:
 * el usuario tiene que elegir cada uno (nada se guarda "por defecto" sin que lo vea).
 */
data class NuevoPlanificadoUiState(
    val tipo: TipoRegistro? = null,
    val nombre: String = "",
    val monto: String = "",
    val categorias: List<Categoria> = emptyList(),
    val categoriaId: String? = null,
    val medioPago: MedioPago? = null,
    val frecuencia: Frecuencia? = null,
    val proximaFecha: LocalDate? = null,
    val cargandoCategorias: Boolean = false,
    val errorCategorias: ErrorApp? = null,
    @StringRes val errorTipo: Int? = null,
    @StringRes val errorNombre: Int? = null,
    @StringRes val errorMonto: Int? = null,
    @StringRes val errorCategoria: Int? = null,
    @StringRes val errorMedioPago: Int? = null,
    @StringRes val errorFrecuencia: Int? = null,
    @StringRes val errorFecha: Int? = null,
    val error: ErrorApp? = null,
    val guardando: Boolean = false,
)

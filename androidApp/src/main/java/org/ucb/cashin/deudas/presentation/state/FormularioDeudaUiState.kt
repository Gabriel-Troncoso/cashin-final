package org.ucb.cashin.deudas.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.ResumenDeuda
import org.ucb.cashin.model.TipoDeuda
import org.ucb.cashin.reglas.MovimientoDeuda
import org.ucb.cashin.reglas.ValidacionEdicion
import org.ucb.cashin.reglas.deudaAbiertaCon
import org.ucb.cashin.reglas.montoValido
import org.ucb.cashin.reglas.validarEdicion
import java.math.BigDecimal
import java.time.LocalDate

/** Todo lo que el formulario de una deuda (nueva o editada) necesita para dibujarse. */
data class FormularioDeudaUiState(
    val editandoId: String? = null,
    val tipo: TipoDeuda = TipoDeuda.DEBO,
    val contraparte: String = "",
    val montoTexto: String = "",
    /** Al editar, el monto guardado (en Bs): si el campo no se toca, se guarda igual. */
    val montoOriginal: BigDecimal? = null,
    val descripcion: String = "",
    val fechaInicio: LocalDate = Formato.hoy(),
    val fechaLimite: LocalDate? = null,
    val hoy: LocalDate = Formato.hoy(),
    /** Al editar: aumentos y abonos que ya tiene (para revisar el monto inicial y la fecha). */
    val movimientos: List<MovimientoDeuda> = emptyList(),
    val tieneMovimientos: Boolean = false,
    /** Todas las deudas, para preguntar "¿Sumar a la de Amy?". */
    val deudas: List<ResumenDeuda> = emptyList(),
    /** Tocó "Crear otra": no se vuelve a preguntar hasta que cambie el nombre. */
    val ignorarSugerencia: Boolean = false,
    /** Los errores se muestran recién después de intentar guardar. */
    val intento: Boolean = false,
    val cargando: Boolean = false,
    val guardando: Boolean = false,
    val error: ErrorApp? = null,
    @StringRes val errorGuardar: Int? = null,
) {
    val editando: Boolean get() = editandoId != null
    val monto: BigDecimal? get() = Formato.parsearMonto(montoTexto, montoOriginal)

    /** Deuda abierta con la misma persona y del mismo tipo (solo al crear). */
    val sugerencia: ResumenDeuda?
        get() = if (editando || ignorarSugerencia) null else deudaAbiertaCon(contraparte, tipo, deudas)

    val errorNombre: Boolean get() = contraparte.isBlank()
    val errorMonto: Boolean get() = !montoValido(monto)
    val errorInicioFuturo: Boolean get() = fechaInicio.isAfter(hoy)
    val errorLimite: Boolean get() = fechaLimite != null && fechaLimite.isBefore(fechaInicio)

    /** Al editar, el monto inicial y la fecha de inicio tienen que cuadrar con los movimientos. */
    val validacionEdicion: ValidacionEdicion?
        get() = if (!editando || errorMonto) null else validarEdicion(movimientos, monto, fechaInicio, hoy)

    val valido: Boolean
        get() = !errorNombre && !errorMonto && !errorInicioFuturo && !errorLimite && validacionEdicion?.problema == null
}

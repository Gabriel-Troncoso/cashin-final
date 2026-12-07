package org.ucb.cashin.planificados.presentation.state

import org.ucb.cashin.model.TipoRegistro

/** Lo que la pantalla Pagos e ingresos esperados hace una sola vez. */
sealed interface PlanificadosEffect {
    /** Se anotó un pago o cobro: quien abrió la pantalla muestra el aviso. */
    data class PagoAnotado(val tipo: TipoRegistro) : PlanificadosEffect
    data object NavegarANuevo : PlanificadosEffect
    data object NavegarAtras : PlanificadosEffect
}

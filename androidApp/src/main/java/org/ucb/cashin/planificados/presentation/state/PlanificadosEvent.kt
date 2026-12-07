package org.ucb.cashin.planificados.presentation.state

import org.ucb.cashin.model.RegistroPlanificado

/** Acciones que la pantalla Pagos e ingresos esperados envía al ViewModel. */
sealed interface PlanificadosEvent {
    data object Cargar : PlanificadosEvent
    data object Nuevo : PlanificadosEvent
    data object Volver : PlanificadosEvent
    data class RegistrarPago(val planificado: RegistroPlanificado) : PlanificadosEvent
    /** La pantalla ya pidió confirmación. */
    data class Quitar(val planificado: RegistroPlanificado) : PlanificadosEvent
}

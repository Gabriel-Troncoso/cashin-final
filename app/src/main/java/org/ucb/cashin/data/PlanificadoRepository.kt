package org.ucb.cashin.data

import org.ucb.cashin.data.firestore.*
import org.ucb.cashin.model.AvancePlanificado
import org.ucb.cashin.model.EstadoPlanificado
import org.ucb.cashin.model.NuevoPlanificado
import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.RegistroPlanificado
import org.ucb.cashin.model.siguienteFecha

/**
 * Módulo M5 · Planificados (HU-15, HU-16): pagos e ingresos esperados, como el alquiler o el sueldo.
 * Son solo anotaciones: Cashin no paga ni cobra nada.
 */
class PlanificadoRepository(private val firestore: FirestoreDataSource) {

    /** Los que siguen vigentes, del más próximo al más lejano. Los cancelados no se muestran. */
    suspend fun listar(): Result<List<RegistroPlanificado>> = llamada {
        firestore.operar(planes) {
            lista(planes).filter { it.estado != EstadoPlanificado.CANCELADO }.sortedBy { it.proximaFecha }
        }
    }

    /** HU-15: anota un pago o ingreso esperado. */
    suspend fun crear(nuevo: NuevoPlanificado): Result<RegistroPlanificado> = llamada {
        firestore.operar(categorias) { planificar(nuevo) }
    }

    /**
     * HU-16: "Ya lo pagué / cobré". Un periodo solo se puede marcar UNA vez:
     *
     * 1. Mueve la próxima fecha (o cierra si era UNICA), pero SOLO si en Firestore
     *    la fecha sigue siendo la que el usuario vio. Si otro toque (u otro celular) ya la
     *    movió, no se cambia nada y se devuelve null: ese periodo ya estaba anotado.
     * 2. Crea la anotación en `registro` con `planificado_id`.
     * 3. Si la anotación falla, devuelve la fecha a como estaba, para no perder ese periodo.
 */
    suspend fun registrarPago(planificado: RegistroPlanificado): Result<Registro?> = llamada {
        firestore.operar(planes, registros, categorias) { pagar(planificado) }
    }

    /**
     * Quita un planificado de la lista. No se borra: queda CANCELADO para que
     * las anotaciones que ya generó sigan apuntando a él.
 */
    suspend fun quitar(id: String): Result<Unit> = llamada {
        firestore.operar(planes) {
            guardar(planes, fila(planes, id).copy(estado = EstadoPlanificado.CANCELADO))
            Unit
        }
    }
}
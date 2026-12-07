package org.ucb.cashin.desafios.data.datasource

import org.ucb.cashin.core.data.llamada
import org.ucb.cashin.core.firestore.*
import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.DesafioAsignado
import org.ucb.cashin.model.EstadoDesafio
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.ProgresoDesafio
import java.time.LocalDate

/** Desafíos semanales y mensuales: listarlos, asignarlos, descartarlos y evaluarlos en Firestore. */
class DesafioFirestoreDataSource(private val firestore: FirestoreDataSource) {

    /** Desafíos en curso (hasta 3 semanales y 1 mensual). */
    suspend fun listarActivos(): Result<List<Desafio>> = llamada {
        firestore.operar(retos) { activos() }
    }

    /** Últimos 20 desafíos terminados (cumplidos o fallidos), del más reciente al más antiguo. */
    suspend fun listarHistorial(): Result<List<Desafio>> = llamada {
        firestore.operar(retos) {
            lista(retos).filter { it.estado == EstadoDesafio.CUMPLIDO || it.estado == EstadoDesafio.FALLIDO }
                .sortedByDescending { it.creadoEn }.take(20)
        }
    }

    /** Cuánto se gastó, anotó, ahorró… en cada desafío activo (para las barras). */
    suspend fun progreso(): Result<List<ProgresoDesafio>> = llamada {
        firestore.operar(retos, registros, aportes) {
            activos().map { medir(it) }
        }
    }

    /**
     * Guarda los desafíos sorteados para el periodo en curso, con sus fechas y XP. Solo los guarda
     * si en este periodo todavía no hubo asignación, así que llamarla dos veces no duplica nada.
     * Devuelve los desafíos nuevos (vacío si ya estaban).
     */
    suspend fun asignar(periodo: PeriodoDesafio, desafios: List<DesafioAsignado>): Result<List<Desafio>> = llamada {
        firestore.operar(retos, categorias) { asignarRetos(periodo, desafios) }
    }

    /** Desafíos asignados por el sistema desde [desde] (cualquier estado): para saber si ya llegaron los del periodo. */
    suspend fun listarAutomaticosDesde(desde: LocalDate): Result<List<Desafio>> = llamada {
        firestore.operar(retos) {
            lista(retos).filter { it.automatico && it.fechaInicio >= desde }
        }
    }

    /** Descarta un desafío activo. Devuelve false si ya no estaba activo. */
    suspend fun descartar(id: String): Result<Boolean> = llamada {
        firestore.operar(retos) { descartarReto(id) }
    }

    /**
     * Cierra los desafíos que corresponda (CUMPLIDO o FALLIDO) y suma el XP de los cumplidos.
     * Devuelve solo los que cambiaron de estado. Se llama al abrir Inicio y Desafíos.
     */
    suspend fun evaluar(): Result<List<Desafio>> = llamada {
        firestore.operar(retos, registros, aportes) { evaluarRetos() }
    }
}

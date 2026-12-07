package org.ucb.cashin.data

import org.ucb.cashin.core.data.llamada
import org.ucb.cashin.metas.domain.repository.MetasConsultaRepository
import org.ucb.cashin.core.firestore.*
import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.TipoAporte
import java.time.LocalDate


/**
 * Metas. Una meta es solo información:
 * Cashin no guarda ni mueve dinero, la persona anota cuánto fue apartando.
 */
class MetaRepository(private val firestore: FirestoreDataSource) : MetasConsultaRepository {

    /**
     * Metas con su total ahorrado.
     * Las canceladas no se muestran.
 */
    override suspend fun listarAvances(): Result<List<AvanceMeta>> = llamada {
        firestore.operar(metas, aportes) {
            lista(metas).filter { it.estado != EstadoMeta.CANCELADA }.sortedBy { it.nombre }.map { avance(it) }
        }
    }

    /** El avance de una sola meta, para su pantalla de detalle. */
    suspend fun obtenerAvance(metaId: String): Result<AvanceMeta> = llamada {
        firestore.operar(metas, aportes) { avance(fila(metas, metaId)) }
    }

    /** Ahorros y retiros de una meta, del más reciente al más antiguo. */
    suspend fun listarAportes(metaId: String): Result<List<AporteMeta>> = llamada {
        firestore.operar(aportes) {
            lista(aportes).filter { it.metaId == metaId }.sortedByDescending { it.fecha }
        }
    }

    /** Ahorros (no retiros) anotados en cualquier meta desde [desde]. Los usan los desafíos de ahorro. */
    suspend fun listarAhorrosDesde(desde: LocalDate): Result<List<AporteMeta>> = llamada {
        firestore.operar(aportes) {
            lista(aportes).filter { it.tipo == TipoAporte.AHORRO && it.fecha >= desde }
        }
    }

    /** Una meta por su id, para poder editarla. */
    suspend fun obtener(metaId: String): Result<Meta> = llamada {
        firestore.operar(metas) { fila(metas, metaId) }
    }

    /** Guarda los cambios de nombre, monto objetivo, fecha límite y descripción. */
    suspend fun actualizar(metaId: String, cambios: NuevaMeta): Result<Meta> = llamada {
        firestore.operar(metas) { guardarMeta(cambios, fila(metas, metaId)) }
    }

    /** Crea una meta (nombre, monto objetivo y fecha límite opcional). */
    suspend fun crear(nueva: NuevaMeta): Result<Meta> = llamada {
        firestore.operar { guardarMeta(nueva) }
    }

    /**
     * Anota un ahorro o un retiro.
     * Un retiro mayor a lo ahorrado se rechaza.
 */
    suspend fun anotarAporte(nuevo: NuevoAporteMeta): Result<AporteMeta> = llamada {
        firestore.operar(metas, aportes) { aportar(nuevo) }
    }

    /**
     * Cambia el estado de la meta:
     * COMPLETADA cuando la persona la marca como lograda; CANCELADA para quitarla de la lista.
     * En ningún caso se borran sus ahorros anotados.
 */
    suspend fun cambiarEstado(metaId: String, estado: EstadoMeta): Result<Unit> = llamada {
        firestore.operar(metas) {
            guardar(metas, fila(metas, metaId).copy(estado = estado))
            Unit
        }
    }

    /**
     * Marca la meta como COMPLETADA y suma +100 XP.
     * Devuelve false si todavía no llegó al objetivo o ya no estaba activa (no da XP dos veces).
 */
    suspend fun completar(metaId: String): Result<Boolean> = llamada {
        firestore.operar(metas, aportes) { completarMeta(metaId) }
    }
}

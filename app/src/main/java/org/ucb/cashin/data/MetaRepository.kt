package org.ucb.cashin.data

import org.ucb.cashin.data.firestore.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.TipoAporte
import java.time.LocalDate

/** Para completar o cancelar una meta sin borrar sus ahorros anotados. */
@Serializable
private data class EstadoDeMeta(val estado: EstadoMeta)

/**
 * Módulo M6 · Metas (HU-17, HU-18, HU-19). Una meta es solo información:
 * Cashin no guarda ni mueve dinero, la persona anota cuánto fue apartando.
 */
class MetaRepository private constructor(
    private val cliente: SupabaseClient?,
    private val firestore: FirestoreDataSource?,
) {
    constructor(supabase: SupabaseClient) : this(supabase, null)
    constructor(firestore: FirestoreDataSource) : this(null, firestore)

    private val supabase get() = checkNotNull(cliente)

    /**
     * HU-19: metas con su total ahorrado (vista v_avance_meta, que calcula la base de datos).
     * Las canceladas no se muestran.
     */
    suspend fun listarAvances(): Result<List<AvanceMeta>> = llamada {
        if (firestore != null) return@llamada firestore.operar(metas, aportes) {
            lista(metas).filter { it.estado != EstadoMeta.CANCELADA }.sortedBy { it.nombre }.map { avance(it) }
        }
        supabase.from("v_avance_meta").select {
            filter { neq("estado", EstadoMeta.CANCELADA.name) }
            order("nombre", Order.ASCENDING)
        }.decodeList<AvanceMeta>()
    }

    /** El avance de una sola meta, para su pantalla de detalle. */
    suspend fun obtenerAvance(metaId: String): Result<AvanceMeta> = llamada {
        if (firestore != null) return@llamada firestore.operar(metas, aportes) { avance(fila(metas, metaId)) }
        supabase.from("v_avance_meta").select {
            filter { eq("meta_id", metaId) }
        }.decodeSingle<AvanceMeta>()
    }

    /** Ahorros y retiros de una meta, del más reciente al más antiguo. */
    suspend fun listarAportes(metaId: String): Result<List<AporteMeta>> = llamada {
        if (firestore != null) return@llamada firestore.operar(aportes) {
            lista(aportes).filter { it.metaId == metaId }.sortedByDescending { it.fecha }
        }
        supabase.from("aporte_meta").select {
            filter { eq("meta_id", metaId) }
            order("fecha", Order.DESCENDING)
        }.decodeList<AporteMeta>()
    }

    /** Ahorros (no retiros) anotados en cualquier meta desde [desde]. Los usan los desafíos de ahorro. */
    suspend fun listarAhorrosDesde(desde: LocalDate): Result<List<AporteMeta>> = llamada {
        if (firestore != null) return@llamada firestore.operar(aportes) {
            lista(aportes).filter { it.tipo == TipoAporte.AHORRO && it.fecha >= desde }
        }
        supabase.from("aporte_meta").select {
            filter {
                eq("tipo", TipoAporte.AHORRO.name)
                gte("fecha", desde.toString())
            }
        }.decodeList<AporteMeta>()
    }

    /** Una meta por su id, para poder editarla. */
    suspend fun obtener(metaId: String): Result<Meta> = llamada {
        if (firestore != null) return@llamada firestore.operar(metas) { fila(metas, metaId) }
        supabase.from("meta").select {
            filter { eq("id", metaId) }
        }.decodeSingle<Meta>()
    }

    /** Guarda los cambios de nombre, monto objetivo, fecha límite y descripción. */
    suspend fun actualizar(metaId: String, cambios: NuevaMeta): Result<Meta> = llamada {
        if (firestore != null) return@llamada firestore.operar(metas) { guardarMeta(cambios, fila(metas, metaId)) }
        supabase.from("meta").update(cambios) {
            filter { eq("id", metaId) }
            select()
        }.decodeSingle<Meta>()
    }

    /** HU-17: crea una meta (nombre, monto objetivo y fecha límite opcional). */
    suspend fun crear(nueva: NuevaMeta): Result<Meta> = llamada {
        if (firestore != null) return@llamada firestore.operar { guardarMeta(nueva) }
        supabase.from("meta").insert(nueva) {
            select()
        }.decodeSingle<Meta>()
    }

    /**
     * HU-18: anota un ahorro o un retiro.
     * La base de datos rechaza un retiro mayor a lo ahorrado (trigger fn_validar_retiro).
     */
    suspend fun anotarAporte(nuevo: NuevoAporteMeta): Result<AporteMeta> = llamada {
        if (firestore != null) return@llamada firestore.operar(metas, aportes) { aportar(nuevo) }
        supabase.from("aporte_meta").insert(nuevo) {
            select()
        }.decodeSingle<AporteMeta>()
    }

    /**
     * Cambia el estado de la meta:
     * COMPLETADA cuando la persona la marca como lograda; CANCELADA para quitarla de la lista.
     * En ningún caso se borran sus ahorros anotados.
     */
    suspend fun cambiarEstado(metaId: String, estado: EstadoMeta): Result<Unit> = llamada {
        if (firestore != null) return@llamada firestore.operar(metas) {
            guardar(metas, fila(metas, metaId).copy(estado = estado))
            Unit
        }
        supabase.from("meta").update(EstadoDeMeta(estado)) {
            filter { eq("id", metaId) }
        }
        Unit
    }

    /**
     * Marca la meta como COMPLETADA y suma +100 XP (función completar_meta del servidor).
     * Devuelve false si todavía no llegó al objetivo o ya no estaba activa (no da XP dos veces).
     */
    suspend fun completar(metaId: String): Result<Boolean> = llamada {
        if (firestore != null) return@llamada firestore.operar(metas, aportes) { completarMeta(metaId) }
        supabase.postgrest.rpc("completar_meta", buildJsonObject { put("p_meta_id", metaId) })
            .decodeAs<Boolean>()
    }
}

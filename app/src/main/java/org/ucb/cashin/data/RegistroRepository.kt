package org.ucb.cashin.data

import org.ucb.cashin.data.firestore.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.Registro
import org.ucb.cashin.util.Formato
import org.ucb.cashin.util.ZONA_BOLIVIA
import java.time.LocalDate

/**
 * Guarda, lee, edita y borra los gastos e ingresos del usuario.
 * Cada usuario solo puede ver y cambiar sus propias anotaciones.
 */
class RegistroRepository private constructor(
    private val cliente: SupabaseClient?,
    private val firestore: FirestoreDataSource?,
) {
    constructor(supabase: SupabaseClient) : this(supabase, null)
    constructor(firestore: FirestoreDataSource) : this(null, firestore)

    private val supabase get() = checkNotNull(cliente)

    /** Guarda una anotación nueva y la devuelve ya creada. */
    suspend fun crear(nuevo: NuevoRegistro): Result<Registro> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros, categorias) { anotar(nuevo) }
        supabase.from("registro").insert(nuevo) {
            select()
        }.decodeSingle<Registro>()
    }

    /** Anotaciones de la más reciente a la más antigua. Con un límite, solo las últimas. */
    suspend fun listar(limite: Long? = null): Result<List<Registro>> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros) {
            val filas = lista(registros).sortedByDescending { it.fechaHora }
            if (limite == null) filas else filas.take(limite.coerceIn(0, filas.size.toLong()).toInt())
        }
        supabase.from("registro").select {
            order("fecha_hora", Order.DESCENDING)
            if (limite != null) limit(limite)
        }.decodeList<Registro>()
    }

    /**
     * Gastos e ingresos del día [desde] en adelante (hora de Bolivia), por fecha del movimiento
     * o por cuándo se anotó. Los usan los desafíos para medir lo que ya se hizo en la semana o el mes.
     */
    suspend fun listarDesde(desde: LocalDate): Result<List<Registro>> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros) {
            lista(registros).filter { it.fechaHora.dia() >= desde || (it.creadoEn ?: it.fechaHora).dia() >= desde }
        }
        val inicio = desde.atStartOfDay(ZONA_BOLIVIA).toInstant().toString()
        supabase.from("registro").select {
            filter {
                or {
                    gte("fecha_hora", inicio)
                    gte("creado_en", inicio)
                }
            }
        }.decodeList<Registro>()
    }

    /** Una anotación por su id, para poder editarla. */
    suspend fun obtener(id: String): Result<Registro> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros) { fila(registros, id) }
        supabase.from("registro").select {
            filter { eq("id", id) }
        }.decodeSingle<Registro>()
    }

    /**
     * Cuántas anotaciones se crearon hoy (hora de Bolivia).
     * Sirve para saber si la última todavía ganó XP: solo las 5 primeras del día suman.
     */
    suspend fun contarCreadosHoy(): Result<Int> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros) {
            lista(registros).count { it.creadoEn?.dia() == hoy }
        }
        val inicioDeHoy = Formato.hoy().atStartOfDay(ZONA_BOLIVIA).toInstant()
        supabase.from("registro").select {
            filter { gte("creado_en", inicioDeHoy.toString()) }
        }.decodeList<Registro>().size
    }

    /**
     * Guarda los cambios de una anotación.
     * Hay que mantener su fecha original para no moverla a "ahora".
     */
    suspend fun actualizar(id: String, cambios: NuevoRegistro): Result<Registro> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros, categorias) {
            anotar(cambios, fila(registros, id))
        }
        supabase.from("registro").update(cambios) {
            filter { eq("id", id) }
            select()
        }.decodeSingle<Registro>()
    }

    /** Borra una anotación. */
    suspend fun eliminar(id: String): Result<Unit> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros) { borrar(registros, id) }
        supabase.from("registro").delete {
            filter { eq("id", id) }
        }
    }
}
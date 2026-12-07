package org.ucb.cashin.data

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.data.firestore.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.util.Formato

/**
 * Totales calculados por la base de datos. La app nunca guarda saldos:
 * siempre los lee de las vistas.
 */
class ResumenRepository private constructor(
    private val cliente: SupabaseClient?,
    private val firestore: FirestoreDataSource?,
) {
    constructor(supabase: SupabaseClient) : this(supabase, null)
    constructor(firestore: FirestoreDataSource) : this(null, firestore)

    private val supabase get() = checkNotNull(cliente)

    /** Gastos e ingresos del mes actual. Si todavía no hay anotaciones este mes, devuelve null. */
    suspend fun totalesDelMes(): Result<TotalesMes?> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros) {
            totales().find { it.mes == hoy.withDayOfMonth(1) }
        }
        val primerDiaDelMes = Formato.hoy().withDayOfMonth(1)
        supabase.from("v_totales_mes").select {
            filter { eq("mes", primerDiaDelMes.toString()) }
        }.decodeSingleOrNull<TotalesMes>()
    }

    /**
     * Todos los meses con anotaciones, del más antiguo al más reciente.
     * Los desafíos de gasto toman estos totales como referencia histórica.
     */
    suspend fun historialMensual(): Result<List<TotalesMes>> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros) { totales() }
        supabase.from("v_totales_mes").select {
            order("mes", Order.ASCENDING)
        }.decodeList<TotalesMes>()
    }

    /**
     * Gasto por categoría de todos los meses (vista v_gasto_categoria_mes), del mes más antiguo
     * al más reciente. Lo usan el generador de desafíos y el consejo del día.
     */
    suspend fun gastoPorCategoria(): Result<List<GastoCategoriaMes>> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros, categorias) {
            porCategoria(TipoRegistro.GASTO)
        }
        supabase.from("v_gasto_categoria_mes").select {
            order("mes", Order.ASCENDING)
        }.decodeList<GastoCategoriaMes>()
    }
}
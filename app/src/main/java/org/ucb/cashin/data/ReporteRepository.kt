package org.ucb.cashin.data

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.data.firestore.*
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import org.ucb.cashin.model.IngresoCategoriaMes

/**
 * Datos de los reportes de Historial (HU-14) que no están en [ResumenRepository].
 * Solo lee vistas: los cálculos (porcentajes, comparación con el mes anterior, frases de Cashi)
 * están en prediccion/Reportes.kt.
 */
class ReporteRepository private constructor(
    private val cliente: SupabaseClient?,
    private val firestore: FirestoreDataSource?,
) {
    constructor(supabase: SupabaseClient) : this(supabase, null)
    constructor(firestore: FirestoreDataSource) : this(null, firestore)

    private val supabase get() = checkNotNull(cliente)

    /**
     * Ingreso por categoría de todos los meses (vista de la migración 008), del más antiguo al más
     * reciente. Son pocas filas (categorías × meses), así que se lee una vez y cambiar de mes es inmediato.
     */
    suspend fun ingresoPorCategoria(): Result<List<IngresoCategoriaMes>> = llamada {
        if (firestore != null) return@llamada firestore.operar(registros, categorias) {
            porCategoria(TipoRegistro.INGRESO)
        }
        supabase.from("v_ingreso_categoria_mes").select {
            order("mes", Order.ASCENDING)
        }.decodeList<IngresoCategoriaMes>()
    }
}

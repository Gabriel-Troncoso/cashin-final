package org.ucb.cashin.inicio.data.datasource

import org.ucb.cashin.core.data.llamada
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.core.firestore.*
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.TotalesMes

/**
 * Totales calculados a partir de las anotaciones. La app nunca guarda saldos:
 * siempre los calcula al leer.
 */
class ResumenFirestoreDataSource(private val firestore: FirestoreDataSource) {

    /** Gastos e ingresos del mes actual. Si todavía no hay anotaciones este mes, devuelve null. */
    suspend fun totalesDelMes(): Result<TotalesMes?> = llamada {
        firestore.operar(registros) {
            totales().find { it.mes == hoy.withDayOfMonth(1) }
        }
    }

    /**
     * Todos los meses con anotaciones, del más antiguo al más reciente.
     * Los desafíos de gasto toman estos totales como referencia histórica.
 */
    suspend fun historialMensual(): Result<List<TotalesMes>> = llamada {
        firestore.operar(registros) { totales() }
    }

    /**
     * Gasto por categoría de todos los meses, del mes más antiguo
     * al más reciente. Lo usa el generador de desafíos.
 */
    suspend fun gastoPorCategoria(): Result<List<GastoCategoriaMes>> = llamada {
        firestore.operar(registros, categorias) {
            porCategoria(TipoRegistro.GASTO)
        }
    }
}

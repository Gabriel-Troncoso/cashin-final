package org.ucb.cashin.data

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.data.firestore.*
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.util.Formato

/**
 * Totales calculados a partir de las anotaciones. La app nunca guarda saldos:
 * siempre los calcula al leer.
 */
class ResumenRepository(private val firestore: FirestoreDataSource) {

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
     * Gasto por categoría de todos los meses , del mes más antiguo
     * al más reciente. Lo usan el generador de desafíos y el consejo del día.
 */
    suspend fun gastoPorCategoria(): Result<List<GastoCategoriaMes>> = llamada {
        firestore.operar(registros, categorias) {
            porCategoria(TipoRegistro.GASTO)
        }
    }
}
package org.ucb.cashin.data

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.data.firestore.*
import org.ucb.cashin.model.IngresoCategoriaMes

/**
 * Datos de los reportes de Historial (HU-14) que no están en [ResumenRepository].
 * Solo lee vistas: los cálculos (porcentajes, comparación con el mes anterior, frases de Cashi)
 * están en prediccion/Reportes.kt.
 */
class ReporteRepository(private val firestore: FirestoreDataSource) {

    /**
     * Ingreso por categoría de todos los meses , del más antiguo al más
     * reciente. Son pocas filas (categorías × meses), así que se lee una vez y cambiar de mes es inmediato.
 */
    suspend fun ingresoPorCategoria(): Result<List<IngresoCategoriaMes>> = llamada {
        firestore.operar(registros, categorias) {
            porCategoria(TipoRegistro.INGRESO)
        }
    }
}

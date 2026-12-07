package org.ucb.cashin.reportes.domain.repository

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.IngresoCategoriaMes

interface ReporteRepository {
    suspend fun ingresoPorCategoria(): Result<List<IngresoCategoriaMes>>
}

package org.ucb.cashin.reportes.data.repository

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.IngresoCategoriaMes
import org.ucb.cashin.reportes.domain.repository.ReporteRepository
import org.ucb.cashin.reportes.data.datasource.ReporteFirestoreDataSource

class ReporteRepositoryImpl(private val source: ReporteFirestoreDataSource) : ReporteRepository {
    override suspend fun ingresoPorCategoria(): Result<List<IngresoCategoriaMes>> = source.ingresoPorCategoria()
}

package org.ucb.cashin.inicio.data.repository

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.inicio.domain.repository.ResumenRepository
import org.ucb.cashin.inicio.data.datasource.ResumenFirestoreDataSource

class ResumenRepositoryImpl(private val source: ResumenFirestoreDataSource) : ResumenRepository {
    override suspend fun totalesDelMes(): Result<TotalesMes?> = source.totalesDelMes()
    override suspend fun historialMensual(): Result<List<TotalesMes>> = source.historialMensual()
    override suspend fun gastoPorCategoria(): Result<List<GastoCategoriaMes>> = source.gastoPorCategoria()
}

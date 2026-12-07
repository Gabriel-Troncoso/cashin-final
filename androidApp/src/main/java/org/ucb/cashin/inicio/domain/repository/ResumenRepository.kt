package org.ucb.cashin.inicio.domain.repository

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.TotalesMes

interface ResumenRepository {
    suspend fun totalesDelMes(): Result<TotalesMes?>
    suspend fun historialMensual(): Result<List<TotalesMes>>
    suspend fun gastoPorCategoria(): Result<List<GastoCategoriaMes>>
}

package org.ucb.cashin.metas.domain.repository

import org.ucb.cashin.model.AvanceMeta

fun interface MetasConsultaRepository {
    suspend fun listarAvances(): Result<List<AvanceMeta>>
}

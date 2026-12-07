package org.ucb.cashin.metas.domain.repository

import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.TipoAporte
import java.time.LocalDate

interface MetaRepository : MetasConsultaRepository {
    override suspend fun listarAvances(): Result<List<AvanceMeta>>
    suspend fun obtenerAvance(metaId: String): Result<AvanceMeta>
    suspend fun listarAportes(metaId: String): Result<List<AporteMeta>>
    suspend fun listarAhorrosDesde(desde: LocalDate): Result<List<AporteMeta>>
    suspend fun obtener(metaId: String): Result<Meta>
    suspend fun actualizar(metaId: String, cambios: NuevaMeta): Result<Meta>
    suspend fun crear(nueva: NuevaMeta): Result<Meta>
    suspend fun anotarAporte(nuevo: NuevoAporteMeta): Result<AporteMeta>
    suspend fun cambiarEstado(metaId: String, estado: EstadoMeta): Result<Unit>
    suspend fun completar(metaId: String): Result<Boolean>
}

package org.ucb.cashin.metas.data.repository

import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.TipoAporte
import java.time.LocalDate
import org.ucb.cashin.metas.domain.repository.MetaRepository
import org.ucb.cashin.metas.data.datasource.MetaFirestoreDataSource

class MetaRepositoryImpl(private val source: MetaFirestoreDataSource) : MetaRepository {
    override suspend fun listarAvances(): Result<List<AvanceMeta>> = source.listarAvances()
    override suspend fun obtenerAvance(metaId: String): Result<AvanceMeta> = source.obtenerAvance(metaId)
    override suspend fun listarAportes(metaId: String): Result<List<AporteMeta>> = source.listarAportes(metaId)
    override suspend fun listarAhorrosDesde(desde: LocalDate): Result<List<AporteMeta>> = source.listarAhorrosDesde(desde)
    override suspend fun obtener(metaId: String): Result<Meta> = source.obtener(metaId)
    override suspend fun actualizar(metaId: String, cambios: NuevaMeta): Result<Meta> = source.actualizar(metaId, cambios)
    override suspend fun crear(nueva: NuevaMeta): Result<Meta> = source.crear(nueva)
    override suspend fun anotarAporte(nuevo: NuevoAporteMeta): Result<AporteMeta> = source.anotarAporte(nuevo)
    override suspend fun cambiarEstado(metaId: String, estado: EstadoMeta): Result<Unit> = source.cambiarEstado(metaId, estado)
    override suspend fun completar(metaId: String): Result<Boolean> = source.completar(metaId)
}

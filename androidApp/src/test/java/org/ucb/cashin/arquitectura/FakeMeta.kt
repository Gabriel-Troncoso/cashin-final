package org.ucb.cashin.arquitectura
import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.TipoAporte
import java.time.LocalDate
import org.ucb.cashin.metas.domain.repository.MetaRepository
open class FakeMeta : MetaRepository {
    override suspend fun listarAvances(): Result<List<AvanceMeta>> = error("Operación inesperada: listarAvances")
    override suspend fun obtenerAvance(metaId: String): Result<AvanceMeta> = error("Operación inesperada: obtenerAvance")
    override suspend fun listarAportes(metaId: String): Result<List<AporteMeta>> = error("Operación inesperada: listarAportes")
    override suspend fun listarAhorrosDesde(desde: LocalDate): Result<List<AporteMeta>> = error("Operación inesperada: listarAhorrosDesde")
    override suspend fun obtener(metaId: String): Result<Meta> = error("Operación inesperada: obtener")
    override suspend fun actualizar(metaId: String, cambios: NuevaMeta): Result<Meta> = error("Operación inesperada: actualizar")
    override suspend fun crear(nueva: NuevaMeta): Result<Meta> = error("Operación inesperada: crear")
    override suspend fun anotarAporte(nuevo: NuevoAporteMeta): Result<AporteMeta> = error("Operación inesperada: anotarAporte")
    override suspend fun cambiarEstado(metaId: String, estado: EstadoMeta): Result<Unit> = error("Operación inesperada: cambiarEstado")
    override suspend fun completar(metaId: String): Result<Boolean> = error("Operación inesperada: completar")
}

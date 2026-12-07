package org.ucb.cashin.metas.domain.usecase

import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.TipoAporte
import java.time.LocalDate
import org.ucb.cashin.metas.domain.repository.MetaRepository

class OperacionListarAvancesMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(): Result<List<AvanceMeta>> = repository.listarAvances()
}

class OperacionObtenerAvanceMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(metaId: String): Result<AvanceMeta> = repository.obtenerAvance(metaId)
}

class OperacionListarAportesMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(metaId: String): Result<List<AporteMeta>> = repository.listarAportes(metaId)
}

class OperacionListarAhorrosDesdeMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(desde: LocalDate): Result<List<AporteMeta>> = repository.listarAhorrosDesde(desde)
}

class OperacionObtenerMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(metaId: String): Result<Meta> = repository.obtener(metaId)
}

class OperacionActualizarMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(metaId: String, cambios: NuevaMeta): Result<Meta> = repository.actualizar(metaId, cambios)
}

class OperacionCrearMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(nueva: NuevaMeta): Result<Meta> = repository.crear(nueva)
}

class OperacionAnotarAporteMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(nuevo: NuevoAporteMeta): Result<AporteMeta> = repository.anotarAporte(nuevo)
}

class OperacionCambiarEstadoMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(metaId: String, estado: EstadoMeta): Result<Unit> = repository.cambiarEstado(metaId, estado)
}

class OperacionCompletarMetaUseCase(private val repository: MetaRepository) {
    suspend operator fun invoke(metaId: String): Result<Boolean> = repository.completar(metaId)
}

class MetaUseCases(repository: MetaRepository) {
    val listarAvances = OperacionListarAvancesMetaUseCase(repository)
    val obtenerAvance = OperacionObtenerAvanceMetaUseCase(repository)
    val listarAportes = OperacionListarAportesMetaUseCase(repository)
    val listarAhorrosDesde = OperacionListarAhorrosDesdeMetaUseCase(repository)
    val obtener = OperacionObtenerMetaUseCase(repository)
    val actualizar = OperacionActualizarMetaUseCase(repository)
    val crear = OperacionCrearMetaUseCase(repository)
    val anotarAporte = OperacionAnotarAporteMetaUseCase(repository)
    val cambiarEstado = OperacionCambiarEstadoMetaUseCase(repository)
    val completar = OperacionCompletarMetaUseCase(repository)
}

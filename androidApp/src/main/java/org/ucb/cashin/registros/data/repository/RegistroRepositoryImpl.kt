package org.ucb.cashin.registros.data.repository

import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.Registro
import java.time.LocalDate
import org.ucb.cashin.registros.domain.repository.RegistroRepository
import org.ucb.cashin.registros.data.datasource.RegistroFirestoreDataSource

class RegistroRepositoryImpl(private val source: RegistroFirestoreDataSource) : RegistroRepository {
    override suspend fun crear(nuevo: NuevoRegistro): Result<Registro> = source.crear(nuevo)
    override suspend fun listar(limite: Long?): Result<List<Registro>> = source.listar(limite)
    override suspend fun listarDesde(desde: LocalDate): Result<List<Registro>> = source.listarDesde(desde)
    override suspend fun obtener(id: String): Result<Registro> = source.obtener(id)
    override suspend fun contarCreadosHoy(): Result<Int> = source.contarCreadosHoy()
    override suspend fun actualizar(id: String, cambios: NuevoRegistro): Result<Registro> = source.actualizar(id, cambios)
    override suspend fun eliminar(id: String): Result<Unit> = source.eliminar(id)
}

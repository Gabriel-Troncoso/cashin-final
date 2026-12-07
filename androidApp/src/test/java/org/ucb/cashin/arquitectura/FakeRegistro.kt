package org.ucb.cashin.arquitectura
import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.Registro
import java.time.LocalDate
import org.ucb.cashin.registros.domain.repository.RegistroRepository
open class FakeRegistro : RegistroRepository {
    override suspend fun crear(nuevo: NuevoRegistro): Result<Registro> = error("Operación inesperada: crear")
    override suspend fun listar(limite: Long?): Result<List<Registro>> = error("Operación inesperada: listar")
    override suspend fun listarDesde(desde: LocalDate): Result<List<Registro>> = error("Operación inesperada: listarDesde")
    override suspend fun obtener(id: String): Result<Registro> = error("Operación inesperada: obtener")
    override suspend fun contarCreadosHoy(): Result<Int> = error("Operación inesperada: contarCreadosHoy")
    override suspend fun actualizar(id: String, cambios: NuevoRegistro): Result<Registro> = error("Operación inesperada: actualizar")
    override suspend fun eliminar(id: String): Result<Unit> = error("Operación inesperada: eliminar")
}

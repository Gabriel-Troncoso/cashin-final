package org.ucb.cashin.registros.domain.repository

import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.Registro
import java.time.LocalDate

interface RegistroRepository {
    suspend fun crear(nuevo: NuevoRegistro): Result<Registro>
    suspend fun listar(limite: Long? = null): Result<List<Registro>>
    suspend fun listarDesde(desde: LocalDate): Result<List<Registro>>
    suspend fun obtener(id: String): Result<Registro>
    suspend fun contarCreadosHoy(): Result<Int>
    suspend fun actualizar(id: String, cambios: NuevoRegistro): Result<Registro>
    suspend fun eliminar(id: String): Result<Unit>
}

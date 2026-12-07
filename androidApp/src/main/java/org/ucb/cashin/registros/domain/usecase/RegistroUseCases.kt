package org.ucb.cashin.registros.domain.usecase

import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.Registro
import java.time.LocalDate
import org.ucb.cashin.registros.domain.repository.RegistroRepository

class OperacionCrearRegistroUseCase(private val repository: RegistroRepository) {
    suspend operator fun invoke(nuevo: NuevoRegistro): Result<Registro> = repository.crear(nuevo)
}

class OperacionListarRegistroUseCase(private val repository: RegistroRepository) {
    suspend operator fun invoke(limite: Long? = null): Result<List<Registro>> = repository.listar(limite)
}

class OperacionListarDesdeRegistroUseCase(private val repository: RegistroRepository) {
    suspend operator fun invoke(desde: LocalDate): Result<List<Registro>> = repository.listarDesde(desde)
}

class OperacionObtenerRegistroUseCase(private val repository: RegistroRepository) {
    suspend operator fun invoke(id: String): Result<Registro> = repository.obtener(id)
}

class OperacionContarCreadosHoyRegistroUseCase(private val repository: RegistroRepository) {
    suspend operator fun invoke(): Result<Int> = repository.contarCreadosHoy()
}

class OperacionActualizarRegistroUseCase(private val repository: RegistroRepository) {
    suspend operator fun invoke(id: String, cambios: NuevoRegistro): Result<Registro> = repository.actualizar(id, cambios)
}

class OperacionEliminarRegistroUseCase(private val repository: RegistroRepository) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.eliminar(id)
}

class RegistroUseCases(repository: RegistroRepository) {
    val crear = OperacionCrearRegistroUseCase(repository)
    val listar = OperacionListarRegistroUseCase(repository)
    val listarDesde = OperacionListarDesdeRegistroUseCase(repository)
    val obtener = OperacionObtenerRegistroUseCase(repository)
    val contarCreadosHoy = OperacionContarCreadosHoyRegistroUseCase(repository)
    val actualizar = OperacionActualizarRegistroUseCase(repository)
    val eliminar = OperacionEliminarRegistroUseCase(repository)
}

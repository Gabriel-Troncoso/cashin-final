package org.ucb.cashin.desafios.domain.usecase

import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.DesafioAsignado
import org.ucb.cashin.model.EstadoDesafio
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.ProgresoDesafio
import java.time.LocalDate
import org.ucb.cashin.desafios.domain.repository.DesafioRepository

class OperacionListarActivosDesafioUseCase(private val repository: DesafioRepository) {
    suspend operator fun invoke(): Result<List<Desafio>> = repository.listarActivos()
}

class OperacionListarHistorialDesafioUseCase(private val repository: DesafioRepository) {
    suspend operator fun invoke(): Result<List<Desafio>> = repository.listarHistorial()
}

class OperacionProgresoDesafioUseCase(private val repository: DesafioRepository) {
    suspend operator fun invoke(): Result<List<ProgresoDesafio>> = repository.progreso()
}

class OperacionAsignarDesafioUseCase(private val repository: DesafioRepository) {
    suspend operator fun invoke(periodo: PeriodoDesafio, desafios: List<DesafioAsignado>): Result<List<Desafio>> = repository.asignar(periodo, desafios)
}

class OperacionListarAutomaticosDesdeDesafioUseCase(private val repository: DesafioRepository) {
    suspend operator fun invoke(desde: LocalDate): Result<List<Desafio>> = repository.listarAutomaticosDesde(desde)
}

class OperacionDescartarDesafioUseCase(private val repository: DesafioRepository) {
    suspend operator fun invoke(id: String): Result<Boolean> = repository.descartar(id)
}

class OperacionEvaluarDesafioUseCase(private val repository: DesafioRepository) {
    suspend operator fun invoke(): Result<List<Desafio>> = repository.evaluar()
}

class DesafioUseCases(repository: DesafioRepository) {
    val listarActivos = OperacionListarActivosDesafioUseCase(repository)
    val listarHistorial = OperacionListarHistorialDesafioUseCase(repository)
    val progreso = OperacionProgresoDesafioUseCase(repository)
    val asignar = OperacionAsignarDesafioUseCase(repository)
    val listarAutomaticosDesde = OperacionListarAutomaticosDesdeDesafioUseCase(repository)
    val descartar = OperacionDescartarDesafioUseCase(repository)
    val evaluar = OperacionEvaluarDesafioUseCase(repository)
}

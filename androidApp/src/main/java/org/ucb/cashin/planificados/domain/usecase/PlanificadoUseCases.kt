package org.ucb.cashin.planificados.domain.usecase

import org.ucb.cashin.model.EstadoPlanificado
import org.ucb.cashin.model.NuevoPlanificado
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.RegistroPlanificado
import org.ucb.cashin.planificados.domain.repository.PlanificadoRepository

class OperacionListarPlanificadoUseCase(private val repository: PlanificadoRepository) {
    suspend operator fun invoke(): Result<List<RegistroPlanificado>> = repository.listar()
}

class OperacionCrearPlanificadoUseCase(private val repository: PlanificadoRepository) {
    suspend operator fun invoke(nuevo: NuevoPlanificado): Result<RegistroPlanificado> = repository.crear(nuevo)
}

class OperacionRegistrarPagoPlanificadoUseCase(private val repository: PlanificadoRepository) {
    suspend operator fun invoke(planificado: RegistroPlanificado): Result<Registro?> = repository.registrarPago(planificado)
}

class OperacionQuitarPlanificadoUseCase(private val repository: PlanificadoRepository) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.quitar(id)
}

class PlanificadoUseCases(repository: PlanificadoRepository) {
    val listar = OperacionListarPlanificadoUseCase(repository)
    val crear = OperacionCrearPlanificadoUseCase(repository)
    val registrarPago = OperacionRegistrarPagoPlanificadoUseCase(repository)
    val quitar = OperacionQuitarPlanificadoUseCase(repository)
}

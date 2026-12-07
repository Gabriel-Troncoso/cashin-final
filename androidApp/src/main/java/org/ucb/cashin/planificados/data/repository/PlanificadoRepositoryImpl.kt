package org.ucb.cashin.planificados.data.repository

import org.ucb.cashin.model.EstadoPlanificado
import org.ucb.cashin.model.NuevoPlanificado
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.RegistroPlanificado
import org.ucb.cashin.planificados.domain.repository.PlanificadoRepository
import org.ucb.cashin.planificados.data.datasource.PlanificadoFirestoreDataSource

class PlanificadoRepositoryImpl(private val source: PlanificadoFirestoreDataSource) : PlanificadoRepository {
    override suspend fun listar(): Result<List<RegistroPlanificado>> = source.listar()
    override suspend fun crear(nuevo: NuevoPlanificado): Result<RegistroPlanificado> = source.crear(nuevo)
    override suspend fun registrarPago(planificado: RegistroPlanificado): Result<Registro?> = source.registrarPago(planificado)
    override suspend fun quitar(id: String): Result<Unit> = source.quitar(id)
}

package org.ucb.cashin.planificados.domain.repository

import org.ucb.cashin.model.EstadoPlanificado
import org.ucb.cashin.model.NuevoPlanificado
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.RegistroPlanificado

interface PlanificadoRepository {
    suspend fun listar(): Result<List<RegistroPlanificado>>
    suspend fun crear(nuevo: NuevoPlanificado): Result<RegistroPlanificado>
    suspend fun registrarPago(planificado: RegistroPlanificado): Result<Registro?>
    suspend fun quitar(id: String): Result<Unit>
}

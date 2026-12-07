package org.ucb.cashin.perfil.domain.usecase

import org.ucb.cashin.model.EstadisticasPerfil
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.PerfilEditable
import org.ucb.cashin.perfil.domain.repository.PerfilRepository

class OperacionObtenerPerfilUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(): Result<Perfil> = repository.obtener()
}

class OperacionActualizarPerfilUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(id: String, cambios: PerfilEditable): Result<Perfil> = repository.actualizar(id, cambios)
}

class OperacionEstadisticasPerfilUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(): Result<EstadisticasPerfil> = repository.estadisticas()
}

class OperacionActualizarTodoPerfilUseCase(private val repository: PerfilRepository) {
    suspend operator fun invoke(id: String,
        nombre: String,
        moneda: Moneda,
        avatar: String,
        diaCobro: Int?,
        diaCobroCambio: Boolean,): Result<Perfil> = repository.actualizarTodo(id, nombre, moneda, avatar, diaCobro, diaCobroCambio)
}

class PerfilUseCases(repository: PerfilRepository) {
    val obtener = OperacionObtenerPerfilUseCase(repository)
    val actualizar = OperacionActualizarPerfilUseCase(repository)
    val estadisticas = OperacionEstadisticasPerfilUseCase(repository)
    val actualizarTodo = OperacionActualizarTodoPerfilUseCase(repository)
}

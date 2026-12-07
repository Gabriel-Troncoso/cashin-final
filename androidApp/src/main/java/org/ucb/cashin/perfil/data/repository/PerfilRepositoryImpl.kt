package org.ucb.cashin.perfil.data.repository

import org.ucb.cashin.model.EstadisticasPerfil
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.PerfilEditable
import org.ucb.cashin.perfil.domain.repository.PerfilRepository
import org.ucb.cashin.perfil.data.datasource.PerfilFirestoreDataSource

class PerfilRepositoryImpl(private val source: PerfilFirestoreDataSource) : PerfilRepository {
    override suspend fun obtener(): Result<Perfil> = source.obtener()
    override suspend fun actualizar(id: String, cambios: PerfilEditable): Result<Perfil> = source.actualizar(id, cambios)
    override suspend fun estadisticas(): Result<EstadisticasPerfil> = source.estadisticas()
    override suspend fun actualizarTodo(id: String,
        nombre: String,
        moneda: Moneda,
        avatar: String,
        diaCobro: Int?,
        diaCobroCambio: Boolean,): Result<Perfil> = source.actualizarTodo(id, nombre, moneda, avatar, diaCobro, diaCobroCambio)
}

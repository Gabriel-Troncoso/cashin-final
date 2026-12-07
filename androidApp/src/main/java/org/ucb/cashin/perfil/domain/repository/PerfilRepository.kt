package org.ucb.cashin.perfil.domain.repository

import org.ucb.cashin.model.EstadisticasPerfil
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.PerfilEditable

interface PerfilRepository {
    suspend fun obtener(): Result<Perfil>
    suspend fun actualizar(id: String, cambios: PerfilEditable): Result<Perfil>
    suspend fun estadisticas(): Result<EstadisticasPerfil>
    suspend fun actualizarTodo(id: String,
        nombre: String,
        moneda: Moneda,
        avatar: String,
        diaCobro: Int?,
        diaCobroCambio: Boolean,): Result<Perfil>
}

package org.ucb.cashin.arquitectura
import org.ucb.cashin.model.EstadisticasPerfil
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.PerfilEditable
import org.ucb.cashin.perfil.domain.repository.PerfilRepository
open class FakePerfil : PerfilRepository {
    override suspend fun obtener(): Result<Perfil> = error("Operación inesperada: obtener")
    override suspend fun actualizar(id: String, cambios: PerfilEditable): Result<Perfil> = error("Operación inesperada: actualizar")
    override suspend fun estadisticas(): Result<EstadisticasPerfil> = error("Operación inesperada: estadisticas")
    override suspend fun actualizarTodo(id: String,
        nombre: String,
        moneda: Moneda,
        avatar: String,
        diaCobro: Int?,
        diaCobroCambio: Boolean,): Result<Perfil> = error("Operación inesperada: actualizarTodo")
}

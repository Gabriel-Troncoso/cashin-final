package org.ucb.cashin.perfil.data.datasource

import org.ucb.cashin.core.data.llamada
import org.ucb.cashin.core.firestore.*
import org.ucb.cashin.model.EstadisticasPerfil
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.PerfilEditable

/**
 * Lee y cambia el perfil del usuario: nombre, XP, nivel y racha.
 * Cada usuario solo puede ver y cambiar el suyo.
 */
class PerfilFirestoreDataSource(private val firestore: FirestoreDataSource) {

    /** El perfil de quien inició sesión. */
    suspend fun obtener(): Result<Perfil> = llamada {
        firestore.operar { perfil }
    }

    /**
     * Guarda el nombre, la moneda y el avatar, y devuelve el perfil actualizado.
     * El XP y la racha no se pueden cambiar desde la app: se calculan al anotar.
 */
    suspend fun actualizar(id: String, cambios: PerfilEditable): Result<Perfil> = llamada {
        firestore.operar { actualizarPerfil(id, cambios) }
    }

    /** Los números del perfil. */
    suspend fun estadisticas(): Result<EstadisticasPerfil> = llamada {
        firestore.operar(registros, metas, aportes, deudas, retos) {
            estadisticasCuenta()
        }
    }

    /**
     * "Editar perfil": nombre, moneda, avatar y día de cobro. El día de cobro solo cambia si
     * [diaCobroCambio] es true.
 */
    suspend fun actualizarTodo(
        id: String,
        nombre: String,
        moneda: Moneda,
        avatar: String,
        diaCobro: Int?,
        diaCobroCambio: Boolean,
    ): Result<Perfil> = llamada {
        firestore.operar {
            actualizarPerfil(id, PerfilEditable(nombre, moneda, avatar), if (diaCobroCambio) diaCobro else perfil.diaCobro)
        }
    }
}

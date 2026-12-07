package org.ucb.cashin.deudas.data.datasource

import org.ucb.cashin.core.data.llamada
import org.ucb.cashin.core.firestore.*
import org.ucb.cashin.model.AbonoDeuda
import org.ucb.cashin.model.AumentoDeuda
import org.ucb.cashin.model.CambiosDeuda
import org.ucb.cashin.model.Deuda
import org.ucb.cashin.model.NuevaDeuda
import org.ucb.cashin.model.NuevoAbonoDeuda
import org.ucb.cashin.model.NuevoAumentoDeuda
import org.ucb.cashin.model.ResumenDeuda
import org.ucb.cashin.deudas.domain.model.MovimientosGuardados
import java.time.LocalDate

/**
 * Deudas. Cashin no mueve dinero: solo anota lo que se debe.
 * El total, lo pendiente y el estado (PAGADA / PENDIENTE) se calculan a partir de la deuda,
 * sus aumentos y sus abonos guardados en Firestore.
 */
class DeudaFirestoreDataSource(private val firestore: FirestoreDataSource) {

    /** Todas las deudas con su resumen. El orden lo decide la pantalla. */
    suspend fun listar(): Result<List<ResumenDeuda>> = llamada {
        firestore.operar(deudas, aumentos, abonos) {
            lista(deudas).map { resumen(it) }
        }
    }

    /** Una deuda con su resumen. */
    suspend fun obtener(deudaId: String): Result<ResumenDeuda> = llamada {
        firestore.operar(deudas, aumentos, abonos) {
            resumen(fila(deudas, deudaId))
        }
    }

    /** Crea la deuda. Lo que se envía como monto_total queda como monto inicial. */
    suspend fun crear(nueva: NuevaDeuda): Result<Deuda> = llamada {
        firestore.operar { crearDeuda(nueva) }
    }

    suspend fun editar(deudaId: String, cambios: CambiosDeuda): Result<Unit> = llamada {
        firestore.operar(deudas, aumentos, abonos) {
            editarDeuda(deudaId, cambios)
        }
    }

    /** Pone, cambia o quita (null) la fecha límite. */
    suspend fun cambiarFechaLimite(deudaId: String, fecha: LocalDate?): Result<Unit> = llamada {
        firestore.operar(deudas) {
            guardar(deudas, fila(deudas, deudaId).copy(fechaLimite = fecha))
            Unit
        }
    }

    /** Borra la deuda y, en cascada, todos sus movimientos. */
    suspend fun eliminar(deudaId: String): Result<Unit> = llamada {
        firestore.operar(deudas, aumentos, abonos) { eliminarDeuda(deudaId) }
    }

    suspend fun movimientos(deudaId: String): Result<MovimientosGuardados> = llamada {
        firestore.operar(aumentos, abonos) { movimientosDeuda(deudaId) }
    }

    suspend fun anotarAbono(nuevo: NuevoAbonoDeuda): Result<AbonoDeuda> = llamada {
        firestore.operar(deudas, aumentos, abonos) { abonar(nuevo) }
    }

    suspend fun anotarAumento(nuevo: NuevoAumentoDeuda): Result<AumentoDeuda> = llamada {
        firestore.operar(deudas, aumentos, abonos) { aumentar(nuevo) }
    }

    /** Solo el último movimiento se puede borrar: los demás no. */
    suspend fun borrarAbono(abonoId: String): Result<Unit> = llamada {
        firestore.operar(deudas, aumentos, abonos) {
            deshacer(abonos, abonoId, fila(abonos, abonoId).deudaId)
        }
    }

    suspend fun borrarAumento(aumentoId: String): Result<Unit> = llamada {
        firestore.operar(deudas, aumentos, abonos) {
            deshacer(aumentos, aumentoId, fila(aumentos, aumentoId).deudaId)
        }
    }
}

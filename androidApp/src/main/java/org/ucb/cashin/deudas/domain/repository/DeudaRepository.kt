package org.ucb.cashin.deudas.domain.repository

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

interface DeudaRepository {
    suspend fun listar(): Result<List<ResumenDeuda>>
    suspend fun obtener(deudaId: String): Result<ResumenDeuda>
    suspend fun crear(nueva: NuevaDeuda): Result<Deuda>
    suspend fun editar(deudaId: String, cambios: CambiosDeuda): Result<Unit>
    suspend fun cambiarFechaLimite(deudaId: String, fecha: LocalDate?): Result<Unit>
    suspend fun eliminar(deudaId: String): Result<Unit>
    suspend fun movimientos(deudaId: String): Result<MovimientosGuardados>
    suspend fun anotarAbono(nuevo: NuevoAbonoDeuda): Result<AbonoDeuda>
    suspend fun anotarAumento(nuevo: NuevoAumentoDeuda): Result<AumentoDeuda>
    suspend fun borrarAbono(abonoId: String): Result<Unit>
    suspend fun borrarAumento(aumentoId: String): Result<Unit>
}

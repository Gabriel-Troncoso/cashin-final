package org.ucb.cashin.deudas.data.repository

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
import org.ucb.cashin.deudas.domain.repository.DeudaRepository
import org.ucb.cashin.deudas.data.datasource.DeudaFirestoreDataSource

class DeudaRepositoryImpl(private val source: DeudaFirestoreDataSource) : DeudaRepository {
    override suspend fun listar(): Result<List<ResumenDeuda>> = source.listar()
    override suspend fun obtener(deudaId: String): Result<ResumenDeuda> = source.obtener(deudaId)
    override suspend fun crear(nueva: NuevaDeuda): Result<Deuda> = source.crear(nueva)
    override suspend fun editar(deudaId: String, cambios: CambiosDeuda): Result<Unit> = source.editar(deudaId, cambios)
    override suspend fun cambiarFechaLimite(deudaId: String, fecha: LocalDate?): Result<Unit> = source.cambiarFechaLimite(deudaId, fecha)
    override suspend fun eliminar(deudaId: String): Result<Unit> = source.eliminar(deudaId)
    override suspend fun movimientos(deudaId: String): Result<MovimientosGuardados> = source.movimientos(deudaId)
    override suspend fun anotarAbono(nuevo: NuevoAbonoDeuda): Result<AbonoDeuda> = source.anotarAbono(nuevo)
    override suspend fun anotarAumento(nuevo: NuevoAumentoDeuda): Result<AumentoDeuda> = source.anotarAumento(nuevo)
    override suspend fun borrarAbono(abonoId: String): Result<Unit> = source.borrarAbono(abonoId)
    override suspend fun borrarAumento(aumentoId: String): Result<Unit> = source.borrarAumento(aumentoId)
}

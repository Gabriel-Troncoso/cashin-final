package org.ucb.cashin.deudas.domain.usecase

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

class OperacionListarDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(): Result<List<ResumenDeuda>> = repository.listar()
}

class OperacionObtenerDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(deudaId: String): Result<ResumenDeuda> = repository.obtener(deudaId)
}

class OperacionCrearDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(nueva: NuevaDeuda): Result<Deuda> = repository.crear(nueva)
}

class OperacionEditarDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(deudaId: String, cambios: CambiosDeuda): Result<Unit> = repository.editar(deudaId, cambios)
}

class OperacionCambiarFechaLimiteDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(deudaId: String, fecha: LocalDate?): Result<Unit> = repository.cambiarFechaLimite(deudaId, fecha)
}

class OperacionEliminarDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(deudaId: String): Result<Unit> = repository.eliminar(deudaId)
}

class OperacionMovimientosDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(deudaId: String): Result<MovimientosGuardados> = repository.movimientos(deudaId)
}

class OperacionAnotarAbonoDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(nuevo: NuevoAbonoDeuda): Result<AbonoDeuda> = repository.anotarAbono(nuevo)
}

class OperacionAnotarAumentoDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(nuevo: NuevoAumentoDeuda): Result<AumentoDeuda> = repository.anotarAumento(nuevo)
}

class OperacionBorrarAbonoDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(abonoId: String): Result<Unit> = repository.borrarAbono(abonoId)
}

class OperacionBorrarAumentoDeudaUseCase(private val repository: DeudaRepository) {
    suspend operator fun invoke(aumentoId: String): Result<Unit> = repository.borrarAumento(aumentoId)
}

class DeudaUseCases(repository: DeudaRepository) {
    val listar = OperacionListarDeudaUseCase(repository)
    val obtener = OperacionObtenerDeudaUseCase(repository)
    val crear = OperacionCrearDeudaUseCase(repository)
    val editar = OperacionEditarDeudaUseCase(repository)
    val cambiarFechaLimite = OperacionCambiarFechaLimiteDeudaUseCase(repository)
    val eliminar = OperacionEliminarDeudaUseCase(repository)
    val movimientos = OperacionMovimientosDeudaUseCase(repository)
    val anotarAbono = OperacionAnotarAbonoDeudaUseCase(repository)
    val anotarAumento = OperacionAnotarAumentoDeudaUseCase(repository)
    val borrarAbono = OperacionBorrarAbonoDeudaUseCase(repository)
    val borrarAumento = OperacionBorrarAumentoDeudaUseCase(repository)
}

package org.ucb.cashin.desafios.data.repository

import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.DesafioAsignado
import org.ucb.cashin.model.EstadoDesafio
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.ProgresoDesafio
import java.time.LocalDate
import org.ucb.cashin.desafios.domain.repository.DesafioRepository
import org.ucb.cashin.desafios.data.datasource.DesafioFirestoreDataSource

class DesafioRepositoryImpl(private val source: DesafioFirestoreDataSource) : DesafioRepository {
    override suspend fun listarActivos(): Result<List<Desafio>> = source.listarActivos()
    override suspend fun listarHistorial(): Result<List<Desafio>> = source.listarHistorial()
    override suspend fun progreso(): Result<List<ProgresoDesafio>> = source.progreso()
    override suspend fun asignar(periodo: PeriodoDesafio, desafios: List<DesafioAsignado>): Result<List<Desafio>> = source.asignar(periodo, desafios)
    override suspend fun listarAutomaticosDesde(desde: LocalDate): Result<List<Desafio>> = source.listarAutomaticosDesde(desde)
    override suspend fun descartar(id: String): Result<Boolean> = source.descartar(id)
    override suspend fun evaluar(): Result<List<Desafio>> = source.evaluar()
}

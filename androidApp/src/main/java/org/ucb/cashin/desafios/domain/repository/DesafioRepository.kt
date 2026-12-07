package org.ucb.cashin.desafios.domain.repository

import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.DesafioAsignado
import org.ucb.cashin.model.EstadoDesafio
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.ProgresoDesafio
import java.time.LocalDate

interface DesafioRepository {
    suspend fun listarActivos(): Result<List<Desafio>>
    suspend fun listarHistorial(): Result<List<Desafio>>
    suspend fun progreso(): Result<List<ProgresoDesafio>>
    suspend fun asignar(periodo: PeriodoDesafio, desafios: List<DesafioAsignado>): Result<List<Desafio>>
    suspend fun listarAutomaticosDesde(desde: LocalDate): Result<List<Desafio>>
    suspend fun descartar(id: String): Result<Boolean>
    suspend fun evaluar(): Result<List<Desafio>>
}

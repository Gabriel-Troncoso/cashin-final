package org.ucb.cashin.recordatorio.domain.usecase
import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import java.time.LocalDate
class ActividadRecordatorioUseCases(private val repository: RecordatorioRepository) {
    suspend fun ajuste() = repository.leer().ajuste
    suspend fun racha() = repository.leer().racha
    suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) = repository.conocer(ultimaAnotacion, racha)
}

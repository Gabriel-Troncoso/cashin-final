package org.ucb.cashin.recordatorio.domain.usecase

import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import org.ucb.cashin.reglas.AjusteRecordatorio
import java.time.LocalDate

class ObtenerAjusteUseCase(private val repository: RecordatorioRepository) {
    suspend operator fun invoke(): AjusteRecordatorio = repository.leer().ajuste
}

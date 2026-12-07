package org.ucb.cashin.recordatorio.domain.repository

import org.ucb.cashin.recordatorio.domain.model.EstadoRecordatorio
import org.ucb.cashin.reglas.AjusteRecordatorio
import java.time.LocalDate

interface RecordatorioRepository {
    suspend fun leer(): EstadoRecordatorio
    suspend fun guardarAjuste(ajuste: AjusteRecordatorio)
    suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int)
}

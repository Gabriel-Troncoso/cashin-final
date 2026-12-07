package org.ucb.cashin.recordatorio.domain.repository

import org.ucb.cashin.reglas.AjusteRecordatorio
import java.time.LocalDate

interface ProgramadorRecordatorio {
    fun puedeNotificar(): Boolean
    suspend fun programar()
}

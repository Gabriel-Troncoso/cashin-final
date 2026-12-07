package org.ucb.cashin.recordatorio.domain

import org.ucb.cashin.reglas.AjusteRecordatorio
import java.time.LocalDate

data class EstadoRecordatorio(val ajuste: AjusteRecordatorio, val ultimaAnotacion: LocalDate?, val racha: Int)

interface ProgramadorRecordatorio {
    fun puedeNotificar(): Boolean
    suspend fun programar()
}

interface RecordatorioRepository {
    suspend fun leer(): EstadoRecordatorio
    suspend fun guardarAjuste(ajuste: AjusteRecordatorio)
    suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int)
}

class ObtenerAjusteUseCase(private val repository: RecordatorioRepository) {
    suspend operator fun invoke(): AjusteRecordatorio = repository.leer().ajuste
}

class GuardarAjusteUseCase(private val repository: RecordatorioRepository) {
    suspend operator fun invoke(ajuste: AjusteRecordatorio) = repository.guardarAjuste(ajuste)
}

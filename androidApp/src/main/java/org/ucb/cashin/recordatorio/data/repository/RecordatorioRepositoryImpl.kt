package org.ucb.cashin.recordatorio.data.repository

import org.ucb.cashin.recordatorio.data.datasource.AjustesRecordatorioRoomDataSource
import android.content.Context
import org.ucb.cashin.recordatorio.domain.model.EstadoRecordatorio
import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.reglas.HORA_POR_DEFECTO
import java.time.LocalDate

class RecordatorioRepositoryImpl(private val local: AjustesRecordatorioRoomDataSource) : RecordatorioRepository {
    override suspend fun leer(): EstadoRecordatorio = local.leer().let {
        EstadoRecordatorio(it.ajuste(), it.ultimaAnotacion?.let(LocalDate::ofEpochDay), it.racha)
    }

    override suspend fun guardarAjuste(ajuste: AjusteRecordatorio) = local.guardarAjuste(ajuste)
    override suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) =
        local.conocer(ultimaAnotacion?.toEpochDay(), racha)
}

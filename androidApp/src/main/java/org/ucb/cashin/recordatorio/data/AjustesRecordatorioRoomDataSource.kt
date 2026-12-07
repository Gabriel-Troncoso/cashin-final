package org.ucb.cashin.recordatorio.data

import android.content.Context
import org.ucb.cashin.recordatorio.domain.EstadoRecordatorio
import org.ucb.cashin.recordatorio.domain.RecordatorioRepository
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.reglas.HORA_POR_DEFECTO
import java.time.LocalDate

class AjustesRecordatorioRoomDataSource(
    private val dao: AjusteRecordatorioDao,
    private val contexto: Context,
) {
    suspend fun leer(): AjusteRecordatorioEntity {
        dao.leer()?.let { return it }
        // Importación única al crear la fila. Las escrituras posteriores van a Room.
        val previo = contexto.getSharedPreferences("recordatorio", Context.MODE_PRIVATE)
        dao.inicializar(
            AjusteRecordatorioEntity(
                activo = previo.getBoolean("activo", false),
                hora = previo.getInt("hora", HORA_POR_DEFECTO),
                minuto = previo.getInt("minuto", 0),
                soloLaborables = previo.getBoolean("solo_laborables", false),
                ultimaAnotacion = previo.getLong("ultima_anotacion", Long.MIN_VALUE)
                    .takeUnless { it == Long.MIN_VALUE },
                racha = previo.getInt("racha", 0),
            ),
        )
        return checkNotNull(dao.leer())
    }

    suspend fun guardarAjuste(ajuste: AjusteRecordatorio) {
        leer()
        dao.guardarAjuste(ajuste.activo, ajuste.hora, ajuste.minuto, ajuste.soloLaborables)
    }

    suspend fun conocer(dia: Long?, racha: Int) {
        leer()
        dao.guardarActividad(dia, racha)
    }
}

class RecordatorioRepositoryImpl(private val local: AjustesRecordatorioRoomDataSource) : RecordatorioRepository {
    override suspend fun leer(): EstadoRecordatorio = local.leer().let {
        EstadoRecordatorio(it.ajuste(), it.ultimaAnotacion?.let(LocalDate::ofEpochDay), it.racha)
    }

    override suspend fun guardarAjuste(ajuste: AjusteRecordatorio) = local.guardarAjuste(ajuste)
    override suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) =
        local.conocer(ultimaAnotacion?.toEpochDay(), racha)
}

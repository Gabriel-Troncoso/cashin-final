package org.ucb.cashin.recordatorio.domain.model

import org.ucb.cashin.reglas.AjusteRecordatorio
import java.time.LocalDate

data class EstadoRecordatorio(val ajuste: AjusteRecordatorio, val ultimaAnotacion: LocalDate?, val racha: Int)

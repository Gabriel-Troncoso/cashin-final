package org.ucb.cashin.recordatorio.presentation.state

/** Acciones que la pantalla del recordatorio envía al ViewModel. */
sealed interface RecordatorioEvent {
    data class Activo(val valor: Boolean) : RecordatorioEvent
    data class Hora(val hora: Int, val minuto: Int) : RecordatorioEvent
    data class Laborables(val valor: Boolean) : RecordatorioEvent
    data object RevisarPermiso : RecordatorioEvent
    data object Guardar : RecordatorioEvent
    data object Cargar : RecordatorioEvent
}

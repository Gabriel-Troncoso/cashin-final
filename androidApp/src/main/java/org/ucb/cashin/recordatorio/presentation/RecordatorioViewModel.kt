package org.ucb.cashin.recordatorio.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.recordatorio.domain.usecase.ObtenerAjusteUseCase
import org.ucb.cashin.recordatorio.domain.usecase.GuardarAjusteUseCase
import org.ucb.cashin.recordatorio.domain.repository.ProgramadorRecordatorio

data class RecordatorioUiState(
    val ajuste: AjusteRecordatorio = AjusteRecordatorio(),
    val sinPermiso: Boolean = false,
    val guardado: Boolean = false,
    val ocupado: Boolean = false,
    val error: Boolean = false,
)

sealed interface RecordatorioEvent {
    data class Activo(val valor: Boolean) : RecordatorioEvent
    data class Hora(val hora: Int, val minuto: Int) : RecordatorioEvent
    data class Laborables(val valor: Boolean) : RecordatorioEvent
    data object RevisarPermiso : RecordatorioEvent
    data object Guardar : RecordatorioEvent
    data object Cargar : RecordatorioEvent
}

class RecordatorioViewModel(
    private val obtener: ObtenerAjusteUseCase,
    private val guardar: GuardarAjusteUseCase,
    private val local: ProgramadorRecordatorio,
) : ViewModel() {
    private val estado = MutableStateFlow(RecordatorioUiState())
    val uiState = estado.asStateFlow()

    init { procesar(RecordatorioEvent.Cargar) }

    fun procesar(evento: RecordatorioEvent) {
        when (evento) {
            RecordatorioEvent.RevisarPermiso -> estado.update {
                it.copy(sinPermiso = it.ajuste.activo && !local.puedeNotificar())
            }
            else -> {
                if (estado.value.ocupado) return
                when (evento) {
                    is RecordatorioEvent.Activo -> estado.update { it.copy(ajuste = it.ajuste.copy(activo = evento.valor)) }
                    is RecordatorioEvent.Hora -> estado.update {
                        it.copy(ajuste = it.ajuste.copy(hora = evento.hora, minuto = evento.minuto))
                    }
                    is RecordatorioEvent.Laborables -> estado.update {
                        it.copy(ajuste = it.ajuste.copy(soloLaborables = evento.valor))
                    }
                    RecordatorioEvent.Cargar -> ejecutar {
                        val ajuste = obtener()
                        estado.update { it.copy(ajuste = ajuste, sinPermiso = ajuste.activo && !local.puedeNotificar()) }
                    }
                    RecordatorioEvent.Guardar -> ejecutar {
                        guardar(estado.value.ajuste)
                        local.programar()
                        estado.update { it.copy(guardado = true) }
                    }
                    RecordatorioEvent.RevisarPermiso -> Unit
                }
            }
        }
    }

    private fun ejecutar(operacion: suspend () -> Unit) {
        estado.update { it.copy(ocupado = true, error = false) }
        viewModelScope.launch {
            try {
                operacion()
            } catch (cancelacion: CancellationException) {
                throw cancelacion
            } catch (_: Exception) {
                estado.update { it.copy(error = true) }
            } finally {
                estado.update { it.copy(ocupado = false) }
            }
        }
    }
}

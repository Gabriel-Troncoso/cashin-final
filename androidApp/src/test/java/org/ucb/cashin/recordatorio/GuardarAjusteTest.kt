package org.ucb.cashin.recordatorio

import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.ucb.cashin.recordatorio.domain.model.*
import org.ucb.cashin.recordatorio.domain.repository.*
import org.ucb.cashin.recordatorio.domain.usecase.*
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.presentacion.efectosDe
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioEffect
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioEvent
import org.ucb.cashin.recordatorio.presentation.viewmodel.RecordatorioViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class GuardarAjusteTest {
    @Test fun guardaHoraYSoloLaborables() = runTest {
        val repo = Repositorio()
        val seleccionado = AjusteRecordatorio(true, 6, 45, true)
        GuardarAjusteUseCase(repo)(seleccionado)
        assertEquals(seleccionado, ObtenerAjusteUseCase(repo)())
    }

    @Test fun elViewModelReprogramaLuegoDeGuardar() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = Repositorio()
            var programado: AjusteRecordatorio? = null
            val programador = object : ProgramadorRecordatorio {
                override fun puedeNotificar() = true
                override suspend fun programar() { programado = repo.ajuste }
            }
            val vm = RecordatorioViewModel(ObtenerAjusteUseCase(repo), GuardarAjusteUseCase(repo), programador)
            val efectos = efectosDe(vm.effect)
            assertTrue(vm.uiState.value.ocupado)
            advanceUntilIdle()
            vm.emitEvent(RecordatorioEvent.Activo(true))
            vm.emitEvent(RecordatorioEvent.Hora(7, 30))
            vm.emitEvent(RecordatorioEvent.Guardar)
            advanceUntilIdle()
            assertEquals(AjusteRecordatorio(true, 7, 30), programado)
            assertEquals(listOf(RecordatorioEffect.Guardado), efectos)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class Repositorio : RecordatorioRepository {
        var ajuste = AjusteRecordatorio()
        override suspend fun leer() = EstadoRecordatorio(ajuste, null, 0)
        override suspend fun guardarAjuste(ajuste: AjusteRecordatorio) { this.ajuste = ajuste }
        override suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) = Unit
    }
}

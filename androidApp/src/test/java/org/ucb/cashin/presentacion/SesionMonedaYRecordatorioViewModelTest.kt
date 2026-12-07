package org.ucb.cashin.presentacion

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.ucb.cashin.auth.domain.model.EstadoSesion
import org.ucb.cashin.auth.domain.usecase.ObservarSesionUseCase
import org.ucb.cashin.auth.presentation.viewmodel.SesionViewModel
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.moneda.domain.model.ConversionMoneda
import org.ucb.cashin.moneda.domain.usecase.ObtenerConversionMonedaUseCase
import org.ucb.cashin.moneda.presentation.state.MonedaEvent
import org.ucb.cashin.moneda.presentation.viewmodel.MonedaViewModel
import org.ucb.cashin.recordatorio.domain.model.EstadoRecordatorio
import org.ucb.cashin.recordatorio.domain.repository.ProgramadorRecordatorio
import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import org.ucb.cashin.recordatorio.domain.usecase.GuardarAjusteUseCase
import org.ucb.cashin.recordatorio.domain.usecase.ObtenerAjusteUseCase
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioEvent
import org.ucb.cashin.recordatorio.presentation.viewmodel.RecordatorioViewModel
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.tipocambio.domain.model.TipoCambio
import org.ucb.cashin.tipocambio.domain.repository.TipoCambioRepository
import java.math.BigDecimal
import java.time.LocalDate

@OptIn(ExperimentalCoroutinesApi::class)
class SesionMonedaYRecordatorioViewModelTest {
    @get:Rule val main = ReglaMain()

    // ---------------------------------------------------------------- Sesión

    @Test fun sesionSigueLoQueDiceFirebase() = runTest {
        val sesion = MutableStateFlow(EstadoSesion.CARGANDO)
        val vm = SesionViewModel(ObservarSesionUseCase(AuthFalso().apply { estadoSesion = sesion }))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.uiState.collect {} }
        advanceUntilIdle()
        assertEquals(EstadoSesion.CARGANDO, vm.uiState.value.estado)

        sesion.value = EstadoSesion.CON_SESION
        advanceUntilIdle()
        assertEquals(EstadoSesion.CON_SESION, vm.uiState.value.estado)

        sesion.value = EstadoSesion.SIN_SESION
        advanceUntilIdle()
        assertEquals(EstadoSesion.SIN_SESION, vm.uiState.value.estado)
    }

    // ---------------------------------------------------------------- Moneda

    private class TipoCambioFijo(private val tasa: Double) : TipoCambioRepository {
        override suspend fun obtener() = TipoCambio(tasa, actualizadoEn = 0L)
    }

    private fun monedaVm(moneda: Moneda) = MonedaViewModel(
        ObtenerConversionMonedaUseCase(
            PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Ana", moneda = moneda))),
            TipoCambioFijo(6.96),
        ),
    )

    @Test fun monedaEmpiezaEnBolivianosHastaCargar() {
        assertEquals(ConversionMoneda(), monedaVm(Moneda.USD).uiState.value.conversion)
    }

    @Test fun monedaCargaDolaresConElTipoDeCambio() = runTest {
        val vm = monedaVm(Moneda.USD)
        vm.emitEvent(MonedaEvent.Cargar)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.conversion.enDolares)
        assertEquals(BigDecimal.valueOf(6.96), vm.uiState.value.conversion.bolivianosPorDolar)
    }

    @Test fun monedaVuelveABolivianosSiElPerfilCambia() = runTest {
        val perfil = PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Ana", moneda = Moneda.USD)))
        val vm = MonedaViewModel(ObtenerConversionMonedaUseCase(perfil, TipoCambioFijo(6.96)))
        vm.emitEvent(MonedaEvent.Cargar)
        advanceUntilIdle()
        perfil.perfil = Result.success(Perfil(id = "u1", nombre = "Ana", moneda = Moneda.BOB))
        vm.emitEvent(MonedaEvent.Cargar)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.conversion.enDolares)
    }

    // ---------------------------------------------------------------- Recordatorio

    private class Ajustes(var ajuste: AjusteRecordatorio = AjusteRecordatorio(), var fallar: Boolean = false) : RecordatorioRepository {
        override suspend fun leer(): EstadoRecordatorio {
            if (fallar) error("falla de prueba")
            return EstadoRecordatorio(ajuste, null, 0)
        }
        override suspend fun guardarAjuste(ajuste: AjusteRecordatorio) { this.ajuste = ajuste }
        override suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) = Unit
    }

    private class Programador(var permiso: Boolean) : ProgramadorRecordatorio {
        override fun puedeNotificar() = permiso
        override suspend fun programar() = Unit
    }

    private fun recordatorioVm(ajustes: Ajustes, programador: Programador) =
        RecordatorioViewModel(ObtenerAjusteUseCase(ajustes), GuardarAjusteUseCase(ajustes), programador)

    @Test fun recordatorioAvisaQueFaltaElPermiso() = runTest {
        val vm = recordatorioVm(Ajustes(AjusteRecordatorio(activo = true)), Programador(permiso = false))
        advanceUntilIdle()
        assertTrue(vm.uiState.value.sinPermiso)
    }

    @Test fun recordatorioQuitaElAvisoAlDarElPermiso() = runTest {
        val programador = Programador(permiso = false)
        val vm = recordatorioVm(Ajustes(AjusteRecordatorio(activo = true)), programador)
        advanceUntilIdle()
        programador.permiso = true
        vm.emitEvent(RecordatorioEvent.RevisarPermiso)
        assertFalse(vm.uiState.value.sinPermiso)
    }

    @Test fun recordatorioMarcaErrorSiNoSePuedeLeer() = runTest {
        val vm = recordatorioVm(Ajustes(fallar = true), Programador(permiso = true))
        advanceUntilIdle()
        assertTrue(vm.uiState.value.error)
        assertFalse(vm.uiState.value.ocupado)
    }

    @Test fun recordatorioCambiaHoraYDiasSinGuardarTodavia() = runTest {
        val ajustes = Ajustes()
        val vm = recordatorioVm(ajustes, Programador(permiso = true))
        advanceUntilIdle()
        vm.emitEvent(RecordatorioEvent.Hora(21, 15))
        vm.emitEvent(RecordatorioEvent.Laborables(true))
        assertEquals(AjusteRecordatorio(hora = 21, minuto = 15, soloLaborables = true), vm.uiState.value.ajuste)
        assertEquals(AjusteRecordatorio(), ajustes.ajuste)
    }
}

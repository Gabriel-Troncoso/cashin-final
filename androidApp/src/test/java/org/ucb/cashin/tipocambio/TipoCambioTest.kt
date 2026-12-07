package org.ucb.cashin.tipocambio

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.*
import org.junit.Test
import org.ucb.cashin.tipocambio.data.datasource.*
import org.ucb.cashin.tipocambio.data.repository.*
import org.ucb.cashin.tipocambio.domain.model.*
import org.ucb.cashin.tipocambio.domain.repository.*
import org.ucb.cashin.tipocambio.domain.usecase.*
import org.ucb.cashin.tipocambio.presentation.viewmodel.TipoCambioViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class TipoCambioTest {
    private val tasa = TipoCambio(7.15, 1_800_000_000)
    private val dto = TipoCambioDto("success", "USD", tasa.actualizadoEn, mapOf("BOB" to tasa.bolivianos))

    @Test fun convierteLaTasaDeBolivia() {
        assertEquals(tasa, dto.toModel())
    }

    @Test fun rechazaRespuestaSinBolivianos() {
        assertThrows(IllegalArgumentException::class.java) { dto.copy(rates = emptyMap()).toModel() }
    }

    @Test fun usaCacheCuandoFallaLaRed() = runTest {
        val local = Cache()
        val guardar = TipoCambioRepositoryImpl({ dto }, local)
        assertEquals(tasa, guardar.obtener())
        val fueraDeLinea = TipoCambioRepositoryImpl({ throw IOException("sin conexión") }, local)
        assertEquals(tasa.copy(desdeCache = true), ObtenerTipoCambioUseCase(fueraDeLinea)())
    }

    @Test fun viewModelExponeCargaYResultado() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val vm = TipoCambioViewModel(ObtenerTipoCambioUseCase(TipoCambioRepositoryImpl({ dto }, Cache())))
            assertTrue(vm.uiState.value.cargando)
            advanceUntilIdle()
            assertEquals(tasa, vm.uiState.value.tasa)
            assertFalse(vm.uiState.value.cargando)
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test fun viewModelMuestraErrorSinCache() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = TipoCambioRepositoryImpl({ throw IOException("sin conexión") }, Cache())
            val vm = TipoCambioViewModel(ObtenerTipoCambioUseCase(repo))
            advanceUntilIdle()
            assertTrue(vm.uiState.value.error)
            assertNull(vm.uiState.value.tasa)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class Cache : TipoCambioLocalDataSource {
        private var tasa: TipoCambio? = null
        override suspend fun leer() = tasa?.copy(desdeCache = true)
        override suspend fun guardar(tasa: TipoCambio) { this.tasa = tasa }
    }
}

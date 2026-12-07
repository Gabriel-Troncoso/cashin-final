package org.ucb.cashin.metas

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.metas.domain.usecase.ListarMetasUseCase
import org.ucb.cashin.metas.presentation.state.MetasEffect
import org.ucb.cashin.metas.presentation.state.MetasEvent
import org.ucb.cashin.metas.presentation.viewmodel.MetasViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class MetasViewModelTest {
    @Test
    fun cargaListaVaciaYEmiteLaNavegacion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val modelo = MetasViewModel(ListarMetasUseCase { Result.success(emptyList()) })
            modelo.emitEvent(MetasEvent.Cargar)
            advanceUntilIdle()
            assertFalse(modelo.uiState.value.cargando)
            assertTrue(modelo.uiState.value.sinMetas)

            modelo.emitEvent(MetasEvent.NuevaMeta)
            assertEquals(MetasEffect.NuevaMeta, modelo.effect.first())
        } finally {
            Dispatchers.resetMain()
        }
    }

    @Test
    fun publicaElErrorCuandoFallaLaLectura() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val modelo = MetasViewModel(ListarMetasUseCase { Result.failure(IllegalStateException()) })
            modelo.emitEvent(MetasEvent.Cargar)
            advanceUntilIdle()
            assertFalse(modelo.uiState.value.cargando)
            assertEquals(ErrorApp.DESCONOCIDO, modelo.uiState.value.error)
        } finally {
            Dispatchers.resetMain()
        }
    }
}

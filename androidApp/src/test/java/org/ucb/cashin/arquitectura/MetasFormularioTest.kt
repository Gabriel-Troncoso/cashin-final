package org.ucb.cashin.arquitectura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.*
import org.junit.Test
import org.junit.Assert.*
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.metas.domain.usecase.MetaUseCases
import org.ucb.cashin.metas.presentation.state.NuevaMetaEffect
import org.ucb.cashin.metas.presentation.state.NuevaMetaEvent
import org.ucb.cashin.metas.presentation.viewmodel.NuevaMetaViewModel
import org.ucb.cashin.core.model.ErrorApp
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class MetasFormularioTest {
    @Test fun validaYGuardaMetaNuevaPorElContrato() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var guardada: NuevaMeta? = null
            val repo = object : FakeMeta() {
                override suspend fun crear(nueva: NuevaMeta): Result<Meta> {
                    guardada = nueva
                    return Result.success(Meta("m1", "u1", nueva.nombre, nueva.descripcion, nueva.montoObjetivo))
                }
            }
            val vm = NuevaMetaViewModel(MetaUseCases(repo))
            val efectos = mutableListOf<NuevaMetaEffect>()
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effect.collect { efectos += it } }
            vm.emitEvent(NuevaMetaEvent.Guardar)
            assertTrue(vm.uiState.value.hayErrores)
            assertNull(guardada)
            vm.emitEvent(NuevaMetaEvent.CambiarNombre(" Viaje "))
            vm.emitEvent(NuevaMetaEvent.CambiarMonto("100"))
            vm.emitEvent(NuevaMetaEvent.CambiarDescripcion(" Vacaciones "))
            vm.emitEvent(NuevaMetaEvent.Guardar)
            advanceUntilIdle()
            assertEquals("Viaje", guardada?.nombre)
            assertEquals(BigDecimal("100"), guardada?.montoObjetivo)
            assertEquals(listOf(NuevaMetaEffect.Guardada("m1")), efectos)
        } finally { Dispatchers.resetMain() }
    }
    @Test fun edicionCargaDatosYConservaFormularioSiFallaElGuardado() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            var idActualizado: String? = null
            val repo = object : FakeMeta() {
                override suspend fun obtener(metaId: String) = Result.success(Meta(metaId,"u1","Viaje","Vacaciones",BigDecimal("200")))
                override suspend fun actualizar(metaId: String, cambios: NuevaMeta): Result<Meta> {
                    idActualizado = metaId
                    return Result.failure(IllegalStateException())
                }
            }
            val vm = NuevaMetaViewModel(MetaUseCases(repo), "m2")
            advanceUntilIdle()
            assertEquals("Viaje", vm.uiState.value.nombre)
            vm.emitEvent(NuevaMetaEvent.CambiarNombre("Otro viaje"))
            vm.emitEvent(NuevaMetaEvent.Guardar)
            advanceUntilIdle()
            assertEquals("m2", idActualizado)
            assertEquals("Otro viaje", vm.uiState.value.nombre)
            assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
            assertFalse(vm.uiState.value.guardando)
        } finally { Dispatchers.resetMain() }
    }
}

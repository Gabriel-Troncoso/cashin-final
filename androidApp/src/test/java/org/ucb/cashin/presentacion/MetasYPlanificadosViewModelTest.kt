package org.ucb.cashin.presentacion

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.ucb.cashin.R
import org.ucb.cashin.categorias.domain.usecase.CategoriaUseCases
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.metas.domain.usecase.MetaUseCases
import org.ucb.cashin.metas.presentation.state.DetalleMetaEffect
import org.ucb.cashin.metas.presentation.state.DetalleMetaEvent
import org.ucb.cashin.metas.presentation.viewmodel.DetalleMetaViewModel
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.Frecuencia
import org.ucb.cashin.model.MedioPago
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.RegistroPlanificado
import org.ucb.cashin.model.TipoAporte
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.planificados.domain.usecase.PlanificadoUseCases
import org.ucb.cashin.planificados.presentation.state.NuevoPlanificadoEffect
import org.ucb.cashin.planificados.presentation.state.NuevoPlanificadoEvent
import org.ucb.cashin.planificados.presentation.state.PlanificadosEffect
import org.ucb.cashin.planificados.presentation.state.PlanificadosEvent
import org.ucb.cashin.planificados.presentation.viewmodel.NuevoPlanificadoViewModel
import org.ucb.cashin.planificados.presentation.viewmodel.PlanificadosViewModel
import java.math.BigDecimal
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class MetasYPlanificadosViewModelTest {
    @get:Rule val main = ReglaMain()

    private val hoy = Formato.hoy()

    // ---------- Detalle de meta

    private fun avance(ahorrado: String, estado: EstadoMeta = EstadoMeta.ACTIVA) = AvanceMeta(
        metaId = "m1", usuarioId = "u1", nombre = "Celular", montoObjetivo = BigDecimal("1000"),
        estado = estado, totalAhorrado = BigDecimal(ahorrado),
    )

    private fun detalleVm(repo: MetaFalsa) = DetalleMetaViewModel(MetaUseCases(repo), "m1")

    @Test fun detalleMetaCargaElAvance() = runTest {
        val repo = MetaFalsa().apply { avance = Result.success(avance("300")) }
        val vm = detalleVm(repo)

        vm.emitEvent(DetalleMetaEvent.Cargar)
        advanceUntilIdle()

        assertEquals("Celular", vm.uiState.value.avance?.nombre)
        assertFalse(vm.uiState.value.cargando)
        assertFalse(vm.uiState.value.completada)
    }

    @Test fun detalleMetaNoDejaRetirarMasDeLoAhorrado() = runTest {
        val repo = MetaFalsa().apply { avance = Result.success(avance("300")) }
        val vm = detalleVm(repo)
        vm.emitEvent(DetalleMetaEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(DetalleMetaEvent.AbrirDialogo(TipoAporte.RETIRO))
        vm.emitEvent(DetalleMetaEvent.CambiarMontoAporte("500"))
        vm.emitEvent(DetalleMetaEvent.GuardarAporte)
        advanceUntilIdle()

        assertEquals(R.string.metas_error_retiro, vm.uiState.value.errorMontoAporte)
        assertNull(repo.aporteAnotado)
    }

    @Test fun detalleMetaAnotaUnAhorroYCierraElDialogo() = runTest {
        val repo = MetaFalsa().apply { avance = Result.success(avance("300")) }
        val vm = detalleVm(repo)
        vm.emitEvent(DetalleMetaEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(DetalleMetaEvent.AbrirDialogo(TipoAporte.AHORRO))
        vm.emitEvent(DetalleMetaEvent.CambiarMontoAporte("150"))
        vm.emitEvent(DetalleMetaEvent.CambiarNotaAporte("  Sueldo  "))
        vm.emitEvent(DetalleMetaEvent.GuardarAporte)
        advanceUntilIdle()

        assertEquals(0, BigDecimal("150").compareTo(repo.aporteAnotado?.monto))
        assertEquals("Sueldo", repo.aporteAnotado?.nota)
        assertEquals(hoy, repo.aporteAnotado?.fecha)
        assertNull(vm.uiState.value.dialogoTipo)
    }

    @Test fun detalleMetaCelebraAlCompletarla() = runTest {
        val repo = MetaFalsa().apply { avance = Result.success(avance("1000")) }
        val vm = detalleVm(repo)
        vm.emitEvent(DetalleMetaEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(DetalleMetaEvent.Completar)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.recienCompletada)
        assertFalse(vm.uiState.value.avisoNoLlega)
    }

    @Test fun detalleMetaCanceladaVuelveAtrasConUnEfecto() = runTest {
        val repo = MetaFalsa().apply { avance = Result.success(avance("300")) }
        val vm = detalleVm(repo)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(DetalleMetaEvent.Editar)
        vm.emitEvent(DetalleMetaEvent.Cancelar)
        advanceUntilIdle()

        assertEquals(EstadoMeta.CANCELADA, repo.estadoNuevo)
        assertEquals(listOf(DetalleMetaEffect.NavegarAEditar, DetalleMetaEffect.Cancelada), efectos)
    }

    // ---------- Pagos e ingresos esperados

    private val vivienda = Categoria("c-vivienda", null, "Vivienda", TipoRegistro.GASTO)

    private fun planificado(id: String, fecha: java.time.LocalDate) = RegistroPlanificado(
        id = id, usuarioId = "u1", categoriaId = vivienda.id, tipo = TipoRegistro.GASTO, nombre = "Alquiler",
        monto = BigDecimal("1500"), frecuencia = Frecuencia.MENSUAL, proximaFecha = fecha,
    )

    private fun planificadosVm(repo: PlanificadoFalso) =
        PlanificadosViewModel(PlanificadoUseCases(repo), CategoriaUseCases(CategoriaFalsa(Result.success(listOf(vivienda)))))

    @Test fun planificadosCargaConSuCategoria() = runTest {
        val vm = planificadosVm(PlanificadoFalso(Result.success(listOf(planificado("p1", hoy)))))

        vm.emitEvent(PlanificadosEvent.Cargar)
        advanceUntilIdle()

        val lista = vm.uiState.value.planificados
        assertEquals(1, lista.size)
        assertEquals("Vivienda", lista.first().categoria?.nombre)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun planificadosAvisaConUnEfectoAlAnotarElPago() = runTest {
        val repo = PlanificadoFalso(Result.success(listOf(planificado("p1", hoy))))
        repo.pago = Result.success(
            Registro(
                id = "r1", usuarioId = "u1", categoriaId = vivienda.id, tipo = TipoRegistro.GASTO,
                monto = BigDecimal("1500"), fechaHora = Instant.now(),
            ),
        )
        val vm = planificadosVm(repo)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(PlanificadosEvent.RegistrarPago(planificado("p1", hoy)))
        advanceUntilIdle()

        assertEquals(listOf<PlanificadosEffect>(PlanificadosEffect.PagoAnotado(TipoRegistro.GASTO)), efectos)
        assertNull(vm.uiState.value.procesandoId)
    }

    @Test fun planificadosAvisaSiElPeriodoYaEstabaAnotado() = runTest {
        val repo = PlanificadoFalso(Result.success(listOf(planificado("p1", hoy)))).apply { pago = Result.success(null) }
        val vm = planificadosVm(repo)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(PlanificadosEvent.RegistrarPago(planificado("p1", hoy)))
        advanceUntilIdle()

        assertEquals(R.string.planificados_ya_estaba_anotado, vm.uiState.value.avisoAccion)
        assertTrue(efectos.isEmpty())
    }

    @Test fun planificadosNoMarcaUnPagoQueTodaviaNoToca() = runTest {
        val repo = PlanificadoFalso()
        val vm = planificadosVm(repo)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(PlanificadosEvent.RegistrarPago(planificado("p1", hoy.plusMonths(2))))
        advanceUntilIdle()

        assertTrue(efectos.isEmpty())
        assertNull(vm.uiState.value.procesandoId)
    }

    @Test fun planificadosQuitaYNavegaConEfectos() = runTest {
        val repo = PlanificadoFalso()
        val vm = planificadosVm(repo)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(PlanificadosEvent.Quitar(planificado("p1", hoy)))
        vm.emitEvent(PlanificadosEvent.Nuevo)
        vm.emitEvent(PlanificadosEvent.Volver)
        advanceUntilIdle()

        assertEquals("p1", repo.quitado)
        assertEquals(listOf(PlanificadosEffect.NavegarANuevo, PlanificadosEffect.NavegarAtras), efectos)
    }

    // ---------- Nuevo pago o ingreso esperado

    private fun nuevoVm(repo: PlanificadoFalso) =
        NuevoPlanificadoViewModel(PlanificadoUseCases(repo), CategoriaUseCases(CategoriaFalsa(Result.success(listOf(vivienda)))))

    @Test fun nuevoPlanificadoMarcaTodoLoQueFalta() = runTest {
        val repo = PlanificadoFalso()
        val vm = nuevoVm(repo)

        vm.emitEvent(NuevoPlanificadoEvent.Guardar)

        val estado = vm.uiState.value
        assertEquals(R.string.validacion_tipo, estado.errorTipo)
        assertEquals(R.string.planificados_error_nombre, estado.errorNombre)
        assertEquals(R.string.validacion_monto, estado.errorMonto)
        assertEquals(R.string.validacion_medio_pago, estado.errorMedioPago)
        assertEquals(R.string.validacion_frecuencia, estado.errorFrecuencia)
        assertEquals(R.string.validacion_fecha, estado.errorFecha)
        // Sin tipo no se muestran categorías: basta con el error del tipo.
        assertNull(estado.errorCategoria)
        assertNull(repo.creado)
    }

    @Test fun nuevoPlanificadoCargaCategoriasAlElegirTipoYGuarda() = runTest {
        val repo = PlanificadoFalso()
        val vm = nuevoVm(repo)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(NuevoPlanificadoEvent.CambiarTipo(TipoRegistro.GASTO))
        advanceUntilIdle()
        assertEquals(listOf("Vivienda"), vm.uiState.value.categorias.map { it.nombre })

        vm.emitEvent(NuevoPlanificadoEvent.CambiarNombre(" Alquiler "))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarMonto("1500"))
        vm.emitEvent(NuevoPlanificadoEvent.ElegirCategoria(vivienda))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarMedioPago(MedioPago.QR))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarFrecuencia(Frecuencia.MENSUAL))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarFecha(hoy.plusDays(3)))
        vm.emitEvent(NuevoPlanificadoEvent.Guardar)
        advanceUntilIdle()

        assertEquals("Alquiler", repo.creado?.nombre)
        assertEquals(vivienda.id, repo.creado?.categoriaId)
        assertEquals(MedioPago.QR, repo.creado?.medioPago)
        assertEquals(listOf<NuevoPlanificadoEffect>(NuevoPlanificadoEffect.Guardado), efectos)
    }

    @Test fun nuevoPlanificadoRechazaUnaFechaPasada() = runTest {
        val vm = nuevoVm(PlanificadoFalso())
        vm.emitEvent(NuevoPlanificadoEvent.CambiarFecha(hoy.minusDays(1)))

        vm.emitEvent(NuevoPlanificadoEvent.Guardar)

        assertEquals(R.string.planificados_error_fecha_pasada, vm.uiState.value.errorFecha)
    }

    @Test fun nuevoPlanificadoMuestraElErrorSiFallaElGuardado() = runTest {
        val repo = PlanificadoFalso().apply { creacion = falla }
        val vm = nuevoVm(repo)
        val efectos = efectosDe(vm.effect)
        vm.emitEvent(NuevoPlanificadoEvent.CambiarTipo(TipoRegistro.GASTO))
        advanceUntilIdle()

        vm.emitEvent(NuevoPlanificadoEvent.CambiarNombre("Alquiler"))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarMonto("1500"))
        vm.emitEvent(NuevoPlanificadoEvent.ElegirCategoria(vivienda))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarMedioPago(MedioPago.EFECTIVO))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarFrecuencia(Frecuencia.UNICA))
        vm.emitEvent(NuevoPlanificadoEvent.CambiarFecha(hoy))
        vm.emitEvent(NuevoPlanificadoEvent.Guardar)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
        assertFalse(vm.uiState.value.guardando)
        assertTrue(efectos.isEmpty())
    }
}

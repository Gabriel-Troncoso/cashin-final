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
import org.ucb.cashin.categorias.domain.usecase.CategoriaUseCases
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.core.util.ZONA_BOLIVIA
import org.ucb.cashin.inicio.domain.usecase.ResumenUseCases
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.planificados.domain.usecase.PlanificadoUseCases
import org.ucb.cashin.registros.domain.usecase.RegistroUseCases
import org.ucb.cashin.registros.presentation.state.FiltroPeriodo
import org.ucb.cashin.registros.presentation.state.FiltroTipo
import org.ucb.cashin.registros.presentation.state.HistorialEffect
import org.ucb.cashin.registros.presentation.state.HistorialEvent
import org.ucb.cashin.registros.presentation.viewmodel.HistorialViewModel
import org.ucb.cashin.reportes.domain.usecase.ReporteUseCases
import org.ucb.cashin.reportes.presentation.state.ReportesEffect
import org.ucb.cashin.reportes.presentation.state.ReportesEvent
import org.ucb.cashin.reportes.presentation.state.VistaReporte
import org.ucb.cashin.reportes.presentation.viewmodel.ReportesViewModel
import java.math.BigDecimal
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class HistorialYReportesViewModelTest {
    @get:Rule val main = ReglaMain()

    private val hoy = Formato.hoy()
    private val comida = Categoria("c-comida", null, "Comida", TipoRegistro.GASTO)
    private val pasajes = Categoria("c-pasajes", null, "Pasajes", TipoRegistro.GASTO)
    private val sueldo = Categoria("c-sueldo", null, "Sueldo", TipoRegistro.INGRESO)

    private fun registro(id: String, categoria: Categoria, monto: String, fecha: LocalDate = hoy) = Registro(
        id = id, usuarioId = "u1", categoriaId = categoria.id, tipo = categoria.tipo, monto = BigDecimal(monto),
        fechaHora = fecha.atTime(12, 0).atZone(ZONA_BOLIVIA).toInstant(),
    )

    // ---------- Historial

    private fun historialVm(registros: RegistroFalso, categorias: CategoriaFalsa = CategoriaFalsa(Result.success(listOf(comida, pasajes, sueldo)))) =
        HistorialViewModel(RegistroUseCases(registros), CategoriaUseCases(categorias))

    private val tresRegistros = Result.success(
        listOf(
            registro("r1", comida, "25"),
            registro("r2", pasajes, "3"),
            registro("r3", sueldo, "3000"),
        ),
    )

    @Test fun historialCargaYAgrupaLasAnotacionesDelDia() = runTest {
        val vm = historialVm(RegistroFalso(tresRegistros))

        vm.emitEvent(HistorialEvent.Cargar)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertTrue(estado.hayAnotaciones)
        assertFalse(estado.cargando)
        assertEquals(1, estado.dias.size)
        assertEquals(3, estado.dias.first().registros.size)
        assertEquals(YearMonth.from(hoy), estado.mes)
        assertEquals(1, estado.cantidadDe(TipoRegistro.GASTO, YearMonth.from(hoy), comida.id))
    }

    @Test fun historialFiltraPorTipoYCategoria() = runTest {
        val vm = historialVm(RegistroFalso(tresRegistros))
        vm.emitEvent(HistorialEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(HistorialEvent.CambiarFiltro(FiltroTipo.GASTOS))
        assertEquals(2, vm.uiState.value.dias.sumOf { it.registros.size })
        assertEquals(listOf("Comida", "Pasajes"), vm.uiState.value.categoriasDisponibles.map { it.nombre })

        vm.emitEvent(HistorialEvent.CambiarCategoria(pasajes.id))
        assertEquals(listOf("r2"), vm.uiState.value.dias.flatMap { d -> d.registros.map { it.registro.id } })

        // Al pasar a ingresos, la categoría de gastos ya no aplica y se vuelve a "todas".
        vm.emitEvent(HistorialEvent.CambiarFiltro(FiltroTipo.INGRESOS))
        assertNull(vm.uiState.value.categoriaId)
        assertEquals(listOf("r3"), vm.uiState.value.dias.flatMap { d -> d.registros.map { it.registro.id } })
    }

    @Test fun historialOrdenaUnRangoAlReves() = runTest {
        val vm = historialVm(RegistroFalso(tresRegistros))
        vm.emitEvent(HistorialEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(HistorialEvent.CambiarRango(hoy, hoy.minusDays(10)))

        val estado = vm.uiState.value
        assertEquals(FiltroPeriodo.PERSONALIZADO, estado.periodo)
        assertEquals(hoy.minusDays(10), estado.rango?.desde)
        assertEquals(hoy, estado.rango?.hasta)
    }

    @Test fun historialDesdeReporteDejaPuestosTipoMesYCategoria() = runTest {
        val vm = historialVm(RegistroFalso(tresRegistros))
        vm.emitEvent(HistorialEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(HistorialEvent.FiltrarDesdeReporte(TipoRegistro.GASTO, YearMonth.from(hoy), comida.id))

        val estado = vm.uiState.value
        assertEquals(FiltroTipo.GASTOS, estado.filtro)
        assertEquals(FiltroPeriodo.MES, estado.periodo)
        assertEquals(comida.id, estado.categoriaId)
        assertEquals(BigDecimal("25.00"), estado.resumenFiltro?.total?.setScale(2))
    }

    @Test fun historialMuestraErrorSiNoSeLeenLasCategorias() = runTest {
        val vm = historialVm(RegistroFalso(tresRegistros), CategoriaFalsa(falla))

        vm.emitEvent(HistorialEvent.Cargar)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun historialNavegaConEfectos() = runTest {
        val vm = historialVm(RegistroFalso())
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(HistorialEvent.AbrirRegistro("r1"))
        vm.emitEvent(HistorialEvent.Anotar)
        vm.emitEvent(HistorialEvent.Volver)
        advanceUntilIdle()

        assertEquals(
            listOf(HistorialEffect.NavegarARegistro("r1"), HistorialEffect.NavegarAAnotar, HistorialEffect.NavegarAtras),
            efectos,
        )
    }

    // ---------- Reportes

    private val mes = YearMonth.from(hoy)

    private fun fila(categoria: Categoria, total: String, mesFila: YearMonth = mes) = GastoCategoriaMes(
        usuarioId = "u1", mes = mesFila.atDay(1), categoriaId = categoria.id, nombre = categoria.nombre, total = BigDecimal(total),
    )

    private fun totales(mesFila: YearMonth, gastos: String, ingresos: String) = TotalesMes(
        usuarioId = "u1", mes = mesFila.atDay(1), totalGastos = BigDecimal(gastos), totalIngresos = BigDecimal(ingresos), cantidadRegistros = 3,
    )

    private fun reportesVm(resumen: ResumenFalso, reporte: ReporteFalso = ReporteFalso()) = ReportesViewModel(
        ResumenUseCases(resumen),
        ReporteUseCases(reporte),
        PlanificadoUseCases(PlanificadoFalso()),
        CategoriaUseCases(CategoriaFalsa(Result.success(listOf(comida, pasajes)))),
    )

    @Test fun reportesArmaLasPorcionesDelMes() = runTest {
        val resumen = ResumenFalso(
            gastos = Result.success(listOf(fila(comida, "75"), fila(pasajes, "25"))),
            historial = Result.success(listOf(totales(mes, "100", "500"))),
        )
        val vm = reportesVm(resumen, ReporteFalso(Result.success(listOf(fila(sueldo, "500")))))

        vm.emitEvent(ReportesEvent.Cargar)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertFalse(estado.cargando)
        assertEquals(listOf("Comida" to 75, "Pasajes" to 25), estado.gastos?.porciones?.map { it.nombre to it.porcentaje })
        assertEquals(0, BigDecimal("500").compareTo(estado.ingresos?.total))
        assertEquals(0, BigDecimal("400").compareTo(estado.meses.last().sobrante))
    }

    @Test fun reportesNoPasaDelMesActualNiAntesDelPrimero() = runTest {
        val resumen = ResumenFalso(historial = Result.success(listOf(totales(mes.minusMonths(1), "10", "0"), totales(mes, "20", "0"))))
        val vm = reportesVm(resumen)
        vm.emitEvent(ReportesEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(ReportesEvent.MesSiguiente)
        assertEquals(mes, vm.uiState.value.mes)

        vm.emitEvent(ReportesEvent.MesAnterior)
        assertEquals(mes.minusMonths(1), vm.uiState.value.mes)
        assertFalse(vm.uiState.value.puedeRetroceder)

        vm.emitEvent(ReportesEvent.MesAnterior)
        assertEquals(mes.minusMonths(1), vm.uiState.value.mes)
    }

    @Test fun reportesEligeYSueltaUnaCategoria() = runTest {
        val vm = reportesVm(ResumenFalso())
        vm.emitEvent(ReportesEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(ReportesEvent.TocarCategoria(comida.id))
        assertEquals(comida.id, vm.uiState.value.seleccionadaId)
        vm.emitEvent(ReportesEvent.TocarCategoria(comida.id))
        assertNull(vm.uiState.value.seleccionadaId)

        vm.emitEvent(ReportesEvent.TocarCategoria(comida.id))
        vm.emitEvent(ReportesEvent.CambiarVista(VistaReporte.INGRESOS))
        assertEquals(VistaReporte.INGRESOS, vm.uiState.value.vista)
        assertNull(vm.uiState.value.seleccionadaId)
    }

    @Test fun reportesMuestraErrorSiFallaLaLectura() = runTest {
        val vm = reportesVm(ResumenFalso(gastos = falla))

        vm.emitEvent(ReportesEvent.Cargar)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun reportesPideVerMovimientosConUnEfecto() = runTest {
        val vm = reportesVm(ResumenFalso())
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(ReportesEvent.VerMovimientos(TipoRegistro.GASTO, mes, comida.id))
        vm.emitEvent(ReportesEvent.Anotar)
        advanceUntilIdle()

        assertEquals(
            listOf(ReportesEffect.MostrarMovimientos(TipoRegistro.GASTO, mes, comida.id), ReportesEffect.NavegarAAnotar),
            efectos,
        )
    }
}

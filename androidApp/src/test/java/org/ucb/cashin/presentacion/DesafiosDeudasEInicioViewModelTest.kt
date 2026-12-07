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
import org.ucb.cashin.configuracion.domain.usecase.ConfiguracionUseCases
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.desafios.domain.usecase.DesafioUseCases
import org.ucb.cashin.desafios.domain.usecase.RenovadorDesafios
import org.ucb.cashin.desafios.presentation.state.DesafiosEffect
import org.ucb.cashin.desafios.presentation.state.DesafiosEvent
import org.ucb.cashin.desafios.presentation.viewmodel.DesafiosViewModel
import org.ucb.cashin.deudas.domain.usecase.DeudaUseCases
import org.ucb.cashin.deudas.presentation.state.DetalleDeudaEffect
import org.ucb.cashin.deudas.presentation.state.DetalleDeudaEvent
import org.ucb.cashin.deudas.presentation.state.DeudasEffect
import org.ucb.cashin.deudas.presentation.state.DeudasEvent
import org.ucb.cashin.deudas.presentation.state.FormularioDeudaEffect
import org.ucb.cashin.deudas.presentation.state.FormularioDeudaEvent
import org.ucb.cashin.deudas.presentation.state.HojaDeuda
import org.ucb.cashin.deudas.presentation.viewmodel.DetalleDeudaViewModel
import org.ucb.cashin.deudas.presentation.viewmodel.DeudasViewModel
import org.ucb.cashin.deudas.presentation.viewmodel.FormularioDeudaViewModel
import org.ucb.cashin.inicio.domain.usecase.ResumenUseCases
import org.ucb.cashin.inicio.presentation.state.InicioEffect
import org.ucb.cashin.inicio.presentation.state.InicioEvent
import org.ucb.cashin.inicio.presentation.state.NivelesVistos
import org.ucb.cashin.inicio.presentation.viewmodel.InicioViewModel
import org.ucb.cashin.metas.domain.usecase.MetaUseCases
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.EstadoDesafio
import org.ucb.cashin.model.EstadoDeuda
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.ProgresoDesafio
import org.ucb.cashin.model.ReglaDesafio
import org.ucb.cashin.model.ResumenDeuda
import org.ucb.cashin.model.TipoDeuda
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.recordatorio.domain.usecase.ActividadRecordatorioUseCases
import java.math.BigDecimal

@OptIn(ExperimentalCoroutinesApi::class)
class DesafiosDeudasEInicioViewModelTest {
    @get:Rule val main = ReglaMain()

    private val hoy = Formato.hoy()

    private fun desafio(
        id: String,
        periodo: PeriodoDesafio = PeriodoDesafio.SEMANAL,
        estado: EstadoDesafio = EstadoDesafio.ACTIVO,
        limite: String? = "100",
    ) = Desafio(
        id = id, usuarioId = "u1", titulo = "Reto $id", periodo = periodo, regla = ReglaDesafio.LIMITE_CATEGORIA,
        categoriaId = "c1", montoLimite = limite?.let { BigDecimal(it) }, fechaInicio = hoy.minusDays(2),
        fechaFin = hoy.plusDays(4), estado = estado,
    )

    // ---------- Desafíos

    private fun desafiosVm(repo: DesafioFalso, llegaron: List<Desafio> = emptyList()) =
        DesafiosViewModel(DesafioUseCases(repo), RenovadorDesafios { llegaron })

    @Test fun desafiosCargaActivosNuevosYResultados() = runTest {
        val repo = DesafioFalso().apply {
            activos = Result.success(listOf(desafio("mes", PeriodoDesafio.MENSUAL), desafio("semana")))
            progresos = Result.success(listOf(ProgresoDesafio("semana", BigDecimal("40"), 2)))
            historial = Result.success(listOf(desafio("h1", estado = EstadoDesafio.CUMPLIDO), desafio("h2", estado = EstadoDesafio.FALLIDO)))
            evaluados = Result.success(listOf(desafio("h1", estado = EstadoDesafio.CUMPLIDO), desafio("x", estado = EstadoDesafio.DESCARTADO)))
        }
        val vm = desafiosVm(repo, llegaron = listOf(desafio("semana")))

        vm.emitEvent(DesafiosEvent.Cargar)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertEquals(listOf("semana", "mes"), estado.activos.map { it.id })
        assertEquals(listOf("semana"), estado.semanales.map { it.id })
        assertEquals(setOf("semana"), estado.nuevos)
        assertEquals(listOf("h1"), estado.resultadosPorMostrar.map { it.id })
        assertEquals(1, estado.cumplidos)
        assertEquals(1, estado.cumplidosSeguidos)
        assertFalse(estado.cargando)
    }

    @Test fun desafiosPasaAlSiguienteResultadoYCierraElAviso() = runTest {
        val repo = DesafioFalso().apply {
            evaluados = Result.success(listOf(desafio("a", estado = EstadoDesafio.CUMPLIDO), desafio("b", estado = EstadoDesafio.FALLIDO)))
        }
        val vm = desafiosVm(repo, llegaron = listOf(desafio("n")))
        vm.emitEvent(DesafiosEvent.Cargar)
        advanceUntilIdle()

        vm.emitEvent(DesafiosEvent.ResultadoVisto)
        vm.emitEvent(DesafiosEvent.NuevosVistos)

        assertEquals(listOf("b"), vm.uiState.value.resultadosPorMostrar.map { it.id })
        assertTrue(vm.uiState.value.nuevos.isEmpty())
    }

    @Test fun desafiosDescartaYMuestraErrorSiFalla() = runTest {
        val repo = DesafioFalso().apply { descarte = falla }
        val vm = desafiosVm(repo)

        vm.emitEvent(DesafiosEvent.Descartar("semana"))
        advanceUntilIdle()

        assertEquals("semana", repo.descartado)
        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.errorAccion)
        assertNull(vm.uiState.value.descartando)
    }

    @Test fun desafiosMuestraErrorSiNoSeLeenYVuelveAtras() = runTest {
        val repo = DesafioFalso().apply { activos = falla }
        val vm = desafiosVm(repo)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(DesafiosEvent.Cargar)
        vm.emitEvent(DesafiosEvent.Volver)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
        assertEquals(listOf<DesafiosEffect>(DesafiosEffect.NavegarAtras), efectos)
    }

    // ---------- Deudas

    private fun deuda(
        id: String,
        nombre: String,
        tipo: TipoDeuda = TipoDeuda.DEBO,
        total: String = "100",
        pendiente: String = total,
        estado: EstadoDeuda = EstadoDeuda.PENDIENTE,
        limite: java.time.LocalDate? = null,
    ) = ResumenDeuda(
        deudaId = id, usuarioId = "u1", tipo = tipo, contraparte = nombre, montoTotal = BigDecimal(total),
        fechaLimite = limite, estado = estado, pendiente = BigDecimal(pendiente),
        abonado = BigDecimal(total) - BigDecimal(pendiente), fechaInicio = hoy.minusDays(10), montoInicial = BigDecimal(total),
    )

    @Test fun deudasSeparaPestanasYOrdenaPorFechaLimite() = runTest {
        val repo = DeudaFalsa().apply {
            lista = Result.success(
                listOf(
                    deuda("1", "Juan", limite = null),
                    deuda("2", "Tío", limite = hoy.plusDays(3)),
                    deuda("3", "Amy", tipo = TipoDeuda.ME_DEBEN, total = "50"),
                    deuda("4", "Luis", pendiente = "0", estado = EstadoDeuda.PAGADA),
                ),
            )
        }
        val vm = DeudasViewModel(DeudaUseCases(repo))

        vm.emitEvent(DeudasEvent.Cargar)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertEquals(listOf("Tío", "Juan"), estado.pendientes.map { it.contraparte })
        assertEquals(listOf("Luis"), estado.pagadas.map { it.contraparte })
        assertEquals(0, BigDecimal("200").compareTo(estado.totalDebo))
        assertEquals(0, BigDecimal("50").compareTo(estado.totalMeDeben))

        vm.emitEvent(DeudasEvent.AlternarPagadas)
        vm.emitEvent(DeudasEvent.CambiarTipo(TipoDeuda.ME_DEBEN))
        assertEquals(listOf("Amy"), vm.uiState.value.pendientes.map { it.contraparte })
        assertFalse(vm.uiState.value.mostrarPagadas)
    }

    @Test fun deudasPideNuevaDelTipoDeLaPestana() = runTest {
        val vm = DeudasViewModel(DeudaUseCases(DeudaFalsa()))
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(DeudasEvent.CambiarTipo(TipoDeuda.ME_DEBEN))
        vm.emitEvent(DeudasEvent.Nueva)
        vm.emitEvent(DeudasEvent.AbrirDeuda("d9"))
        advanceUntilIdle()

        assertEquals(listOf(DeudasEffect.NuevaDeuda(TipoDeuda.ME_DEBEN), DeudasEffect.AbrirDeuda("d9")), efectos)
    }

    @Test fun formularioDeudaNoGuardaSinNombreNiMonto() = runTest {
        val repo = DeudaFalsa()
        val vm = FormularioDeudaViewModel(DeudaUseCases(repo))
        vm.emitEvent(FormularioDeudaEvent.Iniciar(null, TipoDeuda.DEBO))
        advanceUntilIdle()

        vm.emitEvent(FormularioDeudaEvent.Guardar)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.intento)
        assertTrue(vm.uiState.value.errorNombre)
        assertTrue(vm.uiState.value.errorMonto)
        assertNull(repo.creada)
    }

    @Test fun formularioDeudaCreaYNavegaAlDetalle() = runTest {
        val repo = DeudaFalsa()
        val vm = FormularioDeudaViewModel(DeudaUseCases(repo))
        val efectos = efectosDe(vm.effect)
        vm.emitEvent(FormularioDeudaEvent.Iniciar(null, TipoDeuda.ME_DEBEN))
        advanceUntilIdle()

        vm.emitEvent(FormularioDeudaEvent.CambiarContraparte(" Amy "))
        vm.emitEvent(FormularioDeudaEvent.CambiarMonto("50"))
        vm.emitEvent(FormularioDeudaEvent.CambiarDescripcion("  "))
        vm.emitEvent(FormularioDeudaEvent.Guardar)
        advanceUntilIdle()

        assertEquals("Amy", repo.creada?.contraparte)
        assertEquals(TipoDeuda.ME_DEBEN, repo.creada?.tipo)
        assertNull(repo.creada?.descripcion)
        assertEquals(listOf<FormularioDeudaEffect>(FormularioDeudaEffect.Guardada("d-nueva")), efectos)
    }

    @Test fun formularioDeudaSugiereSumarALaDeudaAbierta() = runTest {
        val repo = DeudaFalsa().apply { lista = Result.success(listOf(deuda("d1", "Amy", tipo = TipoDeuda.ME_DEBEN))) }
        val vm = FormularioDeudaViewModel(DeudaUseCases(repo))
        val efectos = efectosDe(vm.effect)
        vm.emitEvent(FormularioDeudaEvent.Iniciar(null, TipoDeuda.ME_DEBEN))
        advanceUntilIdle()

        vm.emitEvent(FormularioDeudaEvent.CambiarContraparte("amy"))
        assertEquals("d1", vm.uiState.value.sugerencia?.deudaId)

        vm.emitEvent(FormularioDeudaEvent.CambiarMonto("20"))
        vm.emitEvent(FormularioDeudaEvent.SumarA("d1"))
        advanceUntilIdle()
        assertEquals(listOf<FormularioDeudaEffect>(FormularioDeudaEffect.SumarA("d1", "20")), efectos)

        vm.emitEvent(FormularioDeudaEvent.CrearOtra)
        assertNull(vm.uiState.value.sugerencia)
    }

    @Test fun formularioDeudaEnEdicionLlenaLosDatos() = runTest {
        val repo = DeudaFalsa().apply { deuda = Result.success(deuda("d1", "Tío Carlos", total = "1500")) }
        val vm = FormularioDeudaViewModel(DeudaUseCases(repo))

        vm.emitEvent(FormularioDeudaEvent.Iniciar("d1", TipoDeuda.DEBO))
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertTrue(estado.editando)
        assertEquals("Tío Carlos", estado.contraparte)
        assertEquals("1500", estado.montoTexto)
        assertFalse(estado.cargando)
    }

    private fun detalleDeudaVm(repo: DeudaFalsa) = DetalleDeudaViewModel(DeudaUseCases(repo))

    @Test fun detalleDeudaNoDejaAbonarMasDeLoQueFalta() = runTest {
        val repo = DeudaFalsa().apply { deuda = Result.success(deuda("d1", "Amy")) }
        val vm = detalleDeudaVm(repo)
        vm.emitEvent(DetalleDeudaEvent.Cargar("d1"))
        advanceUntilIdle()

        vm.emitEvent(DetalleDeudaEvent.AbrirHoja(HojaDeuda.ABONO))
        vm.emitEvent(DetalleDeudaEvent.CambiarMonto("250"))
        vm.emitEvent(DetalleDeudaEvent.Guardar)
        advanceUntilIdle()

        assertFalse(vm.uiState.value.validacion?.valido ?: true)
        assertNull(repo.abono)
        assertEquals(HojaDeuda.ABONO, vm.uiState.value.hoja)
    }

    @Test fun detalleDeudaAnotaUnAbonoYCierraLaHoja() = runTest {
        val repo = DeudaFalsa().apply { deuda = Result.success(deuda("d1", "Amy")) }
        val vm = detalleDeudaVm(repo)
        vm.emitEvent(DetalleDeudaEvent.Cargar("d1"))
        advanceUntilIdle()

        vm.emitEvent(DetalleDeudaEvent.AbrirHoja(HojaDeuda.ABONO))
        vm.emitEvent(DetalleDeudaEvent.Todo)
        assertEquals("100", vm.uiState.value.montoTexto)
        vm.emitEvent(DetalleDeudaEvent.CambiarMonto("30"))
        vm.emitEvent(DetalleDeudaEvent.CambiarNota("En efectivo"))
        vm.emitEvent(DetalleDeudaEvent.Guardar)
        advanceUntilIdle()

        assertEquals(0, BigDecimal("30").compareTo(repo.abono?.monto))
        assertEquals("En efectivo", repo.abono?.nota)
        assertEquals(HojaDeuda.NINGUNA, vm.uiState.value.hoja)
    }

    @Test fun detalleDeudaEliminadaVuelveConUnEfecto() = runTest {
        val repo = DeudaFalsa().apply { deuda = Result.success(deuda("d1", "Amy")) }
        val vm = detalleDeudaVm(repo)
        val efectos = efectosDe(vm.effect)
        vm.emitEvent(DetalleDeudaEvent.Cargar("d1"))
        advanceUntilIdle()

        vm.emitEvent(DetalleDeudaEvent.PedirEliminar)
        assertTrue(vm.uiState.value.confirmarEliminar)
        vm.emitEvent(DetalleDeudaEvent.ConfirmarEliminar)
        advanceUntilIdle()

        assertEquals("d1", repo.eliminada)
        assertFalse(vm.uiState.value.confirmarEliminar)
        assertEquals(listOf<DetalleDeudaEffect>(DetalleDeudaEffect.Eliminada), efectos)
    }

    @Test fun detalleDeudaMuestraErrorAlEliminarYLoLimpia() = runTest {
        val repo = DeudaFalsa().apply {
            deuda = Result.success(deuda("d1", "Amy"))
            guardado = falla
        }
        val vm = detalleDeudaVm(repo)
        val efectos = efectosDe(vm.effect)
        vm.emitEvent(DetalleDeudaEvent.Cargar("d1"))
        advanceUntilIdle()

        vm.emitEvent(DetalleDeudaEvent.ConfirmarEliminar)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.errorGuardar != null)
        assertTrue(efectos.isEmpty())

        vm.emitEvent(DetalleDeudaEvent.LimpiarError)
        assertNull(vm.uiState.value.errorGuardar)
    }

    // ---------- Inicio

    private fun inicioVm(
        perfil: PerfilFalso = PerfilFalso(),
        desafios: DesafioFalso = DesafioFalso(),
        metas: MetaFalsa = MetaFalsa(),
        vistos: NivelesVistos = NivelesVistos(),
        resumen: ResumenFalso = ResumenFalso(),
        recordatorio: RecordatorioFalso = RecordatorioFalso(),
    ) = InicioViewModel(
        PerfilUseCases(perfil),
        ResumenUseCases(resumen),
        DesafioUseCases(desafios),
        RenovadorDesafios { emptyList() },
        MetaUseCases(metas),
        vistos,
        ActividadRecordatorioUseCases(recordatorio),
        ConfiguracionUseCases(ConfiguracionFalsa("¡Hola desde Remote Config!")),
    )

    @Test fun inicioCargaTotalesRachaMetaYMensaje() = runTest {
        val perfil = PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Carlos", rachaActual = 4, ultimoRegistro = hoy.minusDays(1))))
        val resumen = ResumenFalso(
            totales = Result.success(TotalesMes("u1", hoy.withDayOfMonth(1), BigDecimal("2050"), BigDecimal("3200"), 20)),
        )
        val metas = MetaFalsa().apply {
            avances = Result.success(
                listOf(
                    AvanceMeta("m1", "u1", "Celular", BigDecimal("2500"), estado = EstadoMeta.ACTIVA, totalAhorrado = BigDecimal("1000")),
                    AvanceMeta("m2", "u1", "Viaje", BigDecimal("800"), estado = EstadoMeta.COMPLETADA, totalAhorrado = BigDecimal("800")),
                ),
            )
        }
        val recordatorio = RecordatorioFalso()
        val vm = inicioVm(perfil = perfil, resumen = resumen, metas = metas, recordatorio = recordatorio)

        vm.emitEvent(InicioEvent.Cargar)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertEquals("Carlos", estado.nombre)
        assertEquals("¡Hola desde Remote Config!", estado.mensajeCashi)
        assertEquals(0, BigDecimal("1150").compareTo(estado.diferencia))
        assertEquals(4, estado.racha)
        assertTrue(estado.rachaEnRiesgo)
        assertEquals("m1", estado.metaPrincipal?.metaId)
        assertTrue(estado.tieneMetasCompletadas)
        assertEquals(hoy.minusDays(1) to 4, recordatorio.conocido)
        assertFalse(estado.cargando)
    }

    @Test fun inicioCelebraSoloCuandoSubeDeNivel() = runTest {
        // 200 XP por nivel: 190 XP es nivel 1 y 230 XP es nivel 2.
        val perfil = PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Ana", xp = 190)))
        val vm = inicioVm(perfil = perfil, vistos = NivelesVistos())

        // La primera carga solo guarda el nivel.
        vm.emitEvent(InicioEvent.Cargar)
        advanceUntilIdle()
        assertNull(vm.uiState.value.subioANivel)

        // Ganó XP pero sigue en el mismo nivel: no se celebra.
        perfil.perfil = Result.success(Perfil(id = "u1", nombre = "Ana", xp = 195))
        vm.emitEvent(InicioEvent.Cargar)
        advanceUntilIdle()
        assertNull(vm.uiState.value.subioANivel)

        perfil.perfil = Result.success(Perfil(id = "u1", nombre = "Ana", xp = 230))
        vm.emitEvent(InicioEvent.Cargar)
        advanceUntilIdle()

        assertEquals(2, vm.uiState.value.subioANivel)
        assertEquals(35, vm.uiState.value.xpGanado)
    }

    @Test fun inicioEligeElRetoMasCercaDelLimite() = runTest {
        val desafios = DesafioFalso().apply {
            activos = Result.success(listOf(desafio("tranquilo"), desafio("apretado")))
            progresos = Result.success(
                listOf(
                    ProgresoDesafio("tranquilo", BigDecimal("10"), 1),
                    ProgresoDesafio("apretado", BigDecimal("90"), 3),
                ),
            )
        }
        val vm = inicioVm(desafios = desafios)

        vm.emitEvent(InicioEvent.Cargar)
        advanceUntilIdle()

        assertEquals("apretado", vm.uiState.value.retoPrincipal?.id)
    }

    @Test fun inicioMuestraErrorSiNoSeLeeElPerfil() = runTest {
        val vm = inicioVm(perfil = PerfilFalso(falla))

        vm.emitEvent(InicioEvent.Cargar)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun inicioNavegaYDaPorVistosLosAvisos() = runTest {
        val desafios = DesafioFalso().apply {
            evaluados = Result.success(listOf(desafio("a", estado = EstadoDesafio.CUMPLIDO), desafio("b", estado = EstadoDesafio.FALLIDO)))
        }
        val vm = inicioVm(desafios = desafios)
        val efectos = efectosDe(vm.effect)
        vm.emitEvent(InicioEvent.Cargar)
        advanceUntilIdle()
        assertEquals(2, vm.uiState.value.resultadosDesafios.size)

        vm.emitEvent(InicioEvent.ResultadoVisto)
        vm.emitEvent(InicioEvent.OtroReto)
        vm.emitEvent(InicioEvent.AbrirMeta("m1"))
        vm.emitEvent(InicioEvent.NuevaMeta)
        vm.emitEvent(InicioEvent.AbrirRacha)
        vm.emitEvent(InicioEvent.AbrirDesafios)
        advanceUntilIdle()

        assertTrue(vm.uiState.value.resultadosDesafios.isEmpty())
        assertFalse(vm.uiState.value.hayDesafiosNuevos)
        assertEquals(
            listOf(
                InicioEffect.NavegarADesafios,
                InicioEffect.NavegarAMeta("m1"),
                InicioEffect.NavegarANuevaMeta,
                InicioEffect.NavegarARacha,
                InicioEffect.NavegarADesafios,
            ),
            efectos,
        )
    }
}

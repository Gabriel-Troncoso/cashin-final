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
import org.ucb.cashin.auth.domain.model.ResultadoRegistro
import org.ucb.cashin.auth.domain.usecase.CambiarContrasenaUseCase
import org.ucb.cashin.auth.domain.usecase.CerrarSesionUseCase
import org.ucb.cashin.auth.domain.usecase.ObtenerCorreoActualUseCase
import org.ucb.cashin.auth.domain.usecase.RegistrarUseCase
import org.ucb.cashin.auth.presentation.state.CrearCuentaEffect
import org.ucb.cashin.auth.presentation.state.CrearCuentaEvent
import org.ucb.cashin.auth.presentation.viewmodel.CrearCuentaViewModel
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.perfil.presentation.screen.AvatarCashi
import org.ucb.cashin.perfil.presentation.screen.OpcionPerfil
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaEffect
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaEvent
import org.ucb.cashin.perfil.presentation.state.EditarPerfilEffect
import org.ucb.cashin.perfil.presentation.state.EditarPerfilEvent
import org.ucb.cashin.perfil.presentation.state.PerfilEffect
import org.ucb.cashin.perfil.presentation.state.PerfilEvent
import org.ucb.cashin.perfil.presentation.viewmodel.CambiarContrasenaViewModel
import org.ucb.cashin.perfil.presentation.viewmodel.EditarPerfilViewModel
import org.ucb.cashin.perfil.presentation.viewmodel.PerfilViewModel
import org.ucb.cashin.racha.presentation.state.RachaEffect
import org.ucb.cashin.racha.presentation.state.RachaEvent
import org.ucb.cashin.racha.presentation.viewmodel.RachaViewModel
import org.ucb.cashin.recordatorio.domain.usecase.ActividadRecordatorioUseCases
import org.ucb.cashin.reglas.AjusteRecordatorio

@OptIn(ExperimentalCoroutinesApi::class)
class CuentaYPerfilViewModelTest {
    @get:Rule val main = ReglaMain()

    // ---------- Crear cuenta

    @Test fun crearCuentaMarcaTodosLosCamposVaciosSinLlamarAFirebase() = runTest {
        val auth = AuthFalso()
        val vm = CrearCuentaViewModel(RegistrarUseCase(auth))

        vm.emitEvent(CrearCuentaEvent.Crear)

        val estado = vm.uiState.value
        assertEquals(R.string.validacion_nombre, estado.errorNombre)
        assertEquals(R.string.validacion_correo, estado.errorCorreo)
        assertEquals(R.string.validacion_contrasena, estado.errorContrasena)
        assertNull(auth.registrado)
    }

    @Test fun crearCuentaAvisaQueHayQueConfirmarElCorreo() = runTest {
        val auth = AuthFalso().apply { registro = Result.success(ResultadoRegistro.CONFIRMAR_CORREO) }
        val vm = CrearCuentaViewModel(RegistrarUseCase(auth))

        vm.emitEvent(CrearCuentaEvent.CambiarNombre("Ana"))
        vm.emitEvent(CrearCuentaEvent.CambiarCorreo(" ana@correo.com "))
        vm.emitEvent(CrearCuentaEvent.CambiarContrasena("secreta123"))
        vm.emitEvent(CrearCuentaEvent.CambiarConfirmar("secreta123"))
        vm.emitEvent(CrearCuentaEvent.Crear)
        advanceUntilIdle()

        assertEquals("Ana", auth.registrado?.first)
        assertEquals("ana@correo.com", vm.uiState.value.correoConfirmacion)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun crearCuentaNoGuardaSiLasContrasenasNoCoinciden() = runTest {
        val auth = AuthFalso()
        val vm = CrearCuentaViewModel(RegistrarUseCase(auth))

        vm.emitEvent(CrearCuentaEvent.CambiarNombre("Ana"))
        vm.emitEvent(CrearCuentaEvent.CambiarCorreo("ana@correo.com"))
        vm.emitEvent(CrearCuentaEvent.CambiarContrasena("secreta123"))
        vm.emitEvent(CrearCuentaEvent.CambiarConfirmar("otra-clave"))
        vm.emitEvent(CrearCuentaEvent.Crear)
        advanceUntilIdle()

        assertEquals(R.string.validacion_no_coinciden, vm.uiState.value.errorConfirmar)
        assertNull(auth.registrado)
    }

    @Test fun crearCuentaNavegaConEfectos() = runTest {
        val vm = CrearCuentaViewModel(RegistrarUseCase(AuthFalso()))
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(CrearCuentaEvent.IrALogin)
        vm.emitEvent(CrearCuentaEvent.Volver)
        advanceUntilIdle()

        assertEquals(listOf(CrearCuentaEffect.NavegarALogin, CrearCuentaEffect.NavegarAtras), efectos)
    }

    // ---------- Perfil

    private fun perfilVm(auth: AuthFalso = AuthFalso(), perfil: PerfilFalso = PerfilFalso()) = PerfilViewModel(
        ObtenerCorreoActualUseCase(auth),
        CerrarSesionUseCase(auth),
        PerfilUseCases(perfil),
        ActividadRecordatorioUseCases(RecordatorioFalso(AjusteRecordatorio(activo = true, hora = 21))),
    )

    @Test fun perfilCargaDatosNumerosYRecordatorio() = runTest {
        val hoy = Formato.hoy()
        val perfil = PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Ana", rachaActual = 5, ultimoRegistro = hoy)))
        val vm = perfilVm(perfil = perfil)

        vm.emitEvent(PerfilEvent.Cargar)
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertEquals("ana@correo.com", estado.correo)
        assertEquals("Ana", estado.perfil?.nombre)
        assertEquals(5, estado.racha)
        assertEquals(12, estado.estadisticas?.anotaciones)
        assertTrue(estado.recordatorio.activo)
        assertFalse(estado.cargando)
    }

    @Test fun perfilMuestraElErrorSiNoSePuedeLeer() = runTest {
        val vm = perfilVm(perfil = PerfilFalso(falla))

        vm.emitEvent(PerfilEvent.Cargar)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.errorCarga)
        assertFalse(vm.uiState.value.cargando)
    }

    @Test fun perfilNavegaConEfectosYCierraSesion() = runTest {
        val auth = AuthFalso()
        val vm = perfilVm(auth = auth)
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(PerfilEvent.Editar)
        vm.emitEvent(PerfilEvent.AbrirRacha)
        vm.emitEvent(PerfilEvent.ElegirOpcion(OpcionPerfil.DEUDAS))
        vm.emitEvent(PerfilEvent.CerrarSesion)
        advanceUntilIdle()

        assertEquals(
            listOf(PerfilEffect.NavegarAEditar, PerfilEffect.NavegarARacha, PerfilEffect.NavegarAOpcion(OpcionPerfil.DEUDAS)),
            efectos,
        )
        assertTrue(auth.cerroSesion)
        assertTrue(vm.uiState.value.cerrandoSesion)
    }

    // ---------- Editar perfil

    @Test fun editarPerfilLlenaElFormularioYGuardaLosCambios() = runTest {
        val repo = PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Ana", moneda = Moneda.BOB, avatar = "feliz", diaCobro = 5)))
        val vm = EditarPerfilViewModel(PerfilUseCases(repo))
        val efectos = efectosDe(vm.effect)
        advanceUntilIdle()
        assertEquals("Ana", vm.uiState.value.nombre)

        vm.emitEvent(EditarPerfilEvent.CambiarNombre("  Ana María  "))
        vm.emitEvent(EditarPerfilEvent.CambiarMoneda(Moneda.USD))
        vm.emitEvent(EditarPerfilEvent.ElegirAvatar(AvatarCashi.COOL))
        vm.emitEvent(EditarPerfilEvent.CambiarDiaCobro(15))
        vm.emitEvent(EditarPerfilEvent.Guardar)
        advanceUntilIdle()

        assertEquals(listOf("u1", "Ana María", Moneda.USD, "cool", 15, true), repo.cambios)
        assertEquals(listOf<EditarPerfilEffect>(EditarPerfilEffect.Guardado), efectos)
    }

    @Test fun editarPerfilNoGuardaUnNombreVacio() = runTest {
        val repo = PerfilFalso()
        val vm = EditarPerfilViewModel(PerfilUseCases(repo))
        val efectos = efectosDe(vm.effect)
        advanceUntilIdle()

        vm.emitEvent(EditarPerfilEvent.CambiarNombre("   "))
        vm.emitEvent(EditarPerfilEvent.Guardar)
        advanceUntilIdle()

        assertEquals(R.string.validacion_nombre, vm.uiState.value.errorNombre)
        assertNull(repo.cambios)
        assertTrue(efectos.isEmpty())
    }

    @Test fun editarPerfilQuitaElDiaDeCobroAlTocarloOtraVez() = runTest {
        val vm = EditarPerfilViewModel(PerfilUseCases(PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Ana", diaCobro = 5)))))
        advanceUntilIdle()

        vm.emitEvent(EditarPerfilEvent.CambiarDiaCobro(5))

        assertNull(vm.uiState.value.diaCobro)
    }

    @Test fun editarPerfilMantieneElFormularioSiFallaElGuardado() = runTest {
        val repo = PerfilFalso().apply { guardado = falla }
        val vm = EditarPerfilViewModel(PerfilUseCases(repo))
        val efectos = efectosDe(vm.effect)
        advanceUntilIdle()

        vm.emitEvent(EditarPerfilEvent.CambiarNombre("Ana Lucía"))
        vm.emitEvent(EditarPerfilEvent.Guardar)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.errorGuardar)
        assertEquals("Ana Lucía", vm.uiState.value.nombre)
        assertTrue(efectos.isEmpty())
    }

    // ---------- Cambiar contraseña

    @Test fun cambiarContrasenaValidaAntesDeLlamarAFirebase() = runTest {
        val auth = AuthFalso()
        val vm = CambiarContrasenaViewModel(CambiarContrasenaUseCase(auth))

        vm.emitEvent(CambiarContrasenaEvent.CambiarNueva("123"))
        vm.emitEvent(CambiarContrasenaEvent.CambiarRepetida("456"))
        vm.emitEvent(CambiarContrasenaEvent.Guardar)
        advanceUntilIdle()

        assertEquals(R.string.validacion_contrasena, vm.uiState.value.errorNueva)
        assertEquals(R.string.validacion_no_coinciden, vm.uiState.value.errorRepetida)
        assertNull(auth.nuevaContrasena)
    }

    @Test fun cambiarContrasenaGuardaYAvisaConUnEfecto() = runTest {
        val auth = AuthFalso()
        val vm = CambiarContrasenaViewModel(CambiarContrasenaUseCase(auth))
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(CambiarContrasenaEvent.CambiarNueva("nueva-clave"))
        vm.emitEvent(CambiarContrasenaEvent.CambiarRepetida("nueva-clave"))
        vm.emitEvent(CambiarContrasenaEvent.Guardar)
        advanceUntilIdle()

        assertEquals("nueva-clave", auth.nuevaContrasena)
        assertEquals(listOf<CambiarContrasenaEffect>(CambiarContrasenaEffect.Guardada), efectos)
        assertFalse(vm.uiState.value.guardando)
    }

    @Test fun cambiarContrasenaMuestraElErrorSiFalla() = runTest {
        val auth = AuthFalso().apply { cambio = falla }
        val vm = CambiarContrasenaViewModel(CambiarContrasenaUseCase(auth))
        val efectos = efectosDe(vm.effect)

        vm.emitEvent(CambiarContrasenaEvent.CambiarNueva("nueva-clave"))
        vm.emitEvent(CambiarContrasenaEvent.CambiarRepetida("nueva-clave"))
        vm.emitEvent(CambiarContrasenaEvent.Guardar)
        advanceUntilIdle()

        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
        assertTrue(efectos.isEmpty())
    }

    // ---------- Racha

    @Test fun rachaCargaLaSemanaDesdeElPerfil() = runTest {
        val hoy = Formato.hoy()
        val perfil = Perfil(id = "u1", nombre = "Ana", xp = 230, rachaActual = 4, rachaMaxima = 9, ultimoRegistro = hoy)
        val vm = RachaViewModel(PerfilUseCases(PerfilFalso(Result.success(perfil))))
        advanceUntilIdle()

        val estado = vm.uiState.value
        assertEquals(4, estado.racha)
        assertEquals(9, estado.rachaMaxima)
        assertTrue(estado.anotoHoy)
        assertEquals(7, estado.semana.size)
        assertFalse(estado.cargando)
    }

    @Test fun rachaVencidaSeMuestraEnCero() = runTest {
        val perfil = Perfil(id = "u1", nombre = "Ana", rachaActual = 4, ultimoRegistro = Formato.hoy().minusDays(3))
        val vm = RachaViewModel(PerfilUseCases(PerfilFalso(Result.success(perfil))))
        advanceUntilIdle()

        assertEquals(0, vm.uiState.value.racha)
        assertFalse(vm.uiState.value.anotoHoy)
    }

    @Test fun rachaReintentaTrasUnErrorYNavega() = runTest {
        val repo = PerfilFalso(falla)
        val vm = RachaViewModel(PerfilUseCases(repo))
        val efectos = efectosDe(vm.effect)
        advanceUntilIdle()
        assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)

        repo.perfil = Result.success(Perfil(id = "u1", nombre = "Ana"))
        vm.emitEvent(RachaEvent.Cargar)
        vm.emitEvent(RachaEvent.Anotar)
        vm.emitEvent(RachaEvent.Volver)
        advanceUntilIdle()

        assertNull(vm.uiState.value.error)
        assertEquals(listOf(RachaEffect.NavegarAAnotar, RachaEffect.NavegarAtras), efectos)
    }
}

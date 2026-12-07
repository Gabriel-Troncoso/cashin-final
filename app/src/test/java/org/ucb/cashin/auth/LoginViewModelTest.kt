package org.ucb.cashin.auth

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.ucb.cashin.R
import org.ucb.cashin.auth.domain.model.EstadoSesion
import org.ucb.cashin.auth.domain.model.ResultadoRegistro
import org.ucb.cashin.auth.domain.repository.AuthRepository
import org.ucb.cashin.auth.domain.usecase.IngresarUseCase
import org.ucb.cashin.auth.presentation.state.LoginEvent
import org.ucb.cashin.auth.presentation.viewmodel.LoginViewModel

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {
    @Test
    fun validaAntesDeIngresarYEnviaCredencialesValidas() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = AuthFalso()
            val modelo = LoginViewModel(IngresarUseCase(repo))
            modelo.emitEvent(LoginEvent.Ingresar)
            advanceUntilIdle()
            assertNull(repo.credenciales)
            assertEquals(R.string.validacion_correo, modelo.uiState.value.errorCorreo)

            modelo.emitEvent(LoginEvent.CambiarCorreo("ana@correo.com"))
            modelo.emitEvent(LoginEvent.CambiarContrasena("clave-de-prueba"))
            modelo.emitEvent(LoginEvent.Ingresar)
            advanceUntilIdle()
            assertEquals("ana@correo.com" to "clave-de-prueba", repo.credenciales)
            assertFalse(modelo.uiState.value.cargando)
        } finally {
            Dispatchers.resetMain()
        }
    }

    private class AuthFalso : AuthRepository {
        var credenciales: Pair<String, String>? = null
        override val estadoSesion = flowOf(EstadoSesion.SIN_SESION)
        override fun usuarioIdActual(): String? = null
        override fun correoActual(): String? = null
        override suspend fun registrar(nombre: String, correo: String, contrasena: String) =
            Result.success(ResultadoRegistro.CONFIRMAR_CORREO)
        override suspend fun ingresar(correo: String, contrasena: String): Result<Unit> {
            credenciales = correo to contrasena
            return Result.success(Unit)
        }
        override suspend fun cambiarContrasena(nueva: String) = Result.success(Unit)
        override suspend fun cerrarSesion() = Result.success(Unit)
    }
}

package org.ucb.cashin.ui.auth

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.ucb.cashin.auth.presentation.state.LoginEvent
import org.ucb.cashin.auth.presentation.state.reducirLogin
import org.ucb.cashin.auth.presentation.state.LoginUiState
import org.ucb.cashin.R
import org.ucb.cashin.core.model.ErrorApp

class LoginReducerTest {
    @Test
    fun `editar el correo limpia su error y conserva el de contraseña`() {
        val estado = LoginUiState(
            errorCorreo = R.string.validacion_correo,
            errorContrasena = R.string.validacion_contrasena_vacia,
            error = ErrorApp.DESCONOCIDO,
        )

        val nuevo = reducirLogin(estado, LoginEvent.CambiarCorreo("ana@correo.com"))

        assertEquals("ana@correo.com", nuevo.correo)
        assertEquals(R.string.validacion_contrasena_vacia, nuevo.errorContrasena)
        assertNull(nuevo.errorCorreo)
        assertNull(nuevo.error)
    }
}

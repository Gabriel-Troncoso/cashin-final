package org.ucb.cashin.core.data

import org.junit.Assert.assertEquals
import org.junit.Test
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.model.ErrorAppException
import java.io.IOException

class ErroresTest {

    @Test fun conservaUnErrorAppConocido() {
        assertEquals(ErrorApp.DATO_INVALIDO, traducirError(ErrorAppException(ErrorApp.DATO_INVALIDO)))
    }

    @Test fun detectaFaltaDeConexion() {
        assertEquals(ErrorApp.SIN_CONEXION, traducirError(RuntimeException("fallo", IOException("Unable to resolve host"))))
    }

    @Test fun desconocidoPorDefecto() {
        assertEquals(ErrorApp.DESCONOCIDO, traducirError(RuntimeException("algo raro")))
    }
}

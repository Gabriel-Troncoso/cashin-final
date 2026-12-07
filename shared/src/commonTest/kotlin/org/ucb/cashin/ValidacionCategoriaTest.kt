package org.ucb.cashin

import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.assertFalse
import kotlin.test.assertEquals
import org.ucb.cashin.categorias.domain.ValidacionCategoria

class ValidacionCategoriaTest {
    @Test fun ignoraMayusculasYEspaciosExternos() {
        assertTrue(ValidacionCategoria.mismoNombre("  Café ", "café"))
        assertFalse(ValidacionCategoria.mismoNombre("Café", "Transporte"))
    }
    @Test fun limitaElNombreSinModificarNombresCortos() {
        assertEquals("Viajes", ValidacionCategoria.limitar("Viajes"))
        assertEquals(50, ValidacionCategoria.limitar("a".repeat(60)).length)
    }
}

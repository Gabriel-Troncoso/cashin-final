package org.ucb.cashin.core.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.After
import org.junit.Test
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.moneda.domain.model.ConversionMoneda
import java.math.BigDecimal

class FormatoTest {

    @Test fun `formatea montos en bolivianos`() {
        assertEquals("Bs 1.250,50", Formato.monto(BigDecimal("1250.5")))
        assertEquals("Bs 20,00", Formato.monto(BigDecimal("20")))
        assertEquals("Bs 0,99", Formato.monto(BigDecimal("0.99")))
    }

    @After fun volverABolivianos() = MonedaActual.reiniciar()

    @Test fun `en dolares convierte con el tipo de cambio`() {
        MonedaActual.aplicar(ConversionMoneda(Moneda.USD, BigDecimal("6.96")))
        assertEquals("\$us 10,00", Formato.monto(BigDecimal("69.60")))
        assertEquals("\$us", Formato.simboloMoneda())
        assertEquals("10", Formato.montoParaCampo(BigDecimal("69.60")))
        // Lo que se escribe en dólares se guarda en bolivianos.
        assertEquals(BigDecimal("69.60"), Formato.parsearMonto("10"))
    }

    @Test fun `un monto que no se toca no cambia por redondeo`() {
        MonedaActual.aplicar(ConversionMoneda(Moneda.USD, BigDecimal("6.96")))
        val guardado = BigDecimal("70")
        val texto = Formato.montoParaCampo(guardado)
        assertEquals("10,06", texto)
        assertEquals(guardado, Formato.parsearMonto(texto, original = guardado))
        assertEquals(BigDecimal("70.02"), Formato.parsearMonto(texto))
    }

    @Test fun `formatea el signo`() {
        assertEquals("- Bs 20,00", Formato.montoConSigno(BigDecimal("20"), esGasto = true))
        assertEquals("+ Bs 20,00", Formato.montoConSigno(BigDecimal("20"), esGasto = false))
    }

    @Test fun `parsea lo que escribe el usuario`() {
        assertEquals(BigDecimal("20"), Formato.parsearMonto("20"))
        assertEquals(BigDecimal("20.5"), Formato.parsearMonto("20,5"))
        assertEquals(BigDecimal("20.50"), Formato.parsearMonto("20.50"))
        assertEquals(BigDecimal("1250.50"), Formato.parsearMonto("1.250,50"))
        assertEquals(BigDecimal("1250000"), Formato.parsearMonto("1.250.000"))
    }

    @Test fun `rechaza montos invalidos`() {
        assertNull(Formato.parsearMonto(""))
        assertNull(Formato.parsearMonto("abc"))
        assertNull(Formato.parsearMonto("20,555"))
    }

    @Test fun `las estimaciones se redondean a multiplos de 10`() {
        assertEquals("Bs 3.470", Formato.montoAproximado(java.math.BigDecimal("3465.48")))
        assertEquals("Bs 310", Formato.montoAproximado(java.math.BigDecimal("314.64")))
    }

    @Test fun `el monto entero baja para no prometer de mas`() {
        assertEquals("Bs 18", Formato.montoEntero(java.math.BigDecimal("18.99")))
    }

    @Test fun `el mes en una frase va en minuscula y con de`() {
        assertEquals("marzo de 2027", Formato.mesEnFrase(java.time.LocalDate.of(2027, 3, 15)))
    }
}

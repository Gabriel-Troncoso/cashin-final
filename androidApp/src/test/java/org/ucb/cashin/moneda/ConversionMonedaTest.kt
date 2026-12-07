package org.ucb.cashin.moneda

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.moneda.domain.model.ConversionMoneda
import org.ucb.cashin.moneda.domain.usecase.ObtenerConversionMonedaUseCase
import org.ucb.cashin.presentacion.PerfilFalso
import org.ucb.cashin.tipocambio.domain.model.TipoCambio
import org.ucb.cashin.tipocambio.domain.repository.TipoCambioRepository
import java.io.IOException
import java.math.BigDecimal

class ConversionMonedaTest {

    private class TipoCambioFalso(private val tasa: Double?) : TipoCambioRepository {
        var pedidos = 0
        override suspend fun obtener(): TipoCambio {
            pedidos++
            return TipoCambio(tasa ?: throw IOException("sin internet"), actualizadoEn = 0L)
        }
    }

    private fun perfilCon(moneda: Moneda) = PerfilFalso(Result.success(Perfil(id = "u1", nombre = "Ana", moneda = moneda)))

    @Test fun `en bolivianos no convierte`() {
        val conversion = ConversionMoneda()
        assertFalse(conversion.enDolares)
        assertEquals(BigDecimal("70"), conversion.aMostrar(BigDecimal("70")))
        assertEquals(BigDecimal("70"), conversion.aBolivianos(BigDecimal("70")))
    }

    @Test fun `en dolares divide al mostrar y multiplica al guardar`() {
        val conversion = ConversionMoneda(Moneda.USD, BigDecimal("6.96"))
        assertTrue(conversion.enDolares)
        assertEquals(0, BigDecimal("10").compareTo(conversion.aMostrar(BigDecimal("69.60"))))
        assertEquals(BigDecimal("69.60"), conversion.aBolivianos(BigDecimal("10")))
    }

    @Test fun `perfil en bolivianos no pide el tipo de cambio`() = runTest {
        val tipoCambio = TipoCambioFalso(6.96)
        val conversion = ObtenerConversionMonedaUseCase(perfilCon(Moneda.BOB), tipoCambio)()
        assertEquals(ConversionMoneda(), conversion)
        assertEquals(0, tipoCambio.pedidos)
    }

    @Test fun `perfil en dolares usa el tipo de cambio`() = runTest {
        val conversion = ObtenerConversionMonedaUseCase(perfilCon(Moneda.USD), TipoCambioFalso(6.96))()
        assertTrue(conversion.enDolares)
        assertEquals(BigDecimal.valueOf(6.96), conversion.bolivianosPorDolar)
    }

    @Test fun `sin tipo de cambio se sigue mostrando en bolivianos`() = runTest {
        val conversion = ObtenerConversionMonedaUseCase(perfilCon(Moneda.USD), TipoCambioFalso(null))()
        assertFalse(conversion.enDolares)
    }

    @Test fun `si el perfil falla se muestra en bolivianos`() = runTest {
        val perfil = PerfilFalso(Result.failure(IOException("sin internet")))
        val conversion = ObtenerConversionMonedaUseCase(perfil, TipoCambioFalso(6.96))()
        assertEquals(ConversionMoneda(), conversion)
    }
}

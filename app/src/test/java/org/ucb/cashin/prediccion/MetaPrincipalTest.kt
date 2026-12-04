package org.ucb.cashin.prediccion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import java.math.BigDecimal
import java.time.LocalDate

class MetaPrincipalTest {

    private fun meta(
        id: String,
        objetivo: String,
        ahorrado: String,
        fecha: LocalDate? = null,
        estado: EstadoMeta = EstadoMeta.ACTIVA,
    ) = AvanceMeta(
        metaId = id,
        usuarioId = "u",
        nombre = id,
        montoObjetivo = BigDecimal(objetivo),
        fechaLimite = fecha,
        estado = estado,
        totalAhorrado = BigDecimal(ahorrado),
    )

    @Test fun `la meta que ya llego tiene prioridad aunque haya otra mas avanzada en porcentaje`() {
        val elegida = elegirMetaPrincipal(listOf(meta("a", "1000", "950"), meta("b", "500", "500")))

        assertEquals("b", elegida?.metaId)
    }

    @Test fun `si ninguna llego elige la mas avanzada`() {
        val elegida = elegirMetaPrincipal(listOf(meta("a", "1000", "100"), meta("b", "1000", "420")))

        assertEquals("b", elegida?.metaId)
    }

    @Test fun `si empatan gana la fecha mas cercana y sin fecha va al final`() {
        val elegida = elegirMetaPrincipal(
            listOf(
                meta("sin", "1000", "100"),
                meta("lejos", "1000", "100", LocalDate.of(2027, 5, 1)),
                meta("cerca", "1000", "100", LocalDate.of(2026, 12, 1)),
            ),
        )

        assertEquals("cerca", elegida?.metaId)
    }

    @Test fun `las completadas y canceladas no cuentan`() {
        val elegida = elegirMetaPrincipal(
            listOf(
                meta("c", "100", "100", estado = EstadoMeta.COMPLETADA),
                meta("x", "100", "90", estado = EstadoMeta.CANCELADA),
            ),
        )

        assertNull(elegida)
    }
}

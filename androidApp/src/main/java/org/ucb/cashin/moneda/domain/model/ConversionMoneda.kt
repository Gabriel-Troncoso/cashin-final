package org.ucb.cashin.moneda.domain.model

import org.ucb.cashin.model.Moneda
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Cómo se muestran los montos. Todo se guarda en bolivianos; si la persona eligió dólares
 * y hay tipo de cambio, se convierte solo para mostrar y al leer lo que escribe.
 */
data class ConversionMoneda(
    val moneda: Moneda = Moneda.BOB,
    /** Cuántos bolivianos vale 1 dólar. Null si no se pudo obtener. */
    val bolivianosPorDolar: BigDecimal? = null,
) {
    /** Solo se convierte si eligió dólares y hay una tasa válida; si no, todo queda en Bs. */
    val enDolares: Boolean
        get() = moneda == Moneda.USD && bolivianosPorDolar != null && bolivianosPorDolar.signum() > 0

    /** Bs guardados → monto en la moneda elegida. */
    fun aMostrar(bolivianos: BigDecimal): BigDecimal =
        if (enDolares) bolivianos.divide(bolivianosPorDolar, 6, RoundingMode.HALF_UP) else bolivianos

    /** Monto escrito en la moneda elegida → Bs para guardar, con 2 decimales. */
    fun aBolivianos(valor: BigDecimal): BigDecimal =
        if (enDolares) valor.multiply(bolivianosPorDolar).setScale(2, RoundingMode.HALF_UP) else valor
}

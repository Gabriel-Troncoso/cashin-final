package org.ucb.cashin.core.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Zona horaria oficial del proyecto: todo cálculo por día o por mes usa la hora de Bolivia. */
val ZONA_BOLIVIA: ZoneId = ZoneId.of("America/La_Paz")

private val LOCALE_BO: Locale = Locale.forLanguageTag("es-BO")

/** Formatos de montos y fechas. Usar SIEMPRE estas funciones en la UI. */
object Formato {

    private val simbolos = DecimalFormatSymbols(LOCALE_BO).apply {
        groupingSeparator = '.'
        decimalSeparator = ','
    }

    /*
     * Los montos llegan siempre en bolivianos. Si la persona eligió dólares ([MonedaActual]),
     * se convierten con el tipo de cambio y se muestran con "$us".
     */
    private fun enPantalla(bolivianos: BigDecimal): BigDecimal = MonedaActual.conversion.aMostrar(bolivianos)

    /** 1250.5 → "Bs 1.250,50" ; en dólares (tasa 6,96) → "$us 179,67". */
    fun monto(valor: BigDecimal): String {
        val patron = DecimalFormat("#,##0.00", simbolos)
        val texto = patron.format(enPantalla(valor).setScale(2, RoundingMode.HALF_UP))
        return "${simboloMoneda()} $texto"
    }

    /** Lleva una estimación a múltiplos de 10: 3465,48 → 3470. Un monto futuro no tiene centavos. */
    fun aproximado(valor: BigDecimal): BigDecimal =
        valor.divide(BigDecimal.TEN, 0, RoundingMode.HALF_UP).multiply(BigDecimal.TEN)

    /** Para estimaciones: 3465.48 → "Bs 3.470". */
    fun montoAproximado(valor: BigDecimal): String =
        "${simboloMoneda()} ${DecimalFormat("#,##0", simbolos).format(aproximado(enPantalla(valor)))}"

    /** Sin centavos y hacia abajo, para no prometer de más: 18.33 → "Bs 18". */
    fun montoEntero(valor: BigDecimal): String =
        "${simboloMoneda()} ${DecimalFormat("#,##0", simbolos).format(enPantalla(valor).setScale(0, RoundingMode.DOWN))}"

    /** Redondeado y sin centavos, para reportes y frases: 639.6 → "Bs 640". */
    fun montoRedondo(valor: BigDecimal): String =
        "${simboloMoneda()} ${DecimalFormat("#,##0", simbolos).format(enPantalla(valor).setScale(0, RoundingMode.HALF_UP))}"

    /** Monto con signo para el historial: gasto "- Bs 20,00", ingreso "+ Bs 20,00". */
    fun montoConSigno(valor: BigDecimal, esGasto: Boolean): String =
        (if (esGasto) "- " else "+ ") + monto(valor)

    /** "Bs" o "$us", según la moneda que se está mostrando. */
    fun simboloMoneda(): String = if (MonedaActual.conversion.enDolares) "\$us" else "Bs"

    /**
     * Un monto guardado (en Bs) como texto para un campo, en la moneda que se muestra:
     * 20.50 → "20,5". Así, al editar, el campo muestra lo mismo que el resto de la app.
     */
    fun montoParaCampo(bolivianos: BigDecimal): String =
        enPantalla(bolivianos).setScale(2, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString().replace('.', ',')

    /**
     * Convierte lo que el usuario escribe ("20", "20,5", "1.250,50", "20.5") a bolivianos.
     * Si se muestra en dólares, lo escrito está en dólares y se convierte con el tipo de cambio.
     * Si el texto es el mismo que [montoParaCampo] dio para [original], devuelve [original]
     * sin convertir (así un monto que no se tocó no cambia por redondeo).
     * Devuelve null si no es un número válido. Nunca usa Double.
     */
    fun parsearMonto(texto: String, original: BigDecimal? = null): BigDecimal? {
        if (original != null && texto.trim() == montoParaCampo(original)) return original
        return leerNumero(texto)?.let { MonedaActual.conversion.aBolivianos(it) }
    }

    private fun leerNumero(texto: String): BigDecimal? {
        val limpio = texto.trim().replace(" ", "")
        if (limpio.isEmpty()) return null
        val normalizado = when {
            // "1.250,50" → "1250.50"
            limpio.contains(',') -> limpio.replace(".", "").replace(',', '.')
            // "1.250.000" (solo separadores de miles) → "1250000"
            limpio.count { it == '.' } > 1 -> limpio.replace(".", "")
            else -> limpio
        }
        // Máximo 2 decimales.
        return normalizado.toBigDecimalOrNull()?.takeIf { it.stripTrailingZeros().scale() <= 2 }
    }

    // ---------------------------------------------------------------- Fechas

    private val fechaCorta = DateTimeFormatter.ofPattern("d MMM", LOCALE_BO)
    private val fechaLarga = DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", LOCALE_BO)
    private val fechaEnFrase = DateTimeFormatter.ofPattern("d 'de' MMMM", LOCALE_BO)
    private val mesAnio = DateTimeFormatter.ofPattern("MMMM yyyy", LOCALE_BO)
    private val soloMes = DateTimeFormatter.ofPattern("MMMM", LOCALE_BO)
    private val hora = DateTimeFormatter.ofPattern("HH:mm", LOCALE_BO)

    fun hoy(): LocalDate = LocalDate.now(ZONA_BOLIVIA)

    fun fechaDe(instante: Instant): LocalDate = instante.atZone(ZONA_BOLIVIA).toLocalDate()

    /** "24 oct." */
    fun fechaCorta(fecha: LocalDate): String = fecha.format(fechaCorta)

    /** Para usar dentro de una frase: "31 de diciembre". */
    fun fechaEnFrase(fecha: LocalDate): String = fecha.format(fechaEnFrase)

    /** "Hoy", "Ayer" o "sábado 24 de octubre" (para agrupar el historial por día). */
    fun encabezadoDia(fecha: LocalDate): String = when (fecha) {
        hoy() -> "Hoy"
        hoy().minusDays(1) -> "Ayer"
        else -> fecha.format(fechaLarga).replaceFirstChar { it.uppercase() }
    }

    /** "Octubre 2026" */
    fun mes(fecha: LocalDate): String = fecha.format(mesAnio).replaceFirstChar { it.uppercase() }

    /** "Noviembre" */
    fun nombreMes(fecha: LocalDate): String = fecha.format(soloMes).replaceFirstChar { it.uppercase() }

    /** Para usar dentro de una frase: "marzo de 2027". */
    fun mesEnFrase(fecha: LocalDate): String = fecha.format(mesAnio).lowercase().replace(" ", " de ")

    /** "14:35" en hora de Bolivia. */
    fun hora(instante: Instant): String = instante.atZone(ZONA_BOLIVIA).format(hora)
}

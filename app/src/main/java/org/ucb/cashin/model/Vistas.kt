@file:UseSerializers(BigDecimalSerializer::class, LocalDateSerializer::class)

package org.ucb.cashin.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.UseSerializers
import org.ucb.cashin.core.util.BigDecimalSerializer
import org.ucb.cashin.core.util.LocalDateSerializer
import java.math.BigDecimal
import java.time.LocalDate

/* Una data class por vista. Los totales SIEMPRE se leen de estas vistas (no se guardan saldos). */

/** Totales de un mes. `mes` es el primer día del mes (hora Bolivia). */
@Serializable
data class TotalesMes(
    @SerialName("usuario_id") val usuarioId: String,
    val mes: LocalDate,
    @SerialName("total_gastos") val totalGastos: BigDecimal,
    @SerialName("total_ingresos") val totalIngresos: BigDecimal,
    @SerialName("cantidad_registros") val cantidadRegistros: Int,
) {
    /** Ingresos − gastos del mes. Es solo una diferencia de anotaciones, no un saldo. */
    val diferencia: BigDecimal get() = totalIngresos - totalGastos
}

/** Gasto de una categoría en un mes. */
@Serializable
data class GastoCategoriaMes(
    @SerialName("usuario_id") val usuarioId: String,
    val mes: LocalDate,
    @SerialName("categoria_id") val categoriaId: String,
    val nombre: String,
    val icono: String? = null,
    val color: String? = null,
    val total: BigDecimal,
)

/** Una meta con su total ahorrado. */
@Serializable
data class AvanceMeta(
    @SerialName("meta_id") val metaId: String,
    @SerialName("usuario_id") val usuarioId: String,
    val nombre: String,
    @SerialName("monto_objetivo") val montoObjetivo: BigDecimal,
    @SerialName("fecha_limite") val fechaLimite: LocalDate? = null,
    val estado: EstadoMeta,
    @SerialName("total_ahorrado") val totalAhorrado: BigDecimal,
) {
    /** Avance entre 0 y 1 para la barra de progreso. */
    val progreso: Float
        get() = if (montoObjetivo.signum() <= 0) 0f
        else (totalAhorrado.toFloat() / montoObjetivo.toFloat()).coerceIn(0f, 1f)
}

/** Una deuda con su total, lo abonado y lo pendiente. */
@Serializable
data class ResumenDeuda(
    @SerialName("deuda_id") val deudaId: String,
    @SerialName("usuario_id") val usuarioId: String,
    val tipo: TipoDeuda,
    val contraparte: String,
    @SerialName("monto_total") val montoTotal: BigDecimal,
    @SerialName("fecha_limite") val fechaLimite: LocalDate? = null,
    val estado: EstadoDeuda,
    val pendiente: BigDecimal,
    val abonado: BigDecimal = BigDecimal.ZERO,
    val descripcion: String? = null,
    @SerialName("fecha_inicio") val fechaInicio: LocalDate? = null,
    @SerialName("fecha_cancelacion") val fechaCancelacion: LocalDate? = null,
    @SerialName("monto_inicial") val montoInicial: BigDecimal? = null,
    val aumentado: BigDecimal = BigDecimal.ZERO,
    @SerialName("cantidad_aumentos") val cantidadAumentos: Int = 0,
    @SerialName("cantidad_abonos") val cantidadAbonos: Int = 0,
)

/**
 * Ingreso de una categoría en un mes. Tiene los mismos campos que
 * el gasto por categoría, así que se usa la misma clase.
 */
typealias IngresoCategoriaMes = GastoCategoriaMes

/** Los números del perfil. */
@Serializable
data class EstadisticasPerfil(
    @SerialName("dias_usando") val diasUsando: Int = 0,
    val anotaciones: Int = 0,
    @SerialName("mejor_racha") val mejorRacha: Int = 0,
    @SerialName("desafios_cumplidos") val desafiosCumplidos: Int = 0,
    @SerialName("metas_logradas") val metasLogradas: Int = 0,
    @SerialName("deudas_saldadas") val deudasSaldadas: Int = 0,
    @SerialName("total_ahorrado") val totalAhorrado: BigDecimal = BigDecimal.ZERO,
)

package org.ucb.cashin.core.firestore

import org.ucb.cashin.deudas.domain.model.MovimientosGuardados
import org.ucb.cashin.model.*
import org.ucb.cashin.reglas.*

internal fun Datos.movimientosDeuda(id: String) = MovimientosGuardados(
    lista(aumentos).filter { it.deudaId == id }.sortedBy { it.fecha },
    lista(abonos).filter { it.deudaId == id }.sortedBy { it.fecha },
)

// En Firestore el documento de deuda guarda el monto inicial. El resumen añade los aumentos.
internal fun Datos.resumen(d: Deuda): ResumenDeuda {
    val m = movimientosDeuda(d.id)
    val extra = m.aumentos.sumOf { it.monto }
    val pagado = m.abonos.sumOf { it.monto }
    val total = d.montoTotal + extra
    return ResumenDeuda(d.id, uid, d.tipo, d.contraparte, total, d.fechaLimite, d.estado,
        total - pagado, pagado, d.descripcion, d.fechaInicio, d.fechaCancelacion,
        d.montoTotal, extra, m.aumentos.size, m.abonos.size)
}

private fun Datos.linea(d: Deuda): List<PasoDeuda> {
    val m = movimientosDeuda(d.id)
    return lineaDeTiempo(movimientosDe(d.montoTotal, d.fechaInicio, d.descripcion, m.aumentos, m.abonos))
}

private fun Datos.recalcular(d: Deuda) {
    val pasos = linea(d)
    validar(pasos.all { it.saldo.signum() >= 0 && it.movimiento.fecha in d.fechaInicio..hoy })
    resumen(d).montoTotal.validarMonto()
    val pagada = pasos.last().saldo.signum() == 0
    guardar(deudas, d.copy(estado = if (pagada) EstadoDeuda.PAGADA else EstadoDeuda.PENDIENTE,
        fechaCancelacion = if (pagada) pasos.last().movimiento.fecha else null))
}

internal fun Datos.crearDeuda(n: NuevaDeuda): Deuda {
    n.montoTotal.validarMonto()
    validar(n.fechaInicio <= hoy)
    return guardar(deudas, Deuda(nuevoId(), uid, n.tipo, n.contraparte, n.descripcion,
        n.montoTotal, n.fechaInicio, n.fechaLimite))
}

internal fun Datos.editarDeuda(id: String, n: CambiosDeuda) {
    val d = fila(deudas, id)
    n.montoInicial.validarMonto()
    validar(d.tipo == n.tipo || linea(d).size == 1)
    recalcular(d.copy(tipo = n.tipo, contraparte = n.contraparte, descripcion = n.descripcion,
        montoTotal = n.montoInicial, fechaInicio = n.fechaInicio, fechaLimite = n.fechaLimite))
}

internal fun Datos.eliminarDeuda(id: String) {
    val m = movimientosDeuda(id)
    m.abonos.forEach { borrar(abonos, it.id) }
    m.aumentos.forEach { borrar(aumentos, it.id) }
    borrar(deudas, id)
}

internal fun Datos.abonar(n: NuevoAbonoDeuda): AbonoDeuda {
    n.monto.validarMonto()
    val abono = guardar(abonos, AbonoDeuda(nuevoId(), n.deudaId, n.monto, n.fecha, n.nota, ahora))
    recalcular(fila(deudas, n.deudaId))
    return abono
}

internal fun Datos.aumentar(n: NuevoAumentoDeuda): AumentoDeuda {
    n.monto.validarMonto()
    val aumento = guardar(aumentos, AumentoDeuda(nuevoId(), n.deudaId, n.monto, n.fecha, n.nota, ahora))
    recalcular(fila(deudas, n.deudaId))
    return aumento
}

internal fun Datos.deshacer(tabla: Tabla<*>, id: String, deudaId: String) {
    val d = fila(deudas, deudaId)
    validar(ultimoBorrable(linea(d))?.id == id)
    borrar(tabla, id)
    recalcular(d)
}

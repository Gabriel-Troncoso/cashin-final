package org.ucb.cashin.data.firestore

import org.ucb.cashin.model.*
import java.math.BigDecimal
import java.time.temporal.ChronoUnit

internal fun Datos.crearCategoria(n: NuevaCategoria) {
    propietario(n.usuarioId)
    validar(n.nombre.isNotBlank())
    guardar(categorias, Categoria(nuevoId(), uid, n.nombre, n.tipo, n.icono, n.color))
}

internal fun Datos.actualizarPerfil(id: String, n: PerfilEditable, dia: Int? = perfil.diaCobro): Perfil {
    propietario(id)
    validar(n.nombre.isNotBlank() && (dia == null || dia in 1..31))
    perfil = perfil.copy(nombre = n.nombre, moneda = n.moneda, avatar = n.avatar, diaCobro = dia)
    return perfil
}

internal fun Datos.anotar(n: NuevoRegistro, anterior: Registro? = null): Registro {
    n.monto.validarMonto()
    validar(fila(categorias, n.categoriaId).tipo == n.tipo)
    if (anterior == null) {
        val racha = if (perfil.anotoHoy(hoy)) perfil.rachaActual else perfil.rachaVigente(hoy) + 1
        val premio = if (lista(registros).count { it.creadoEn?.dia() == hoy } < 5) 10 else 0
        perfil = perfil.copy(xp = perfil.xp + premio, ultimoRegistro = hoy,
            rachaActual = racha, rachaMaxima = maxOf(racha, perfil.rachaMaxima))
    }
    return guardar(registros, Registro(anterior?.id ?: nuevoId(), uid, n.categoriaId,
        anterior?.planificadoId ?: n.planificadoId, n.tipo, n.monto, n.medioPago, n.fechaHora,
        n.nota, anterior?.creadoEn ?: ahora))
}

internal fun Datos.planificar(n: NuevoPlanificado): RegistroPlanificado {
    n.monto.validarMonto()
    validar(fila(categorias, n.categoriaId).tipo == n.tipo)
    return guardar(planes, RegistroPlanificado(nuevoId(), uid, n.categoriaId, n.tipo,
        n.nombre, n.monto, n.medioPago, n.frecuencia, n.proximaFecha, creadoEn = ahora))
}

internal fun Datos.pagar(p: RegistroPlanificado): Registro? {
    val actual = fila(planes, p.id)
    if (actual.estado != EstadoPlanificado.ACTIVO || actual.proximaFecha != p.proximaFecha) return null
    val siguiente = actual.frecuencia.siguienteFecha(actual.proximaFecha)
    guardar(planes, if (siguiente == null) actual.copy(estado = EstadoPlanificado.CANCELADO)
        else actual.copy(proximaFecha = siguiente))
    return anotar(NuevoRegistro(actual.categoriaId, actual.tipo, actual.monto, actual.medioPago,
        ahora, actual.nombre, actual.id))
}

internal fun Datos.totales() = lista(registros).groupBy { it.fechaHora.dia().withDayOfMonth(1) }
    .map { (mes, filas) ->
        TotalesMes(uid, mes, filas.filter { it.tipo == TipoRegistro.GASTO }.sumOf { it.monto },
            filas.filter { it.tipo == TipoRegistro.INGRESO }.sumOf { it.monto }, filas.size)
    }.sortedBy { it.mes }

internal fun Datos.porCategoria(tipo: TipoRegistro) = lista(registros).filter { it.tipo == tipo }
    .groupBy { it.fechaHora.dia().withDayOfMonth(1) to it.categoriaId }
    .map { (clave, filas) ->
        val c = fila(categorias, clave.second)
        GastoCategoriaMes(uid, clave.first, c.id, c.nombre, c.icono, c.color, filas.sumOf { it.monto })
    }.sortedBy { it.mes }

internal fun Datos.guardarMeta(n: NuevaMeta, anterior: Meta? = null): Meta {
    n.montoObjetivo.validarMonto()
    return guardar(metas, Meta(anterior?.id ?: nuevoId(), uid, n.nombre, n.descripcion,
        n.montoObjetivo, n.fechaLimite, anterior?.estado ?: EstadoMeta.ACTIVA, anterior?.creadoEn ?: ahora))
}

internal fun Datos.avance(m: Meta): AvanceMeta {
    val total = lista(aportes).filter { it.metaId == m.id }
        .sumOf { if (it.tipo == TipoAporte.AHORRO) it.monto else -it.monto }
    return AvanceMeta(m.id, uid, m.nombre, m.montoObjetivo, m.fechaLimite, m.estado, total)
}

internal fun Datos.aportar(n: NuevoAporteMeta): AporteMeta {
    n.monto.validarMonto()
    val meta = fila(metas, n.metaId)
    validar(meta.estado == EstadoMeta.ACTIVA)
    validar(n.tipo == TipoAporte.AHORRO || n.monto <= avance(meta).totalAhorrado)
    return guardar(aportes, AporteMeta(nuevoId(), n.metaId, n.tipo, n.monto, n.fecha, n.nota))
}

internal fun Datos.completarMeta(id: String): Boolean {
    val meta = fila(metas, id)
    if (meta.estado != EstadoMeta.ACTIVA || avance(meta).totalAhorrado < meta.montoObjetivo) return false
    guardar(metas, meta.copy(estado = EstadoMeta.COMPLETADA))
    perfil = perfil.copy(xp = perfil.xp + 100)
    return true
}

internal fun Datos.estadisticasCuenta() = EstadisticasPerfil(
    ChronoUnit.DAYS.between(perfil.creadoEn?.dia() ?: hoy, hoy).toInt() + 1,
    lista(registros).size, perfil.rachaMaxima,
    lista(retos).count { it.estado == EstadoDesafio.CUMPLIDO },
    lista(metas).count { it.estado == EstadoMeta.COMPLETADA },
    lista(deudas).count { it.estado == EstadoDeuda.PAGADA },
    lista(metas).filter { it.estado != EstadoMeta.CANCELADA }.sumOf { avance(it).totalAhorrado },
)

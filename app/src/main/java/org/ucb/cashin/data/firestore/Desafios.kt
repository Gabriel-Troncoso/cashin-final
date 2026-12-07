package org.ucb.cashin.data.firestore

import org.ucb.cashin.model.*
import org.ucb.cashin.prediccion.*
import java.time.temporal.ChronoUnit

internal fun Datos.activos() = lista(retos).filter { it.estado == EstadoDesafio.ACTIVO }.sortedBy { it.fechaFin }

internal fun Datos.asignarRetos(periodo: PeriodoDesafio, nuevos: List<DesafioAsignado>): List<Desafio> {
    val inicio = inicioDelPeriodo(periodo, hoy)
    if (lista(retos).any { it.automatico && it.fechaInicio == inicio && it.periodo == periodo }) return emptyList()
    validar(nuevos.size <= cantidadPorPeriodo(periodo))
    val fijas = lista(categorias).filter { it.tipo == TipoRegistro.GASTO && it.importancia >= 4 }.map { it.id }
    return nuevos.map { n ->
        val limite = n.regla == ReglaDesafio.LIMITE_CATEGORIA || n.regla == ReglaDesafio.LIMITE_TOTAL
        if (limite) validar(n.montoLimite != null && n.montoLimite >= limiteMinimo(periodo))
        else validar((n.objetivo ?: 0) > 0)
        if (n.regla == ReglaDesafio.LIMITE_CATEGORIA) {
            validar(n.categoriaId != null && n.categoriaId !in fijas &&
                fila(categorias, n.categoriaId).tipo == TipoRegistro.GASTO)
        }
        guardar(retos, Desafio(nuevoId(), uid, n.titulo.take(80), n.descripcion.take(300), periodo,
            n.regla, n.categoriaId, n.montoLimite, n.objetivo, inicio, finDelPeriodo(periodo, hoy),
            if (periodo == PeriodoDesafio.SEMANAL) 50 else 150, creadoEn = ahora, automatico = true,
            plantilla = n.plantilla, categoriasExcluidas = if (limite) fijas else null))
    }
}

internal fun Datos.medir(d: Desafio): ProgresoDesafio {
    val periodo = d.fechaInicio..d.fechaFin
    val filas = lista(registros)
    val gastos = filas.filter { it.tipo == TipoRegistro.GASTO && it.fechaHora.dia() in periodo }
    val importe = gastos.filter {
        (d.regla != ReglaDesafio.LIMITE_CATEGORIA || it.categoriaId == d.categoriaId) &&
            (d.categoriasExcluidas == null || it.planificadoId == null && it.categoriaId !in d.categoriasExcluidas)
    }.sumOf { it.monto }
    val fechas = filas.mapNotNull { it.creadoEn?.dia() }.filter { it in periodo }
    val dias = ChronoUnit.DAYS.between(d.fechaInicio, minOf(d.fechaFin.plusDays(1), hoy)).toInt().coerceAtLeast(0)
    val conGasto = gastos.map { it.fechaHora.dia() }.filter { it < hoy }.distinct().size
    val ahorros = lista(aportes).count { it.tipo == TipoAporte.AHORRO && it.fecha in periodo }
    return ProgresoDesafio(d.id, importe, fechas.distinct().size, fechas.size, dias - conGasto, ahorros)
}

internal fun Datos.evaluarRetos(): List<Desafio> = activos().mapNotNull { d ->
    val m = medir(d)
    val terminado = hoy > d.fechaFin
    val logrado = when (d.regla) {
        ReglaDesafio.LIMITE_CATEGORIA, ReglaDesafio.LIMITE_TOTAL -> null
        ReglaDesafio.DIAS_REGISTRO -> m.diasConRegistro
        ReglaDesafio.CANTIDAD_REGISTROS -> m.cantidadRegistros
        ReglaDesafio.DIAS_SIN_GASTO -> m.diasSinGasto
        ReglaDesafio.AHORRO_META -> m.ahorros
    }
    val cumplido = when {
        logrado == null && m.gastado > requireNotNull(d.montoLimite) -> false
        logrado != null && logrado >= requireNotNull(d.diasObjetivo) -> true
        terminado -> logrado == null
        else -> return@mapNotNull null
    }
    if (cumplido) perfil = perfil.copy(xp = perfil.xp + d.xpRecompensa)
    guardar(retos, d.copy(estado = if (cumplido) EstadoDesafio.CUMPLIDO else EstadoDesafio.FALLIDO))
}

internal fun Datos.descartarReto(id: String): Boolean {
    val d = fila(retos, id)
    if (d.estado != EstadoDesafio.ACTIVO) return false
    guardar(retos, d.copy(estado = EstadoDesafio.DESCARTADO))
    return true
}

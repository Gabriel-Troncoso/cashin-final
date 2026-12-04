package org.ucb.cashin.prediccion

import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.EstadoMeta
import java.time.LocalDate

/**
 * La meta que se muestra en Inicio: primero la que ya llegó y falta marcar (tiene +100 XP pendientes);
 * si no hay, la más avanzada y, si empatan, la de fecha límite más cercana.
 */
fun elegirMetaPrincipal(metas: List<AvanceMeta>): AvanceMeta? {
    val activas = metas.filter { it.estado == EstadoMeta.ACTIVA }
    return activas.firstOrNull { it.totalAhorrado >= it.montoObjetivo }
        ?: activas.sortedWith(
            compareByDescending<AvanceMeta> { it.progreso }.thenBy { it.fechaLimite ?: LocalDate.MAX },
        ).firstOrNull()
}

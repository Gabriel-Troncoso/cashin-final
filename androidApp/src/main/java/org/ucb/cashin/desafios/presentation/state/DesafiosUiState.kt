package org.ucb.cashin.desafios.presentation.state

import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.EstadoDesafio
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.ProgresoDesafio

/** Todo lo que la pantalla de Desafíos necesita para dibujarse. */
data class DesafiosUiState(
    val cargando: Boolean = true,
    val error: ErrorApp? = null,

    /** En curso: los 3 de la semana y el del mes (llegan solos). */
    val activos: List<Desafio> = emptyList(),
    /** Progreso de cada activo, por id de desafío. */
    val progreso: Map<String, ProgresoDesafio> = emptyMap(),
    /** Últimos cumplidos y fallidos, del más reciente al más antiguo. */
    val historial: List<Desafio> = emptyList(),

    /** Ids de los desafíos que acaban de llegar (aviso "¡Nuevos desafíos disponibles!" y etiqueta NUEVO). */
    val nuevos: Set<String> = emptySet(),
    /** Desafíos que la evaluación acaba de cerrar y todavía no se mostraron (animación). */
    val resultadosPorMostrar: List<Desafio> = emptyList(),

    /** Desafío que se está descartando. */
    val descartando: String? = null,
    val errorAccion: ErrorApp? = null,
) {
    val semanales: List<Desafio> get() = activos.filter { it.periodo == PeriodoDesafio.SEMANAL }
    val mensuales: List<Desafio> get() = activos.filter { it.periodo == PeriodoDesafio.MENSUAL }

    /** Cuántos desafíos cumplió (de los últimos del historial). */
    val cumplidos: Int get() = historial.count { it.estado == EstadoDesafio.CUMPLIDO }

    /** XP que ganó con esos desafíos cumplidos. */
    val xpGanado: Int get() = historial.filter { it.estado == EstadoDesafio.CUMPLIDO }.sumOf { it.xpRecompensa }

    /** Desafíos cumplidos seguidos, contando desde el más reciente. */
    val cumplidosSeguidos: Int get() = historial.takeWhile { it.estado == EstadoDesafio.CUMPLIDO }.size
}

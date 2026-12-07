package org.ucb.cashin.inicio.presentation.state

/**
 * Último nivel y XP que Inicio mostró en esta sesión de la app (solo en memoria), por usuario,
 * para que cerrar sesión y entrar con otra cuenta no celebre de más.
 * Si al volver a Inicio el nivel es mayor, se celebra "¡Subiste al nivel N!".
 * Koin crea una sola instancia para toda la app.
 */
class NivelesVistos {
    val nivel: MutableMap<String, Int> = mutableMapOf()
    val xp: MutableMap<String, Int> = mutableMapOf()
}

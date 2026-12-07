package org.ucb.cashin.categorias.presentation.state

/** Lo que Mis categorías hace una sola vez: volver al Perfil. */
sealed interface CategoriasEffect {
    data object NavegarAtras : CategoriasEffect
}

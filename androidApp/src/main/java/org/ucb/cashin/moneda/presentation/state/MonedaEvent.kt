package org.ucb.cashin.moneda.presentation.state

/** Acciones que la app envía al ViewModel de la moneda. */
sealed interface MonedaEvent {
    /** Al iniciar sesión y después de guardar "Editar perfil". */
    data object Cargar : MonedaEvent
}

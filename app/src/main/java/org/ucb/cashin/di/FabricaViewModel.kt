package org.ucb.cashin.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import org.ucb.cashin.CashinApp

/**
 * Crea la fábrica de un ViewModel tomando sus repositorios del [AppContainer].
 *
 * Login obtiene su ViewModel directamente desde Koin.
 */
inline fun <reified VM : ViewModel> fabricaDe(
    crossinline crear: (AppContainer) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = checkNotNull(this[APPLICATION_KEY]) as CashinApp
        crear(app.requireContainer())
    }
}

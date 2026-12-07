package org.ucb.cashin.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.ucb.cashin.auth.domain.usecase.ObservarSesionUseCase
import org.ucb.cashin.auth.presentation.state.SesionUiState

/** Expone si hay sesión. CashinRaiz lo usa para mostrar el flujo de login o la app. */
class SesionViewModel(observarSesion: ObservarSesionUseCase) : ViewModel() {

    val uiState: StateFlow<SesionUiState> = observarSesion()
        .map { SesionUiState(it) }
        .stateIn(viewModelScope, SharingStarted.Eagerly, SesionUiState())
}

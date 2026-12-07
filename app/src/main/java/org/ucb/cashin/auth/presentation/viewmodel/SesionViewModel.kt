package org.ucb.cashin.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import org.ucb.cashin.auth.domain.usecase.ObservarSesionUseCase
import org.ucb.cashin.auth.domain.model.EstadoSesion

/** Expone si hay sesión. CashinRaiz lo usa para mostrar el flujo de login o la app. */
class SesionViewModel(observarSesion: ObservarSesionUseCase) : ViewModel() {

    val estado: StateFlow<EstadoSesion> = observarSesion()
        .stateIn(viewModelScope, SharingStarted.Eagerly, EstadoSesion.CARGANDO)
}

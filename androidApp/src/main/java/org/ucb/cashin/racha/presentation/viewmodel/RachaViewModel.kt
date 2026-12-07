package org.ucb.cashin.racha.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.model.semanaDeRacha
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.racha.presentation.state.RachaEffect
import org.ucb.cashin.racha.presentation.state.RachaEvent
import org.ucb.cashin.racha.presentation.state.RachaUiState

/** El detalle de la racha. Todo sale del perfil, que ya lleva la cuenta. */
class RachaViewModel(private val perfilRepository: PerfilUseCases) : ViewModel() {

    private val _uiState = MutableStateFlow(RachaUiState())
    val uiState: StateFlow<RachaUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<RachaEffect>()
    val effect: SharedFlow<RachaEffect> = _effect.asSharedFlow()

    init {
        cargar()
    }

    fun emitEvent(evento: RachaEvent) {
        when (evento) {
            RachaEvent.Cargar -> cargar()
            RachaEvent.Anotar -> emitEffect(RachaEffect.NavegarAAnotar)
            RachaEvent.Volver -> emitEffect(RachaEffect.NavegarAtras)
        }
    }

    private fun emitEffect(efecto: RachaEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    private fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            perfilRepository.obtener()
                .onSuccess { perfil ->
                    val hoy = Formato.hoy()
                    val racha = perfil.rachaVigente(hoy)
                    val anotoHoy = perfil.anotoHoy(hoy)
                    _uiState.update {
                        it.copy(
                            racha = racha,
                            rachaMaxima = perfil.rachaMaxima,
                            anotoHoy = anotoHoy,
                            nivel = perfil.nivel,
                            xp = perfil.xp,
                            semana = semanaDeRacha(hoy, racha, anotoHoy),
                            cargando = false,
                        )
                    }
                }
                .onFailure { e -> _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) } }
        }
    }
}

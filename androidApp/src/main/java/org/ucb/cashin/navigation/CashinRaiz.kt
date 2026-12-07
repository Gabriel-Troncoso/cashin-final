package org.ucb.cashin.navigation

import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.ucb.cashin.auth.domain.model.EstadoSesion
import org.ucb.cashin.auth.presentation.viewmodel.SesionViewModel
import org.ucb.cashin.inicio.presentation.screen.SplashScreen

/**
 * Raíz de la app. Según la sesión muestra:
 *  - CARGANDO  → Splash (mientras Firebase recupera la sesión guardada)
 *  - SIN_SESION → flujo de cuenta (login y crear cuenta)
 *  - CON_SESION → app principal con la barra inferior
 * Al iniciar o cerrar sesión el cambio es automático: ninguna pantalla navega a mano.
 */
@Composable
fun CashinRaiz(sesionViewModel: SesionViewModel = koinViewModel()) {
    val uiState by sesionViewModel.uiState.collectAsStateWithLifecycle()
    Crossfade(targetState = uiState.estado, label = "sesion") { actual ->
        when (actual) {
            EstadoSesion.CARGANDO -> SplashScreen()
            EstadoSesion.SIN_SESION -> AuthNavHost()
            EstadoSesion.CON_SESION -> PrincipalNavHost()
        }
    }
}

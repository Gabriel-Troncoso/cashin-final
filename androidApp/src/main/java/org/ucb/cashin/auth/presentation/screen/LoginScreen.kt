package org.ucb.cashin.auth.presentation.screen

import org.ucb.cashin.auth.presentation.composable.AuthLayout
import org.ucb.cashin.auth.presentation.viewmodel.LoginViewModel
import org.ucb.cashin.auth.presentation.state.LoginUiState
import org.ucb.cashin.auth.presentation.state.LoginEvent
import org.ucb.cashin.auth.presentation.state.LoginEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.ucb.cashin.R
import org.ucb.cashin.designsystem.components.CashinBoton
import org.ucb.cashin.designsystem.components.CashinCampoTexto
import org.ucb.cashin.designsystem.components.RecursoCashi
import org.ucb.cashin.designsystem.components.VarianteBoton
import org.ucb.cashin.designsystem.theme.CashinTheme

/** Pantalla con estado: conecta el ViewModel con la UI. */
@Composable
fun LoginScreen(
    onCrearCuenta: () -> Unit,
    onAtras: (() -> Unit)? = null,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { efecto ->
            when (efecto) {
                LoginEffect.NavegarACrearCuenta -> onCrearCuenta()
                LoginEffect.NavegarAtras -> onAtras?.invoke()
            }
        }
    }

    LoginContenido(
        estado = estado,
        snackbar = snackbar,
        onEvent = viewModel::emitEvent,
        mostrarAtras = onAtras != null,
    )
}

/** Pantalla sin estado: solo dibuja. Así se puede previsualizar sin Firebase. */
@Composable
fun LoginContenido(
    estado: LoginUiState,
    snackbar: SnackbarHostState,
    onEvent: (LoginEvent) -> Unit,
    mostrarAtras: Boolean = false,
) {
    val onIngresar = { onEvent(LoginEvent.Ingresar) }
    AuthLayout(
        titulo = stringResource(R.string.login_titulo),
        subtitulo = stringResource(R.string.login_subtitulo),
        snackbar = snackbar,
        error = estado.error,
        onAtras = if (mostrarAtras) { { onEvent(LoginEvent.Volver) } } else null,
        recursoCashi = RecursoCashi.INICIO_SESION,
    ) {
        CashinCampoTexto(
            etiqueta = stringResource(R.string.campo_correo),
            valor = estado.correo,
            onValorCambio = { onEvent(LoginEvent.CambiarCorreo(it)) },
            error = estado.errorCorreo?.let { stringResource(it) },
            tipoTeclado = KeyboardType.Email,
            habilitado = !estado.cargando,
        )
        CashinCampoTexto(
            etiqueta = stringResource(R.string.campo_contrasena),
            valor = estado.contrasena,
            onValorCambio = { onEvent(LoginEvent.CambiarContrasena(it)) },
            error = estado.errorContrasena?.let { stringResource(it) },
            esContrasena = true,
            accionIme = ImeAction.Done,
            onAccionIme = onIngresar,
            habilitado = !estado.cargando,
        )
        CashinBoton(
            texto = stringResource(R.string.login_boton),
            onClick = onIngresar,
            cargando = estado.cargando,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = stringResource(R.string.login_sin_cuenta),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            CashinBoton(
                texto = stringResource(R.string.login_crear_cuenta),
                onClick = { onEvent(LoginEvent.IrACrearCuenta) },
                variante = VarianteBoton.TEXTO,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginPreview() = CashinTheme {
    LoginContenido(
        estado = LoginUiState(correo = "ana@correo.com"),
        snackbar = remember { SnackbarHostState() },
        onEvent = {},
    )
}

package org.ucb.cashin.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.ucb.cashin.R
import org.ucb.cashin.ui.components.CashinBoton
import org.ucb.cashin.ui.components.CashinCampoTexto
import org.ucb.cashin.ui.components.RecursoCashi
import org.ucb.cashin.ui.components.VarianteBoton
import org.ucb.cashin.ui.theme.CashinTheme

/** Pantalla con estado: conecta el ViewModel con la UI. */
@Composable
fun LoginScreen(
    onCrearCuenta: () -> Unit,
    onOlvideContrasena: () -> Unit,
    onAtras: (() -> Unit)? = null,
    viewModel: LoginViewModel = koinViewModel(),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LoginContenido(
        estado = estado,
        snackbar = snackbar,
        onCorreoCambio = { viewModel.procesar(LoginIntent.CambiarCorreo(it)) },
        onContrasenaCambio = { viewModel.procesar(LoginIntent.CambiarContrasena(it)) },
        onIngresar = { viewModel.procesar(LoginIntent.Ingresar) },
        onCrearCuenta = onCrearCuenta,
        onOlvideContrasena = onOlvideContrasena,
        onAtras = onAtras,
    )
}

/** Pantalla sin estado: solo dibuja. Así se puede previsualizar sin Firebase. */
@Composable
fun LoginContenido(
    estado: LoginUiState,
    snackbar: SnackbarHostState,
    onCorreoCambio: (String) -> Unit,
    onContrasenaCambio: (String) -> Unit,
    onIngresar: () -> Unit,
    onCrearCuenta: () -> Unit,
    onOlvideContrasena: () -> Unit,
    onAtras: (() -> Unit)? = null,
) {
    AuthLayout(
        titulo = stringResource(R.string.login_titulo),
        subtitulo = stringResource(R.string.login_subtitulo),
        snackbar = snackbar,
        error = estado.error,
        onAtras = onAtras,
        recursoCashi = RecursoCashi.INICIO_SESION,
    ) {
        CashinCampoTexto(
            etiqueta = stringResource(R.string.campo_correo),
            valor = estado.correo,
            onValorCambio = onCorreoCambio,
            error = estado.errorCorreo?.let { stringResource(it) },
            tipoTeclado = KeyboardType.Email,
            habilitado = !estado.cargando,
        )
        CashinCampoTexto(
            etiqueta = stringResource(R.string.campo_contrasena),
            valor = estado.contrasena,
            onValorCambio = onContrasenaCambio,
            error = estado.errorContrasena?.let { stringResource(it) },
            esContrasena = true,
            accionIme = ImeAction.Done,
            onAccionIme = onIngresar,
            habilitado = !estado.cargando,
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            CashinBoton(
                texto = stringResource(R.string.login_olvide),
                onClick = onOlvideContrasena,
                variante = VarianteBoton.TEXTO,
            )
        }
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
                onClick = onCrearCuenta,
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
        onCorreoCambio = {}, onContrasenaCambio = {}, onIngresar = {},
        onCrearCuenta = {}, onOlvideContrasena = {},
    )
}
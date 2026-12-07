package org.ucb.cashin.auth.presentation.screen

import org.ucb.cashin.auth.presentation.composable.AuthLayout
import org.ucb.cashin.auth.presentation.viewmodel.CrearCuentaViewModel
import org.ucb.cashin.auth.presentation.state.CrearCuentaEffect
import org.ucb.cashin.auth.presentation.state.CrearCuentaEvent
import org.ucb.cashin.auth.presentation.state.CrearCuentaUiState
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.ucb.cashin.R
import org.ucb.cashin.designsystem.components.RecursoCashi
import org.ucb.cashin.designsystem.components.AvatarBurbuja
import org.ucb.cashin.designsystem.components.CashinBoton
import org.ucb.cashin.designsystem.components.CashinCampoTexto
import org.ucb.cashin.designsystem.components.Emocion
import org.ucb.cashin.designsystem.components.VarianteBoton
import org.ucb.cashin.designsystem.theme.CashinTheme

@Composable
fun CrearCuentaScreen(
    onIrALogin: () -> Unit,
    onAtras: () -> Unit,
    viewModel: CrearCuentaViewModel = koinViewModel(),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.effect.collect { efecto ->
            when (efecto) {
                CrearCuentaEffect.NavegarALogin -> onIrALogin()
                CrearCuentaEffect.NavegarAtras -> onAtras()
            }
        }
    }

    CrearCuentaContenido(estado = estado, onEvent = viewModel::emitEvent)
}

@Composable
fun CrearCuentaContenido(
    estado: CrearCuentaUiState,
    onEvent: (CrearCuentaEvent) -> Unit,
) {
    val onCrear = { onEvent(CrearCuentaEvent.Crear) }
    val onIrALogin = { onEvent(CrearCuentaEvent.IrALogin) }
    AuthLayout(
        titulo = stringResource(R.string.registro_titulo),
        subtitulo = stringResource(R.string.registro_subtitulo),
        snackbar = remember { SnackbarHostState() },
        error = estado.error,
        onAtras = { onEvent(CrearCuentaEvent.Volver) },
        recursoCashi = RecursoCashi.CREAR_CUENTA,
    ) {
        // Cuenta creada pero falta confirmar el correo: se reemplaza el formulario.
        val correoEnviado = estado.correoConfirmacion
        if (correoEnviado != null) {
            AvatarBurbuja(
                mensaje = stringResource(R.string.registro_revisa_correo, correoEnviado),
                emocion = Emocion.CELEBRANDO,
            )
            CashinBoton(texto = stringResource(R.string.registro_ir_login), onClick = onIrALogin)
        } else {
            CashinCampoTexto(
                etiqueta = stringResource(R.string.campo_nombre),
                valor = estado.nombre,
                onValorCambio = { onEvent(CrearCuentaEvent.CambiarNombre(it)) },
                error = estado.errorNombre?.let { stringResource(it) },
                capitalizar = true,
                habilitado = !estado.cargando,
            )
            CashinCampoTexto(
                etiqueta = stringResource(R.string.campo_correo),
                valor = estado.correo,
                onValorCambio = { onEvent(CrearCuentaEvent.CambiarCorreo(it)) },
                error = estado.errorCorreo?.let { stringResource(it) },
                tipoTeclado = KeyboardType.Email,
                habilitado = !estado.cargando,
            )
            CashinCampoTexto(
                etiqueta = stringResource(R.string.campo_contrasena),
                valor = estado.contrasena,
                onValorCambio = { onEvent(CrearCuentaEvent.CambiarContrasena(it)) },
                error = estado.errorContrasena?.let { stringResource(it) },
                esContrasena = true,
                habilitado = !estado.cargando,
            )
            CashinCampoTexto(
                etiqueta = stringResource(R.string.campo_confirmar_contrasena),
                valor = estado.confirmar,
                onValorCambio = { onEvent(CrearCuentaEvent.CambiarConfirmar(it)) },
                error = estado.errorConfirmar?.let { stringResource(it) },
                esContrasena = true,
                accionIme = ImeAction.Done,
                onAccionIme = onCrear,
                habilitado = !estado.cargando,
            )
            CashinBoton(texto = stringResource(R.string.registro_boton), onClick = onCrear, cargando = estado.cargando)
            CashinBoton(
                texto = stringResource(R.string.registro_ya_tengo),
                onClick = onIrALogin,
                variante = VarianteBoton.TEXTO,
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CrearCuentaPreview() = CashinTheme {
    CrearCuentaContenido(
        estado = CrearCuentaUiState(nombre = "Ana", errorContrasena = R.string.validacion_contrasena),
        onEvent = {},
    )
}

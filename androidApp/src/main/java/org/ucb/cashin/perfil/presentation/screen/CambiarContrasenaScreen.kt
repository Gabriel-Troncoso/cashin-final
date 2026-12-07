package org.ucb.cashin.perfil.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.ucb.cashin.R
import org.ucb.cashin.designsystem.components.CashinBoton
import org.ucb.cashin.designsystem.components.CashinCampoTexto
import org.ucb.cashin.designsystem.components.CashinTopBar
import org.ucb.cashin.designsystem.components.mensaje
import org.ucb.cashin.designsystem.theme.CashinColores
import org.ucb.cashin.designsystem.theme.CashinTheme
import org.ucb.cashin.designsystem.theme.Espacio
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaEffect
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaEvent
import org.ucb.cashin.perfil.presentation.state.CambiarContrasenaUiState
import org.ucb.cashin.perfil.presentation.viewmodel.CambiarContrasenaViewModel

@Composable
fun CambiarContrasenaScreen(
    onAtras: () -> Unit,
    onGuardada: () -> Unit,
    viewModel: CambiarContrasenaViewModel = koinViewModel(),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        viewModel.effect.collect { efecto ->
            when (efecto) {
                CambiarContrasenaEffect.Guardada -> onGuardada()
                CambiarContrasenaEffect.NavegarAtras -> onAtras()
            }
        }
    }
    CambiarContrasenaContenido(estado = estado, onEvent = viewModel::emitEvent)
}

@Composable
fun CambiarContrasenaContenido(
    estado: CambiarContrasenaUiState,
    onEvent: (CambiarContrasenaEvent) -> Unit,
) {
    val onAtras = { onEvent(CambiarContrasenaEvent.Volver) }
    val onNueva = { valor: String -> onEvent(CambiarContrasenaEvent.CambiarNueva(valor)) }
    val onRepetida = { valor: String -> onEvent(CambiarContrasenaEvent.CambiarRepetida(valor)) }
    val onGuardar = { onEvent(CambiarContrasenaEvent.Guardar) }
    Column(modifier = Modifier.fillMaxSize()) {
        CashinTopBar(titulo = stringResource(R.string.contrasena_titulo), onAtras = onAtras)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.pantalla, vertical = Espacio.s),
            verticalArrangement = Arrangement.spacedBy(Espacio.m),
        ) {
            Surface(color = CashinColores.fondoAvatar, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                Text(
                    stringResource(R.string.contrasena_ayuda),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(horizontal = Espacio.m, vertical = 10.dp),
                )
            }
            CashinCampoTexto(
                etiqueta = stringResource(R.string.campo_nueva_contrasena),
                valor = estado.nueva,
                onValorCambio = onNueva,
                esContrasena = true,
                error = estado.errorNueva?.let { stringResource(it) },
            )
            CashinCampoTexto(
                etiqueta = stringResource(R.string.campo_confirmar_contrasena),
                valor = estado.repetida,
                onValorCambio = onRepetida,
                esContrasena = true,
                accionIme = ImeAction.Done,
                onAccionIme = onGuardar,
                error = estado.errorRepetida?.let { stringResource(it) },
            )
            Text(
                stringResource(R.string.validacion_contrasena),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            estado.error?.let { Text(it.mensaje(), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error) }
        }
        CashinBoton(
            texto = stringResource(R.string.contrasena_guardar),
            onClick = onGuardar,
            cargando = estado.guardando,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Espacio.pantalla, vertical = Espacio.m),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF7EA)
@Composable
private fun CambiarContrasenaPreview() = CashinTheme {
    CambiarContrasenaContenido(CambiarContrasenaUiState(errorRepetida = R.string.validacion_no_coinciden), onEvent = {})
}

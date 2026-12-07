package org.ucb.cashin.perfil.presentation.screen

import org.koin.compose.viewmodel.koinViewModel
import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.ucb.cashin.R
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioEffect
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioUiState
import org.ucb.cashin.recordatorio.presentation.state.RecordatorioEvent
import org.ucb.cashin.recordatorio.presentation.viewmodel.RecordatorioViewModel
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.designsystem.components.CashinBoton
import org.ucb.cashin.designsystem.components.CashinTopBar
import org.ucb.cashin.designsystem.components.ImagenCashi
import org.ucb.cashin.designsystem.components.RecursoCashi
import org.ucb.cashin.designsystem.components.VarianteBoton
import org.ucb.cashin.designsystem.theme.CashinTheme
import org.ucb.cashin.designsystem.theme.Espacio

/** "Recordarme anotar": encender, elegir la hora y los días. Pide permiso de notificaciones si hace falta. */
@Composable
fun RecordatorioScreen(
    onAtras: () -> Unit,
    onGuardado: () -> Unit,
    viewModel: RecordatorioViewModel = koinViewModel(),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    val contexto = LocalContext.current
    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { viewModel.emitEvent(RecordatorioEvent.RevisarPermiso) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { efecto ->
            when (efecto) {
                RecordatorioEffect.Guardado -> onGuardado()
            }
        }
    }

    RecordatorioContenido(
        estado = estado,
        onAtras = onAtras,
        onActivo = { activo ->
            viewModel.emitEvent(RecordatorioEvent.Activo(activo))
            if (activo && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.emitEvent(RecordatorioEvent.RevisarPermiso)
            }
        },
        onHora = { hora, minuto -> viewModel.emitEvent(RecordatorioEvent.Hora(hora, minuto)) },
        onSoloLaborables = { viewModel.emitEvent(RecordatorioEvent.Laborables(it)) },
        onAbrirAjustes = {
            contexto.startActivity(
                Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                    .putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
            )
        },
        onGuardar = { viewModel.emitEvent(RecordatorioEvent.Guardar) },
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordatorioContenido(
    estado: RecordatorioUiState,
    onAtras: () -> Unit,
    onActivo: (Boolean) -> Unit,
    onHora: (Int, Int) -> Unit,
    onSoloLaborables: (Boolean) -> Unit,
    onAbrirAjustes: () -> Unit,
    onGuardar: () -> Unit,
) {
    val ajuste = estado.ajuste
    // Lo que el usuario escribe; solo se envía al ViewModel cuando es una hora válida.
    var textoHora by remember { mutableStateOf("%02d".format(ajuste.hora)) }
    var textoMinuto by remember { mutableStateOf("%02d".format(ajuste.minuto)) }
    val hora = textoHora.toIntOrNull()?.takeIf { it in 0..23 }
    val minuto = textoMinuto.toIntOrNull()?.takeIf { it in 0..59 }
    val horaValida = hora != null && minuto != null
    // Si el ajuste guardado llega después (o cambia desde fuera), se muestra en los campos.
    LaunchedEffect(ajuste.hora, ajuste.minuto) {
        if (textoHora.toIntOrNull() != ajuste.hora) textoHora = "%02d".format(ajuste.hora)
        if (textoMinuto.toIntOrNull() != ajuste.minuto) textoMinuto = "%02d".format(ajuste.minuto)
    }
    fun escribir(nuevaHora: String, nuevoMinuto: String) {
        textoHora = nuevaHora
        textoMinuto = nuevoMinuto
        val h = nuevaHora.toIntOrNull()?.takeIf { it in 0..23 }
        val m = nuevoMinuto.toIntOrNull()?.takeIf { it in 0..59 }
        if (h != null && m != null) onHora(h, m)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        CashinTopBar(titulo = stringResource(R.string.recordatorio_titulo), onAtras = onAtras)
        if (estado.error) {
            Text(
                stringResource(R.string.recordatorio_error_local),
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(horizontal = Espacio.pantalla),
            )
        }
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Espacio.pantalla, vertical = Espacio.s),
            verticalArrangement = Arrangement.spacedBy(Espacio.m),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ImagenCashi(RecursoCashi.RACHA, contentDescription = stringResource(R.string.avatar_descripcion), modifier = Modifier.size(150.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.5.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = Espacio.m, vertical = 12.dp)) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.recordatorio_activar), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                        Text(stringResource(R.string.recordatorio_activar_ayuda), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Switch(
                        checked = ajuste.activo,
                        enabled = !estado.ocupado,
                        onCheckedChange = onActivo,
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                    )
                }
            }

            if (estado.sinPermiso) {
                Surface(color = MaterialTheme.colorScheme.tertiaryContainer, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(horizontal = Espacio.m, vertical = 10.dp)) {
                        Text(stringResource(R.string.recordatorio_sin_permiso), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onBackground)
                        CashinBoton(texto = stringResource(R.string.recordatorio_abrir_ajustes), onClick = onAbrirAjustes, variante = VarianteBoton.TEXTO)
                    }
                }
            }

            if (ajuste.activo) {
                Text(
                    stringResource(R.string.recordatorio_hora),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth().padding(start = 12.dp),
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    CampoNumeroHora(
                        valor = textoHora,
                        etiqueta = stringResource(R.string.recordatorio_campo_hora),
                        error = hora == null,
                        onValor = { escribir(it, textoMinuto) },
                    )
                    Text(
                        text = ":",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = Espacio.s),
                    )
                    CampoNumeroHora(
                        valor = textoMinuto,
                        etiqueta = stringResource(R.string.recordatorio_campo_minutos),
                        error = minuto == null,
                        onValor = { escribir(textoHora, it) },
                    )
                }
                if (!horaValida) {
                    Text(
                        text = stringResource(R.string.recordatorio_hora_invalida),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(Espacio.s), modifier = Modifier.fillMaxWidth()) {
                    listOf(false to R.string.recordatorio_todos, true to R.string.recordatorio_laborables).forEach { (solo, texto) ->
                        FilterChip(
                            selected = ajuste.soloLaborables == solo,
                            onClick = { onSoloLaborables(solo) },
                            label = { Text(stringResource(texto)) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            ),
                        )
                    }
                }
            }
        }
        CashinBoton(
            texto = stringResource(R.string.recordatorio_guardar),
            onClick = onGuardar,
            habilitado = !estado.ocupado && (!ajuste.activo || horaValida),
            modifier = Modifier.fillMaxWidth().padding(horizontal = Espacio.pantalla, vertical = Espacio.m),
        )
    }
}

/** Campo grande para escribir la hora o los minutos (solo números, hasta 2 dígitos). */
@Composable
private fun CampoNumeroHora(
    valor: String,
    etiqueta: String,
    error: Boolean,
    onValor: (String) -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        OutlinedTextField(
            value = valor,
            onValueChange = { nuevo -> if (nuevo.length <= 2 && nuevo.all(Char::isDigit)) onValor(nuevo) },
            singleLine = true,
            isError = error,
            textStyle = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Next),
            shape = RoundedCornerShape(18.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                focusedBorderColor = MaterialTheme.colorScheme.primary,
                unfocusedBorderColor = MaterialTheme.colorScheme.outline,
            ),
            modifier = Modifier
                .width(104.dp)
                .onFocusChanged { foco ->
                    // Al salir del campo se completa con cero: 7 → 07.
                    if (!foco.isFocused && valor.length == 1) onValor("0$valor")
                },
        )
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = Espacio.xs),
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF7EA, heightDp = 800)
@Composable
private fun RecordatorioPreview() = CashinTheme {
    RecordatorioContenido(RecordatorioUiState(ajuste = AjusteRecordatorio(activo = true)), {}, {}, { _, _ -> }, {}, {}, {})
}

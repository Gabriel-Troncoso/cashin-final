package org.ucb.cashin.metas.presentation.screen

import org.ucb.cashin.metas.presentation.state.DetalleMetaEffect
import org.ucb.cashin.metas.presentation.state.DetalleMetaEvent
import org.ucb.cashin.metas.presentation.state.DetalleMetaUiState
import org.ucb.cashin.metas.presentation.state.alcanzada
import org.ucb.cashin.metas.presentation.state.faltante
import org.ucb.cashin.metas.presentation.state.porcentaje
import org.ucb.cashin.metas.presentation.viewmodel.DetalleMetaViewModel
import org.koin.compose.viewmodel.koinViewModel
import org.koin.core.parameter.parametersOf
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.ucb.cashin.R
import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.TipoAporte
import org.ucb.cashin.designsystem.components.AvatarBurbuja
import org.ucb.cashin.designsystem.components.BarraProgreso
import org.ucb.cashin.designsystem.components.CashinBoton
import org.ucb.cashin.designsystem.components.CashinCampoMonto
import org.ucb.cashin.designsystem.components.CashinCampoTexto
import org.ucb.cashin.designsystem.components.CashinTarjeta
import org.ucb.cashin.designsystem.components.CashinTopBar
import org.ucb.cashin.designsystem.components.Emocion
import org.ucb.cashin.designsystem.components.EstadoCargando
import org.ucb.cashin.designsystem.components.EstadoError
import org.ucb.cashin.designsystem.components.RecursoCashi
import org.ucb.cashin.designsystem.components.TarjetaJuego
import org.ucb.cashin.designsystem.components.VarianteBoton
import org.ucb.cashin.designsystem.components.mensaje
import org.ucb.cashin.designsystem.theme.CashinColores
import org.ucb.cashin.designsystem.theme.CashinTheme
import org.ucb.cashin.designsystem.theme.Espacio
import org.ucb.cashin.core.util.Formato
import java.math.BigDecimal

/**
 * Detalle de una meta. Avance con barra, monto y porcentaje;
 * botones para anotar un ahorro o un retiro; y la lista de lo anotado.
 * Al completarla suma 100 XP.
 */
@Composable
fun DetalleMetaScreen(
    metaId: String,
    onAtras: () -> Unit,
    onEditar: () -> Unit,
    onCancelada: () -> Unit,
    viewModel: DetalleMetaViewModel = koinViewModel { parametersOf(metaId) },
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Se recarga cada vez que se entra (por ejemplo al volver de editar la meta).
    LaunchedEffect(Unit) { viewModel.emitEvent(DetalleMetaEvent.Cargar) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { efecto ->
            when (efecto) {
                DetalleMetaEffect.NavegarAEditar -> onEditar()
                DetalleMetaEffect.NavegarAtras -> onAtras()
                DetalleMetaEffect.Cancelada -> onCancelada()
            }
        }
    }

    DetalleMetaContenido(estado = estado, onEvent = viewModel::emitEvent)
}

/** Solo dibuja. Estados: cargando, error o la meta con sus movimientos. */
@Composable
fun DetalleMetaContenido(
    estado: DetalleMetaUiState,
    onEvent: (DetalleMetaEvent) -> Unit,
) {
    val onAtras = { onEvent(DetalleMetaEvent.Volver) }
    val onEditar = { onEvent(DetalleMetaEvent.Editar) }
    val onReintentar = { onEvent(DetalleMetaEvent.Cargar) }
    val onAbrirDialogo = { tipo: TipoAporte -> onEvent(DetalleMetaEvent.AbrirDialogo(tipo)) }
    val onCerrarDialogo = { onEvent(DetalleMetaEvent.CerrarDialogo) }
    val onMontoAporteCambio = { valor: String -> onEvent(DetalleMetaEvent.CambiarMontoAporte(valor)) }
    val onNotaAporteCambio = { valor: String -> onEvent(DetalleMetaEvent.CambiarNotaAporte(valor)) }
    val onGuardarAporte = { onEvent(DetalleMetaEvent.GuardarAporte) }
    val onCompletarMeta = { onEvent(DetalleMetaEvent.Completar) }
    val onCancelarMeta = { onEvent(DetalleMetaEvent.Cancelar) }
    var confirmarCancelar by remember { mutableStateOf(false) }
    val avance = estado.avance

    Column(modifier = Modifier.fillMaxSize()) {
        CashinTopBar(
            titulo = avance?.nombre ?: stringResource(R.string.nav_metas),
            onAtras = onAtras,
            acciones = {
                if (avance != null) {
                    IconButton(onClick = onEditar, enabled = !estado.cambiandoEstado) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.metas_editar),
                            tint = MaterialTheme.colorScheme.onBackground,
                        )
                    }
                    IconButton(onClick = { confirmarCancelar = true }, enabled = !estado.cambiandoEstado) {
                        Icon(
                            imageVector = Icons.Outlined.Delete,
                            contentDescription = stringResource(R.string.metas_cancelar),
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                }
            },
        )

        when {
            estado.cargando -> EstadoCargando()

            estado.error != null || avance == null -> EstadoError(
                mensaje = (estado.error ?: ErrorApp.DESCONOCIDO).mensaje(),
                onReintentar = onReintentar,
            )

            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = Espacio.pantalla, vertical = Espacio.s),
                    verticalArrangement = Arrangement.spacedBy(Espacio.m),
                    modifier = Modifier.weight(1f),
                ) {
                    item(key = "avance") { TarjetaAvance(avance = avance, completada = estado.completada) }

                    if (estado.completada) {
                        item(key = "celebracion") {
                            AvatarBurbuja(
                                mensaje = stringResource(
                                    if (estado.recienCompletada) R.string.metas_completada_xp else R.string.metas_completada_mensaje,
                                ),
                                emocion = Emocion.CELEBRANDO,
                                recurso = RecursoCashi.META_COMPLETADA,
                            )
                        }
                    }

                    item(key = "titulo-movimientos") {
                        Text(
                            text = stringResource(R.string.metas_movimientos),
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.padding(top = Espacio.s),
                        )
                    }

                    if (estado.aportes.isEmpty()) {
                        item(key = "sin-movimientos") {
                            Text(
                                text = stringResource(R.string.metas_sin_movimientos),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                            )
                        }
                    } else {
                        items(estado.aportes, key = { it.id }) { aporte -> FilaAporte(aporte) }
                    }
                }

                // Una meta completada ya no recibe ahorros ni retiros.
                if (!estado.completada) {
                    BotonesMeta(
                        avance = avance,
                        estado = estado,
                        onAbrirDialogo = onAbrirDialogo,
                        onCompletarMeta = onCompletarMeta,
                    )
                }
            }
        }
    }

    if (estado.dialogoTipo != null && avance != null) {
        DialogoAporte(
            tipo = estado.dialogoTipo,
            totalAhorrado = avance.totalAhorrado,
            estado = estado,
            onMontoCambio = onMontoAporteCambio,
            onNotaCambio = onNotaAporteCambio,
            onGuardar = onGuardarAporte,
            onCerrar = onCerrarDialogo,
        )
    }

    if (confirmarCancelar && avance != null) {
        AlertDialog(
            onDismissRequest = { confirmarCancelar = false },
            title = { Text(stringResource(R.string.metas_cancelar_titulo)) },
            text = { Text(stringResource(R.string.metas_cancelar_mensaje, avance.nombre)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        confirmarCancelar = false
                        onCancelarMeta()
                    },
                ) {
                    Text(stringResource(R.string.metas_cancelar), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCancelar = false }) {
                    Text(stringResource(R.string.accion_cancelar))
                }
            },
            containerColor = MaterialTheme.colorScheme.background,
        )
    }
}

/** Fijos abajo: uno debajo del otro y de borde a borde. Al llegar al objetivo, lo principal es completarla. */
@Composable
private fun BotonesMeta(
    avance: AvanceMeta,
    estado: DetalleMetaUiState,
    onAbrirDialogo: (TipoAporte) -> Unit,
    onCompletarMeta: () -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Espacio.s),
        modifier = Modifier.padding(horizontal = Espacio.pantalla, vertical = Espacio.s),
    ) {
        estado.errorEstado?.let { error -> MensajeError(error.mensaje()) }
        if (estado.avisoNoLlega) MensajeError(stringResource(R.string.metas_todavia_no_llega))

        if (avance.alcanzada) {
            CashinBoton(
                texto = stringResource(R.string.metas_marcar_completada),
                onClick = onCompletarMeta,
                cargando = estado.cambiandoEstado,
            )
        } else {
            CashinBoton(
                texto = stringResource(R.string.metas_anotar_ahorro),
                onClick = { onAbrirDialogo(TipoAporte.AHORRO) },
                icono = Icons.Outlined.Add,
            )
        }
        CashinBoton(
            texto = stringResource(R.string.metas_anotar_retiro),
            onClick = { onAbrirDialogo(TipoAporte.RETIRO) },
            variante = VarianteBoton.SECUNDARIO,
            icono = Icons.Outlined.Remove,
            grosorBorde = 2.5.dp,
            // Sin nada ahorrado no hay qué retirar.
            habilitado = avance.totalAhorrado.signum() > 0,
        )
    }
}

/**
 * "Bs 350,00" grande, "de Bs 2.500,00", la barra y "14 % · Te faltan Bs 2.150,00".
 * Si ya está completada, lo dice arriba.
 */
@Composable
private fun TarjetaAvance(avance: AvanceMeta, completada: Boolean) {
    TarjetaJuego {
        if (completada) {
            Text(
                text = stringResource(R.string.metas_estado_completada),
                style = MaterialTheme.typography.labelLarge,
                color = CashinColores.ingreso,
                modifier = Modifier.padding(bottom = Espacio.xs),
            )
        }
        Text(
            text = stringResource(R.string.metas_ahorrado),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Text(
            text = Formato.monto(avance.totalAhorrado),
            style = MaterialTheme.typography.displaySmall,
            color = MaterialTheme.colorScheme.secondary,
        )
        Text(
            text = stringResource(R.string.metas_de_objetivo, Formato.monto(avance.montoObjetivo)),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = Espacio.m),
        )
        BarraProgreso(progreso = avance.progreso)
        Text(
            text = if (avance.alcanzada) {
                stringResource(R.string.metas_alcanzada)
            } else {
                stringResource(R.string.metas_porcentaje_falta, avance.porcentaje, Formato.monto(avance.faltante))
            },
            style = MaterialTheme.typography.labelLarge,
            color = if (avance.alcanzada) CashinColores.ingreso else MaterialTheme.colorScheme.secondary,
            modifier = Modifier.padding(top = Espacio.s),
        )
        avance.fechaLimite?.let { fecha ->
            Text(
                text = stringResource(R.string.metas_hasta, Formato.fechaEnFrase(fecha)),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = Espacio.xs),
            )
        }
    }
}

@Composable
private fun FilaAporte(aporte: AporteMeta) {
    val esRetiro = aporte.tipo == TipoAporte.RETIRO
    CashinTarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(if (esRetiro) R.string.metas_retiro else R.string.metas_ahorro),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Text(
                    text = aporte.nota?.let { stringResource(R.string.historial_hora_nota, Formato.encabezadoDia(aporte.fecha), it) }
                        ?: Formato.encabezadoDia(aporte.fecha),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Text(
                text = Formato.montoConSigno(aporte.monto, esGasto = esRetiro),
                style = MaterialTheme.typography.titleMedium,
                color = if (esRetiro) CashinColores.gasto else CashinColores.ingreso,
            )
        }
    }
}

/** Monto y nota opcional. En un retiro recuerda cuánto hay ahorrado. */
@Composable
private fun DialogoAporte(
    tipo: TipoAporte,
    totalAhorrado: BigDecimal,
    estado: DetalleMetaUiState,
    onMontoCambio: (String) -> Unit,
    onNotaCambio: (String) -> Unit,
    onGuardar: () -> Unit,
    onCerrar: () -> Unit,
) {
    val esRetiro = tipo == TipoAporte.RETIRO
    val textoErrorMonto = estado.errorMontoAporte?.let { id ->
        if (id == R.string.metas_error_retiro) stringResource(id, Formato.monto(totalAhorrado)) else stringResource(id)
    }

    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text(stringResource(if (esRetiro) R.string.metas_anotar_retiro else R.string.metas_anotar_ahorro)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(Espacio.m)) {
                if (esRetiro) {
                    Text(
                        text = stringResource(R.string.metas_disponible_retirar, Formato.monto(totalAhorrado)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                }
                CashinCampoMonto(
                    valor = estado.montoAporte,
                    onValorCambio = onMontoCambio,
                    etiqueta = stringResource(R.string.anotar_monto),
                    error = textoErrorMonto,
                    colorMonto = if (esRetiro) CashinColores.gasto else CashinColores.ingreso,
                    habilitado = !estado.guardandoAporte,
                )
                CashinCampoTexto(
                    etiqueta = stringResource(R.string.anotar_nota),
                    valor = estado.notaAporte,
                    onValorCambio = onNotaCambio,
                    accionIme = ImeAction.Done,
                    habilitado = !estado.guardandoAporte,
                )
                estado.errorAporte?.let { MensajeError(it.mensaje()) }
            }
        },
        confirmButton = {
            TextButton(onClick = onGuardar, enabled = !estado.guardandoAporte) {
                Text(stringResource(R.string.anotar_guardar))
            }
        },
        dismissButton = {
            TextButton(onClick = onCerrar, enabled = !estado.guardandoAporte) {
                Text(stringResource(R.string.accion_cancelar))
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
    )
}

@Composable
private fun MensajeError(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.error,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Espacio.xs),
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF7EA, heightDp = 900)
@Composable
private fun DetalleMetaPreview() = CashinTheme {
    DetalleMetaContenido(
        estado = DetalleMetaUiState(
            cargando = false,
            avance = AvanceMeta(
                metaId = "1", usuarioId = "u", nombre = "Celular nuevo",
                montoObjetivo = BigDecimal("2500.00"), fechaLimite = Formato.hoy().plusMonths(5),
                estado = EstadoMeta.ACTIVA, totalAhorrado = BigDecimal("350.00"),
            ),
            aportes = listOf(
                AporteMeta(id = "a1", metaId = "1", tipo = TipoAporte.AHORRO, monto = BigDecimal("400.00"), fecha = Formato.hoy(), nota = "Sueldo"),
                AporteMeta(id = "a2", metaId = "1", tipo = TipoAporte.RETIRO, monto = BigDecimal("50.00"), fecha = Formato.hoy().minusDays(3)),
            ),
        ),
        onEvent = {},
    )
}

package org.ucb.cashin.inicio.presentation.screen

import org.ucb.cashin.inicio.presentation.viewmodel.InicioViewModel
import org.ucb.cashin.inicio.presentation.state.InicioEffect
import org.ucb.cashin.inicio.presentation.state.InicioEvent
import org.ucb.cashin.inicio.presentation.state.InicioUiState
import org.koin.compose.viewmodel.koinViewModel
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.ucb.cashin.R
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.ProgresoDesafio
import org.ucb.cashin.model.ReglaDesafio
import org.ucb.cashin.designsystem.components.AvatarImagen
import org.ucb.cashin.designsystem.components.BarraEstadisticas
import org.ucb.cashin.designsystem.components.BarraProgreso
import org.ucb.cashin.designsystem.components.CashinBoton
import org.ucb.cashin.designsystem.components.ChipSube
import org.ucb.cashin.designsystem.components.Confeti
import org.ucb.cashin.designsystem.components.Emocion
import org.ucb.cashin.designsystem.components.EstadoCargando
import org.ucb.cashin.designsystem.components.EstadoError
import org.ucb.cashin.designsystem.components.RecursoCashi
import org.ucb.cashin.designsystem.components.TarjetaJuego
import org.ucb.cashin.designsystem.components.mensaje
import org.ucb.cashin.desafios.presentation.screen.ProgresoDeDesafio
import org.ucb.cashin.desafios.presentation.screen.ResultadoDesafioDialogo
import org.ucb.cashin.metas.presentation.state.alcanzada
import org.ucb.cashin.metas.presentation.state.faltante
import org.ucb.cashin.metas.presentation.state.porcentaje
import org.ucb.cashin.designsystem.theme.CashinColores
import org.ucb.cashin.designsystem.theme.CashinTheme
import org.ucb.cashin.designsystem.theme.Espacio
import org.ucb.cashin.designsystem.theme.Naranja
import org.ucb.cashin.designsystem.theme.NaranjaRelieve
import org.ucb.cashin.core.util.Formato
import java.math.BigDecimal

private val SEPARACION_BLOQUES = 10.dp
private val TAMANO_CASHI = 210.dp
private val FOCO_CONFETI = 300.dp

/**
 * Inicio muestra el saludo, la racha, la meta principal, los totales del mes y un desafío.
 */
@Composable
fun InicioScreen(
    onAbrirDesafios: () -> Unit,
    onMetaClick: (metaId: String) -> Unit,
    onNuevaMeta: () -> Unit,
    onAbrirRacha: () -> Unit = {},
    viewModel: InicioViewModel = koinViewModel(),
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    // Se recarga cada vez que se entra a Inicio (por ejemplo, después de anotar).
    LaunchedEffect(Unit) { viewModel.emitEvent(InicioEvent.Cargar) }

    LaunchedEffect(Unit) {
        viewModel.effect.collect { efecto ->
            when (efecto) {
                is InicioEffect.NavegarAMeta -> onMetaClick(efecto.metaId)
                InicioEffect.NavegarANuevaMeta -> onNuevaMeta()
                InicioEffect.NavegarADesafios -> onAbrirDesafios()
                InicioEffect.NavegarARacha -> onAbrirRacha()
            }
        }
    }

    InicioContenido(estado = estado, onEvent = viewModel::emitEvent)

    // Si al abrir Inicio se cerró un desafío, se muestra la animación (cumplido o fallido).
    estado.resultadosDesafios.firstOrNull()?.let { desafio ->
        ResultadoDesafioDialogo(
            desafio = desafio,
            onCerrar = { viewModel.emitEvent(InicioEvent.ResultadoVisto) },
            onOtroReto = { viewModel.emitEvent(InicioEvent.OtroReto) },
        )
    }
}

/** Solo dibuja. Muestra la carga, el error con "Reintentar" o el resumen. */
@Composable
fun InicioContenido(
    estado: InicioUiState,
    onEvent: (InicioEvent) -> Unit,
) {
    val onReintentar = { onEvent(InicioEvent.Cargar) }
    val onMetaClick = { metaId: String -> onEvent(InicioEvent.AbrirMeta(metaId)) }
    val onNuevaMeta = { onEvent(InicioEvent.NuevaMeta) }
    val onAbrirDesafios = { onEvent(InicioEvent.AbrirDesafios) }
    val onAbrirRacha = { onEvent(InicioEvent.AbrirRacha) }

    when {
        estado.cargando -> EstadoCargando()

        estado.error != null -> EstadoError(
            mensaje = estado.error.mensaje(),
            onReintentar = onReintentar,
        )

        else -> Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = Espacio.pantalla, end = Espacio.pantalla, top = Espacio.l, bottom = Espacio.m),
                verticalArrangement = Arrangement.spacedBy(SEPARACION_BLOQUES),
            ) {
                Encabezado(estado, onAbrirRacha)
                if (estado.hayDesafiosNuevos) AvisoDesafiosNuevos(onAbrirDesafios)
                MensajeDeCashi(estado)
                if (estado.metasDisponibles) {
                    val meta = estado.metaPrincipal
                    if (meta != null) {
                        TarjetaTuMeta(meta, onClick = { onMetaClick(meta.metaId) })
                    } else {
                        TarjetaSinMetas(estado.tieneMetasCompletadas, onNuevaMeta)
                    }
                }
                TarjetaEsteMes(estado)
                TarjetaTuReto(estado.retoPrincipal, estado.progresoDesafios, onAbrirDesafios)
            }

            estado.subioANivel?.let { nivel -> key(nivel) { ConfetiDeNivel() } }
        }
    }
}

@Composable
private fun ConfetiDeNivel() {
    var visible by remember { mutableStateOf(true) }
    val hapticos = LocalHapticFeedback.current
    LaunchedEffect(Unit) { hapticos.performHapticFeedback(HapticFeedbackType.LongPress) }
    if (visible) Confeti(foco = FOCO_CONFETI, onFin = { visible = false })
}

/** El saludo y debajo la racha y el nivel; al subir de nivel, los XP ganados suben al costado. */
@Composable
private fun Encabezado(estado: InicioUiState, onAbrirRacha: () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = stringResource(R.string.inicio_saludo, estado.nombre),
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            BarraEstadisticas(
                racha = estado.racha,
                rachaEnRiesgo = estado.rachaEnRiesgo,
                nivel = estado.nivel,
                xp = estado.xp,
                resaltarNivel = estado.subioANivel != null,
                onRachaClick = onAbrirRacha,
            )
            Spacer(Modifier.weight(1f))
            estado.xpGanado?.let { xp ->
                key(xp) { ChipSube(stringResource(R.string.inicio_xp_ganado, xp), Naranja) }
            }
        }
    }
}

/** Una sola línea, solo cuando llegan retos. */
@Composable
private fun AvisoDesafiosNuevos(onVer: () -> Unit) {
    Surface(
        onClick = onVer,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.tertiaryContainer,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 13.dp, vertical = 12.dp),
        ) {
            Text(
                text = stringResource(R.string.desafios_nuevos_titulo),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.inicio_ver),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
            )
        }
    }
}

@Composable
private fun MensajeDeCashi(estado: InicioUiState) {
    val nivel = estado.subioANivel
    val emocion = if (nivel != null) Emocion.CELEBRANDO else Emocion.FELIZ
    val texto = if (nivel != null) {
        stringResource(R.string.inicio_subiste_nivel, nivel)
    } else {
        estado.mensajeCashi ?: stringResource(R.string.inicio_cashi_saludo)
    }
    val colorGlobo = CashinColores.fondoAvatar
    val escala = remember { Animatable(0.75f) }
    LaunchedEffect(Unit) {
        escala.animateTo(1f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessLow))
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = SEPARACION_BLOQUES + 2.dp),
    ) {
        Surface(
            color = colorGlobo,
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
            )
        }
        Canvas(modifier = Modifier.size(width = 24.dp, height = 12.dp)) {
            val cola = Path().apply {
                moveTo(0f, 0f)
                lineTo(size.width, 0f)
                lineTo(size.width / 2, size.height)
                close()
            }
            drawPath(cola, colorGlobo)
        }
        AvatarImagen(
            emocion = emocion,
            tamano = TAMANO_CASHI,
            recurso = if (nivel != null) RecursoCashi.SUBIDA_NIVEL else RecursoCashi.FELIZ,
            modifier = Modifier.graphicsLayer {
                transformOrigin = TransformOrigin(0.5f, 1f)
                scaleX = escala.value
                scaleY = escala.value
            },
        )
    }
}

@Composable
private fun TarjetaTuMeta(meta: AvanceMeta, onClick: () -> Unit) {
    val principal = if (meta.alcanzada) {
        stringResource(R.string.metas_objetivo_llegado)
    } else {
        stringResource(R.string.metas_te_faltan, Formato.monto(meta.faltante))
    }
    TarjetaJuego(onClick = onClick, conRelleno = false) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 4.dp)) {
            Text(
                text = stringResource(R.string.inicio_tu_meta),
                style = MaterialTheme.typography.bodySmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = meta.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = stringResource(R.string.inicio_porcentaje, meta.porcentaje),
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = NaranjaRelieve,
                )
            }
        }
        BarraProgreso(progreso = meta.progreso, modifier = Modifier.padding(horizontal = 14.dp))
        Column(modifier = Modifier.padding(start = 14.dp, end = 8.dp, top = 8.dp, bottom = 6.dp)) {
            Text(
                text = principal,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = MaterialTheme.typography.labelMedium.fontSize),
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            )
            if (meta.alcanzada) {
                Text(
                    text = stringResource(R.string.inicio_marcala),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text(
                    text = stringResource(R.string.inicio_ver_meta),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
    }
}

@Composable
private fun TarjetaSinMetas(tieneCompletadas: Boolean, onNuevaMeta: () -> Unit) {
    TarjetaJuego {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Icon(
                imageVector = Icons.Outlined.EmojiEvents,
                contentDescription = null,
                tint = CashinColores.xp,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = stringResource(if (tieneCompletadas) R.string.inicio_sin_activas_titulo else R.string.metas_vacio_titulo),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            )
            Text(
                text = stringResource(R.string.metas_vacio_mensaje),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Espacio.xs, bottom = Espacio.s),
            )
            CashinBoton(
                texto = stringResource(if (tieneCompletadas) R.string.metas_nueva else R.string.metas_vacio_accion),
                onClick = onNuevaMeta,
            )
        }
    }
}

/** Totales de las anotaciones del mes. */
@Composable
private fun TarjetaEsteMes(estado: InicioUiState) {
    val color = MaterialTheme.colorScheme.onSecondary
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondary,
        contentColor = color,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 12.dp)) {
            Text(
                text = stringResource(R.string.inicio_este_mes, Formato.nombreMes(Formato.hoy())),
                style = MaterialTheme.typography.bodySmall,
                color = color.copy(alpha = 0.82f),
            )
            HorizontalDivider(modifier = Modifier.padding(vertical = Espacio.s), color = color.copy(alpha = 0.2f))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TotalDelMes(stringResource(R.string.inicio_gastos), estado.totalGastos, Modifier.weight(1f))
                TotalDelMes(stringResource(R.string.inicio_ingresos), estado.totalIngresos, Modifier.weight(1f))
                TotalDelMes(stringResource(R.string.inicio_diferencia_corta), estado.diferencia, Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun TotalDelMes(etiqueta: String, monto: BigDecimal, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondary.copy(alpha = 0.82f),
        )
        Text(
            text = Formato.monto(monto),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
        )
    }
}

/** Un solo reto; los demás están en "Ver todos". Si todavía no llegaron, avisa que llegan cada lunes. */
@Composable
private fun TarjetaTuReto(reto: Desafio?, progreso: Map<String, ProgresoDesafio>, onClick: () -> Unit) {
    TarjetaJuego(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = Icons.Outlined.EmojiEvents,
                contentDescription = null,
                tint = CashinColores.xp,
                modifier = Modifier
                    .padding(end = Espacio.s)
                    .size(22.dp),
            )
            Text(
                text = stringResource(R.string.inicio_tu_reto),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.inicio_ver_desafios),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }
        if (reto == null) {
            Text(
                text = stringResource(R.string.inicio_sin_desafios),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = Espacio.s),
            )
        } else {
            Text(
                text = reto.titulo,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = Espacio.s, bottom = Espacio.xs),
            )
            ProgresoDeDesafio(desafio = reto, progreso = progreso[reto.id])
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFCF7EA, heightDp = 800)
@Composable
private fun InicioPreview() = CashinTheme {
    InicioContenido(
        estado = InicioUiState(
            nombre = "Carlos",
            totalGastos = BigDecimal("2050.00"),
            totalIngresos = BigDecimal("3200.00"),
            racha = 4,
            anotoHoy = true,
            nivel = 2,
            xp = 230,
            metaPrincipal = AvanceMeta(
                metaId = "1", usuarioId = "u", nombre = "Celular nuevo",
                montoObjetivo = BigDecimal("2500.00"), estado = EstadoMeta.ACTIVA, totalAhorrado = BigDecimal("1051.00"),
            ),
            metasDisponibles = true,
            retoPrincipal = Desafio(
                id = "d1", usuarioId = "u", titulo = "Alimentación bajo control",
                periodo = PeriodoDesafio.SEMANAL, regla = ReglaDesafio.LIMITE_CATEGORIA,
                categoriaId = "c1", montoLimite = BigDecimal("175.00"),
                fechaInicio = Formato.hoy().minusDays(2), fechaFin = Formato.hoy().plusDays(4),
            ),
            progresoDesafios = mapOf("d1" to ProgresoDesafio("d1", BigDecimal("90.00"), 3)),
            hayDesafiosNuevos = true,
            cargando = false,
        ),
        onEvent = {},
    )
}

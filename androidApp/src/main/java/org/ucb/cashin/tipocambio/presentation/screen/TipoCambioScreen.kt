package org.ucb.cashin.tipocambio.presentation.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import org.koin.compose.viewmodel.koinViewModel
import org.ucb.cashin.R
import org.ucb.cashin.designsystem.components.CashinTopBar
import org.ucb.cashin.tipocambio.presentation.state.TipoCambioEvent
import org.ucb.cashin.tipocambio.presentation.state.TipoCambioUiState
import org.ucb.cashin.tipocambio.presentation.viewmodel.TipoCambioViewModel
import java.text.NumberFormat
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle

@Composable
fun TipoCambioScreen(onAtras: () -> Unit, viewModel: TipoCambioViewModel = koinViewModel()) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()
    TipoCambioContenido(estado, onAtras, viewModel::emitEvent)
}

@Composable
fun TipoCambioContenido(estado: TipoCambioUiState, onAtras: () -> Unit, onEvento: (TipoCambioEvent) -> Unit) {
    Column(Modifier.fillMaxSize()) {
        CashinTopBar(titulo = stringResource(R.string.tipo_cambio), onAtras = onAtras)
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            estado.tasa?.let { tasa ->
                val monto = NumberFormat.getNumberInstance().apply { maximumFractionDigits = 4 }.format(tasa.bolivianos)
                Text(stringResource(R.string.tipo_cambio_tasa, monto), style = MaterialTheme.typography.headlineSmall)
                val fecha = Instant.ofEpochSecond(tasa.actualizadoEn).atZone(ZoneId.of("America/La_Paz"))
                Text(stringResource(R.string.tipo_cambio_fecha, DateTimeFormatter.ofLocalizedDateTime(FormatStyle.MEDIUM).format(fecha)))
                if (tasa.desdeCache) Text(stringResource(R.string.tipo_cambio_cache))
            }
            if (estado.error) Text(stringResource(R.string.tipo_cambio_error))
            Button(onClick = { onEvento(TipoCambioEvent.Actualizar) }, enabled = !estado.cargando) {
                Text(stringResource(if (estado.cargando) R.string.tipo_cambio_cargando else R.string.tipo_cambio_actualizar))
            }
        }
    }
}

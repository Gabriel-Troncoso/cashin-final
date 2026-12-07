package org.ucb.cashin.designsystem.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.util.mensajeRes

@Composable
fun ErrorApp.mensaje(): String = stringResource(mensajeRes())

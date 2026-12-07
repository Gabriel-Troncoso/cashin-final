package org.ucb.cashin

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.ucb.cashin.recordatorio.presentation.RecordatorioUiState
import org.ucb.cashin.tipocambio.domain.model.TipoCambio
import org.ucb.cashin.tipocambio.presentation.TipoCambioContenido
import org.ucb.cashin.tipocambio.presentation.TipoCambioEvent
import org.ucb.cashin.tipocambio.presentation.TipoCambioUiState
import org.ucb.cashin.auth.presentation.screen.LoginContenido
import org.ucb.cashin.auth.presentation.state.LoginUiState
import org.ucb.cashin.metas.presentation.screen.MetasContenido
import org.ucb.cashin.metas.presentation.viewmodel.MetasUiState
import org.ucb.cashin.perfil.presentation.screen.RecordatorioContenido
import org.ucb.cashin.registros.presentation.screen.AnotarContenido
import org.ucb.cashin.registros.presentation.viewmodel.AnotarUiState
import org.ucb.cashin.designsystem.theme.CashinTheme
import java.text.NumberFormat

class CashinPantallasTest {
    @get:Rule val compose = createComposeRule()
    private val contexto get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test fun muestraTasaGuardadaYDespachaActualizar() {
        var actualizo = false
        compose.setContent {
            CashinTheme {
                TipoCambioContenido(TipoCambioUiState(TipoCambio(7.25, 1_800_000_000, true)), {}) {
                    actualizo = it == TipoCambioEvent.ACTUALIZAR
                }
            }
        }
        compose.onNodeWithText(contexto.getString(R.string.tipo_cambio_cache)).assertIsDisplayed()
        compose.onNodeWithText(contexto.getString(R.string.tipo_cambio_tasa, NumberFormat.getNumberInstance().format(7.25))).assertIsDisplayed()
        compose.onNodeWithText(contexto.getString(R.string.tipo_cambio_actualizar)).performClick()
        compose.runOnIdle { assertTrue(actualizo) }
    }

    @Test fun interruptorDelRecordatorioCambiaDeEstado() {
        val switch = SemanticsMatcher.keyIsDefined(androidx.compose.ui.semantics.SemanticsProperties.ToggleableState)
        compose.setContent {
            var estado by remember { mutableStateOf(RecordatorioUiState()) }
            CashinTheme {
                RecordatorioContenido(estado, {}, { estado = estado.copy(ajuste = estado.ajuste.copy(activo = it)) },
                    { _, _ -> }, {}, {}, {})
            }
        }
        compose.onNode(switch).assertIsOff().performClick().assertIsOn()
    }

    @Test fun inicioDeSesionMuestraErrorDeCorreo() {
        compose.setContent {
            CashinTheme {
                LoginContenido(LoginUiState(correo = "invalido", errorCorreo = R.string.validacion_correo),
                    remember { SnackbarHostState() }, {}, {}, {}, {})
            }
        }
        compose.onNodeWithText(contexto.getString(R.string.validacion_correo)).assertIsDisplayed()
    }

    @Test fun metasMuestraEstadoVacio() {
        compose.setContent {
            CashinTheme { MetasContenido(MetasUiState(cargando = false), {}, {}, {}, {}) }
        }
        compose.onNodeWithText(contexto.getString(R.string.metas_vacio_titulo)).assertIsDisplayed()
    }

    @Test fun anotarMuestraErrorCuandoFaltaMonto() {
        compose.setContent {
            CashinTheme {
                AnotarContenido(AnotarUiState(errorMonto = R.string.validacion_monto, cargandoCategorias = false),
                    {}, {}, {}, {}, {}, {}, {}, {}, {}, null)
            }
        }
        compose.onNodeWithText(contexto.getString(R.string.validacion_monto)).assertIsDisplayed()
    }
}

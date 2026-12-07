package org.ucb.cashin

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.ucb.cashin.auth.presentation.screen.CrearCuentaContenido
import org.ucb.cashin.auth.presentation.state.CrearCuentaEvent
import org.ucb.cashin.auth.presentation.state.CrearCuentaUiState
import org.ucb.cashin.categorias.presentation.screen.CategoriasContenido
import org.ucb.cashin.categorias.presentation.state.CategoriasUiState
import org.ucb.cashin.core.util.MonedaActual
import org.ucb.cashin.designsystem.theme.CashinTheme
import org.ucb.cashin.deudas.presentation.screen.DeudasContenido
import org.ucb.cashin.deudas.presentation.state.DeudasUiState
import org.ucb.cashin.metas.presentation.screen.NuevaMetaContenido
import org.ucb.cashin.metas.presentation.state.NuevaMetaEvent
import org.ucb.cashin.metas.presentation.state.NuevaMetaUiState
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.moneda.domain.model.ConversionMoneda
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.perfil.presentation.screen.EditarPerfilContenido
import org.ucb.cashin.perfil.presentation.state.EditarPerfilEvent
import org.ucb.cashin.perfil.presentation.state.EditarPerfilUiState
import org.ucb.cashin.planificados.presentation.screen.PlanificadosContenido
import org.ucb.cashin.planificados.presentation.state.PlanificadosUiState
import org.ucb.cashin.registros.presentation.screen.AnotarContenido
import org.ucb.cashin.registros.presentation.state.AnotarEvent
import org.ucb.cashin.registros.presentation.state.AnotarUiState
import java.math.BigDecimal

/** Formularios y listas: lo que se ve según el estado y los eventos que envía cada pantalla. */
class CashinFormulariosTest {
    @get:Rule val compose = createComposeRule()
    private val contexto get() = InstrumentationRegistry.getInstrumentation().targetContext

    @After fun volverABolivianos() = MonedaActual.reiniciar()

    @Test fun nuevaMetaMarcaLosCamposQueFaltan() {
        compose.setContent {
            CashinTheme {
                NuevaMetaContenido(
                    NuevaMetaUiState(errorNombre = R.string.metas_error_nombre, errorMonto = R.string.validacion_monto),
                    {},
                )
            }
        }
        compose.onNodeWithText(contexto.getString(R.string.metas_error_nombre)).assertExists()
        compose.onNodeWithText(contexto.getString(R.string.validacion_monto)).assertExists()
        compose.onNodeWithText(contexto.getString(R.string.formulario_revisa_campos)).assertExists()
    }

    @Test fun nuevaMetaEnviaElNombreQueSeEscribe() {
        val eventos = mutableListOf<NuevaMetaEvent>()
        compose.setContent { CashinTheme { NuevaMetaContenido(NuevaMetaUiState(), { eventos += it }) } }
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Viaje")
        compose.runOnIdle { assertEquals(NuevaMetaEvent.CambiarNombre("Viaje"), eventos.last()) }
    }

    @Test fun anotarEnDolaresMuestraSusYEnviaElMonto() {
        MonedaActual.aplicar(ConversionMoneda(Moneda.USD, BigDecimal("6.96")))
        val eventos = mutableListOf<AnotarEvent>()
        compose.setContent {
            CashinTheme { AnotarContenido(AnotarUiState(cargandoCategorias = false), { eventos += it }) }
        }
        compose.onAllNodesWithText("\$us").onFirst().assertIsDisplayed()
        compose.onAllNodes(hasSetTextAction()).onFirst().performTextInput("10")
        compose.runOnIdle { assertEquals(AnotarEvent.CambiarMonto("10"), eventos.last()) }
    }

    @Test fun crearCuentaConCorreoEnviadoVuelveAlLogin() {
        var irALogin = false
        compose.setContent {
            CashinTheme {
                CrearCuentaContenido(CrearCuentaUiState(correoConfirmacion = "ana@correo.com")) {
                    if (it == CrearCuentaEvent.IrALogin) irALogin = true
                }
            }
        }
        compose.onNodeWithText(contexto.getString(R.string.registro_ir_login)).performScrollTo().performClick()
        compose.runOnIdle { assertTrue(irALogin) }
    }

    @Test fun deudasSinNadaMuestraEstadoVacio() {
        compose.setContent { CashinTheme { DeudasContenido(DeudasUiState(cargando = false), {}) } }
        compose.onNodeWithText(contexto.getString(R.string.deudas_vacio_debo_titulo)).assertIsDisplayed()
    }

    @Test fun editarPerfilEnviaElCambioADolares() {
        val eventos = mutableListOf<EditarPerfilEvent>()
        val perfil = Perfil(id = "u1", nombre = "Ana")
        compose.setContent {
            CashinTheme {
                EditarPerfilContenido(EditarPerfilUiState(perfil = perfil, nombre = "Ana", cargando = false), { eventos += it })
            }
        }
        compose.onNodeWithText("\$us").performClick()
        compose.runOnIdle { assertEquals(EditarPerfilEvent.CambiarMoneda(Moneda.USD), eventos.last()) }
    }

    @Test fun planificadosSinNadaMuestraEstadoVacio() {
        compose.setContent { CashinTheme { PlanificadosContenido(PlanificadosUiState(cargando = false), {}) } }
        compose.onNodeWithText(contexto.getString(R.string.planificados_vacio_titulo)).assertIsDisplayed()
    }

    @Test fun categoriasMuestraLasPropias() {
        val propia = Categoria("c1", usuarioId = "u1", nombre = "Mascotas", tipo = TipoRegistro.GASTO, icono = "gift", color = "#4CAF50")
        compose.setContent {
            CashinTheme { CategoriasContenido(CategoriasUiState(cargando = false, categorias = listOf(propia)), {}) }
        }
        compose.onNodeWithText("Mascotas").assertIsDisplayed()
    }
}

package org.ucb.cashin.inicio.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.configuracion.domain.usecase.ConfiguracionUseCases
import org.ucb.cashin.core.model.comoErrorApp
import org.ucb.cashin.core.util.Formato
import org.ucb.cashin.inicio.domain.usecase.ResumenUseCases
import org.ucb.cashin.inicio.presentation.state.InicioEffect
import org.ucb.cashin.inicio.presentation.state.InicioEvent
import org.ucb.cashin.inicio.presentation.state.InicioUiState
import org.ucb.cashin.inicio.presentation.state.NivelesVistos
import org.ucb.cashin.metas.domain.usecase.MetaUseCases
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.recordatorio.domain.usecase.ActividadRecordatorioUseCases
import org.ucb.cashin.reglas.elegirMetaPrincipal
import java.math.BigDecimal

/**
 * Totales registrados del mes, meta principal,
 * Racha en riesgo y subida de nivel.
 */
class InicioViewModel(
    private val perfilRepository: PerfilUseCases,
    private val resumenRepository: ResumenUseCases,
    private val metaRepository: MetaUseCases,
    /** Último nivel y XP mostrados por usuario en esta sesión de la app. */
    private val vistos: NivelesVistos,
    /** Recordatorio diario: guarda en el teléfono cuándo fue la última anotación y la racha. */
    private val recordatorio: ActividadRecordatorioUseCases? = null,
    private val configuracionRepository: ConfiguracionUseCases? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    private val _effect = MutableSharedFlow<InicioEffect>()
    val effect: SharedFlow<InicioEffect> = _effect.asSharedFlow()

    private var yaSeMostro = false

    fun emitEvent(evento: InicioEvent) {
        when (evento) {
            InicioEvent.Cargar -> cargar()
            is InicioEvent.AbrirMeta -> emitEffect(InicioEffect.NavegarAMeta(evento.metaId))
            InicioEvent.NuevaMeta -> emitEffect(InicioEffect.NavegarANuevaMeta)
            InicioEvent.AbrirRacha -> emitEffect(InicioEffect.NavegarARacha)
        }
    }

    private fun emitEffect(efecto: InicioEffect) {
        viewModelScope.launch { _effect.emit(efecto) }
    }

    /**
     * Carga todo el resumen. Se llama cada vez que se abre Inicio, así refleja
     * lo último que se anotó, editó o eliminó. Si ya hay datos, se actualizan sin parpadear.
     */
    private fun cargar() {
        viewModelScope.launch {
            val mensaje = configuracionRepository?.mensajeInicio()
            _uiState.update { it.copy(mensajeCashi = mensaje) }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = !yaSeMostro, error = null) }

            val perfil = perfilRepository.obtener().getOrElse { e ->
                mostrarError(e)
                return@launch
            }
            val totales = resumenRepository.totalesDelMes().getOrElse { e ->
                mostrarError(e)
                return@launch
            }

            val metasLeidas = metaRepository.listarAvances().getOrNull()
            val metas = metasLeidas.orEmpty()

            val hoy = Formato.hoy()
            val metaPrincipal = elegirMetaPrincipal(metas)

            val racha = perfil.rachaVigente(hoy)
            recordatorio?.conocer(perfil.ultimoRegistro, perfil.rachaActual)
            val anotoHoy = perfil.anotoHoy(hoy)
            // La primera carga solo guarda el nivel; las siguientes celebran si subió.
            val nivelAnterior = vistos.nivel[perfil.id]
            val xpAnterior = vistos.xp[perfil.id]
            val subioANivel = perfil.nivel.takeIf { nivelAnterior != null && it > nivelAnterior }
            val xpGanado = xpAnterior?.let { perfil.xp - it }?.takeIf { subioANivel != null && it > 0 }
            vistos.nivel[perfil.id] = perfil.nivel
            vistos.xp[perfil.id] = perfil.xp

            yaSeMostro = true
            _uiState.update {
                it.copy(
                    nombre = perfil.nombre,
                    totalGastos = totales?.totalGastos ?: BigDecimal.ZERO,
                    totalIngresos = totales?.totalIngresos ?: BigDecimal.ZERO,
                    racha = racha,
                    anotoHoy = anotoHoy,
                    nivel = perfil.nivel,
                    xp = perfil.xp,
                    metaPrincipal = metaPrincipal,
                    metasDisponibles = metasLeidas != null,
                    tieneMetasCompletadas = metas.any { m -> m.estado == EstadoMeta.COMPLETADA },
                    subioANivel = subioANivel,
                    xpGanado = xpGanado,
                    cargando = false,
                    error = null,
                )
            }
        }
    }

    private fun mostrarError(e: Throwable) =
        _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }
}

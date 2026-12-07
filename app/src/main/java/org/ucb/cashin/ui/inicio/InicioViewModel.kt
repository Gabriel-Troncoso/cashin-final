package org.ucb.cashin.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.ucb.cashin.data.ConfiguracionRepository
import org.ucb.cashin.data.DesafioRepository
import org.ucb.cashin.data.MetaRepository
import org.ucb.cashin.data.PerfilRepository
import org.ucb.cashin.data.RenovadorDesafios
import org.ucb.cashin.data.ResumenRepository
import org.ucb.cashin.di.fabricaDe
import org.ucb.cashin.notificaciones.RecordatorioLocal
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.ErrorApp
import org.ucb.cashin.model.EstadoDesafio
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.ProgresoDesafio
import org.ucb.cashin.model.comoErrorApp
import org.ucb.cashin.prediccion.elegirMetaPrincipal
import org.ucb.cashin.util.Formato
import java.math.BigDecimal
import java.math.RoundingMode

/** Todo lo que la pantalla de Inicio necesita para dibujarse. */
data class InicioUiState(
    val nombre: String = "",
    val mensajeCashi: String? = null,
    val totalGastos: BigDecimal = BigDecimal.ZERO,
    val totalIngresos: BigDecimal = BigDecimal.ZERO,
    val racha: Int = 0,
    val anotoHoy: Boolean = false,
    val nivel: Int = 1,
    val xp: Int = 0,
    /** La meta que se muestra en Inicio; null si no tiene ninguna activa. */
    val metaPrincipal: AvanceMeta? = null,
    /** Si se pudieron leer las metas: sin esto no se invita a crear la primera por error. */
    val metasDisponibles: Boolean = false,
    /** Ya completó alguna: entonces no es su "primera meta". */
    val tieneMetasCompletadas: Boolean = false,
    /** El reto que se muestra: el que va más cerca de pasarse o, si ninguno tiene límite, el primero. */
    val retoPrincipal: Desafio? = null,
    val progresoDesafios: Map<String, ProgresoDesafio> = emptyMap(),
    /** HU-23: desafíos que la evaluación cerró (cumplidos o fallidos) y todavía no se mostraron (animación). */
    val resultadosDesafios: List<Desafio> = emptyList(),
    /** HU-22: acaban de llegar los desafíos de la semana o del mes. */
    val hayDesafiosNuevos: Boolean = false,
    /** HU-24: nivel al que se acaba de subir (celebración); null si no subió. */
    val subioANivel: Int? = null,
    /** XP ganados desde la última vez que se vio Inicio, para la celebración. */
    val xpGanado: Int? = null,
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
) {
    /** Ingresos menos gastos del mes. Es solo una diferencia de anotaciones, no un saldo. */
    val diferencia: BigDecimal get() = totalIngresos - totalGastos

    /** HU-24: hoy todavía no anotó y tiene una racha que puede perder. */
    val rachaEnRiesgo: Boolean get() = !anotoHoy && racha > 0
}

/**
 * HU-13: totales registrados del mes. HU-22/23: asigna y evalúa desafíos al abrir.
 * HU-24: racha en riesgo y subida de nivel.
 */
class InicioViewModel(
    private val perfilRepository: PerfilRepository,
    private val resumenRepository: ResumenRepository,
    private val desafioRepository: DesafioRepository,
    private val renovadorDesafios: RenovadorDesafios,
    private val metaRepository: MetaRepository,
    /** Último nivel y XP mostrados por usuario en esta sesión de la app (viven en AppContainer). */
    private val ultimoNivelVisto: MutableMap<String, Int>,
    private val ultimoXpVisto: MutableMap<String, Int>,
    /** Recordatorio diario: guarda en el teléfono cuándo fue la última anotación y la racha. */
    private val recordatorio: RecordatorioLocal? = null,
    private val configuracionRepository: ConfiguracionRepository? = null,
) : ViewModel() {

    private val _uiState = MutableStateFlow(InicioUiState())
    val uiState: StateFlow<InicioUiState> = _uiState.asStateFlow()

    private var yaSeMostro = false

    /**
     * Carga todo el resumen. Se llama cada vez que se abre Inicio, así refleja
     * lo último que se anotó, editó o eliminó. Si ya hay datos, se actualizan sin parpadear.
     */
    fun cargar() {
        viewModelScope.launch {
            val mensaje = configuracionRepository?.mensajeInicio()
            _uiState.update { it.copy(mensajeCashi = mensaje) }
        }
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = !yaSeMostro, error = null) }

            // Antes del perfil: un desafío cumplido suma XP y el perfil ya debe traerlo.
            // Si la evaluación falla, Inicio igual se muestra (se reintenta en la próxima carga).
            val evaluados = desafioRepository.evaluar().getOrDefault(emptyList())
            // Si empezó la semana o el mes, llegan los desafíos nuevos (una sola vez por periodo).
            val llegaron = renovadorDesafios.renovar()

            val perfil = perfilRepository.obtener().getOrElse { e ->
                mostrarError(e)
                return@launch
            }
            val totales = resumenRepository.totalesDelMes().getOrElse { e ->
                mostrarError(e)
                return@launch
            }

            val activos = desafioRepository.listarActivos().getOrDefault(emptyList())
                .sortedBy { it.periodo.ordinal }
            val progreso = desafioRepository.progreso().getOrDefault(emptyList())
                .associateBy { it.desafioId }
            val metasLeidas = metaRepository.listarAvances().getOrNull()
            val metas = metasLeidas.orEmpty()

            val hoy = Formato.hoy()
            // Muestra el desafío con límite que está más cerca de pasarse.
            val desafioMasCercano = activos
                .filter { it.montoLimite != null }
                .maxByOrNull { d -> progreso[d.id]?.gastado?.divide(d.montoLimite, 4, RoundingMode.HALF_UP) ?: BigDecimal.ZERO }
            val metaPrincipal = elegirMetaPrincipal(metas)

            val racha = perfil.rachaVigente(hoy)
            recordatorio?.conocer(perfil.ultimoRegistro, perfil.rachaActual)
            val anotoHoy = perfil.anotoHoy(hoy)
            // HU-24: la primera carga solo guarda el nivel; las siguientes celebran si subió.
            val nivelAnterior = ultimoNivelVisto[perfil.id]
            val xpAnterior = ultimoXpVisto[perfil.id]
            val subioANivel = perfil.nivel.takeIf { nivelAnterior != null && it > nivelAnterior }
            val xpGanado = xpAnterior?.let { perfil.xp - it }?.takeIf { subioANivel != null && it > 0 }
            ultimoNivelVisto[perfil.id] = perfil.nivel
            ultimoXpVisto[perfil.id] = perfil.xp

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
                    retoPrincipal = desafioMasCercano ?: activos.firstOrNull(),
                    progresoDesafios = progreso,
                    hayDesafiosNuevos = it.hayDesafiosNuevos || llegaron.isNotEmpty(),
                    resultadosDesafios = it.resultadosDesafios + evaluados.filter { d ->
                        d.estado == EstadoDesafio.CUMPLIDO || d.estado == EstadoDesafio.FALLIDO
                    },
                    subioANivel = subioANivel,
                    xpGanado = xpGanado,
                    cargando = false,
                    error = null,
                )
            }
        }
    }

    /** La animación del primer desafío cerrado ya se vio: pasa al siguiente (si hay). */
    fun resultadoVisto() = _uiState.update { it.copy(resultadosDesafios = it.resultadosDesafios.drop(1)) }

    /** El aviso de desafíos nuevos ya se vio (se abrió Desafíos). */
    fun avisoNuevosVisto() = _uiState.update { it.copy(hayDesafiosNuevos = false) }

    private fun mostrarError(e: Throwable) =
        _uiState.update { it.copy(cargando = false, error = e.comoErrorApp()) }

    companion object {
        val Factory = fabricaDe {
            InicioViewModel(
                it.perfilRepository, it.resumenRepository,
                it.desafioRepository, it.renovadorDesafios, it.metaRepository, it.ultimoNivelVisto, it.ultimoXpVisto,
                it.recordatorio, it.configuracionRepository,
            )
        }
    }
}

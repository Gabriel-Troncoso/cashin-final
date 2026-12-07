package org.ucb.cashin.presentacion

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import org.ucb.cashin.auth.domain.model.EstadoSesion
import org.ucb.cashin.auth.domain.model.ResultadoRegistro
import org.ucb.cashin.auth.domain.repository.AuthRepository
import org.ucb.cashin.categorias.domain.repository.CategoriaRepository
import org.ucb.cashin.configuracion.domain.repository.ConfiguracionRepository
import org.ucb.cashin.desafios.domain.repository.DesafioRepository
import org.ucb.cashin.deudas.domain.model.MovimientosGuardados
import org.ucb.cashin.deudas.domain.repository.DeudaRepository
import org.ucb.cashin.inicio.domain.repository.ResumenRepository
import org.ucb.cashin.metas.domain.repository.MetaRepository
import org.ucb.cashin.model.AbonoDeuda
import org.ucb.cashin.model.AporteMeta
import org.ucb.cashin.model.AumentoDeuda
import org.ucb.cashin.model.AvanceMeta
import org.ucb.cashin.model.CambiosDeuda
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.Desafio
import org.ucb.cashin.model.DesafioAsignado
import org.ucb.cashin.model.Deuda
import org.ucb.cashin.model.EstadisticasPerfil
import org.ucb.cashin.model.EstadoMeta
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.IngresoCategoriaMes
import org.ucb.cashin.model.Meta
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.NuevaDeuda
import org.ucb.cashin.model.NuevaMeta
import org.ucb.cashin.model.NuevoAbonoDeuda
import org.ucb.cashin.model.NuevoAporteMeta
import org.ucb.cashin.model.NuevoAumentoDeuda
import org.ucb.cashin.model.NuevoPlanificado
import org.ucb.cashin.model.NuevoRegistro
import org.ucb.cashin.model.PeriodoDesafio
import org.ucb.cashin.model.Perfil
import org.ucb.cashin.model.PerfilEditable
import org.ucb.cashin.model.ProgresoDesafio
import org.ucb.cashin.model.Registro
import org.ucb.cashin.model.RegistroPlanificado
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.perfil.domain.repository.PerfilRepository
import org.ucb.cashin.planificados.domain.repository.PlanificadoRepository
import org.ucb.cashin.recordatorio.domain.model.EstadoRecordatorio
import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import org.ucb.cashin.registros.domain.repository.RegistroRepository
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.reportes.domain.repository.ReporteRepository
import java.time.LocalDate

/**
 * Repositorios falsos para probar los ViewModels sin Firebase.
 * Cada uno responde con lo que la prueba le ponga y anota lo que se le pidió.
 */

/** Cambia Dispatchers.Main por uno de prueba; runTest usa su mismo reloj. */
@OptIn(ExperimentalCoroutinesApi::class)
class ReglaMain : TestWatcher() {
    override fun starting(description: Description) = Dispatchers.setMain(StandardTestDispatcher())
    override fun finished(description: Description) = Dispatchers.resetMain()
}

/** Junta todo lo que el ViewModel emite como efecto mientras dura la prueba. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <T> TestScope.efectosDe(flujo: Flow<T>): List<T> {
    val lista = mutableListOf<T>()
    backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { flujo.collect { lista += it } }
    return lista
}

val falla: Result<Nothing> get() = Result.failure(IllegalStateException("falla de prueba"))

class AuthFalso(
    var uid: String? = "u1",
    var correo: String? = "ana@correo.com",
) : AuthRepository {
    var registro: Result<ResultadoRegistro> = Result.success(ResultadoRegistro.LISTO)
    var cierre: Result<Unit> = Result.success(Unit)
    var cambio: Result<Unit> = Result.success(Unit)
    var registrado: Triple<String, String, String>? = null
    var nuevaContrasena: String? = null
    var cerroSesion = false

    override val estadoSesion: Flow<EstadoSesion> = emptyFlow()
    override fun usuarioIdActual() = uid
    override fun correoActual() = correo
    override suspend fun registrar(nombre: String, correo: String, contrasena: String): Result<ResultadoRegistro> {
        registrado = Triple(nombre, correo, contrasena)
        return registro
    }
    override suspend fun ingresar(correo: String, contrasena: String): Result<Unit> = Result.success(Unit)
    override suspend fun cambiarContrasena(nueva: String): Result<Unit> {
        nuevaContrasena = nueva
        return cambio
    }
    override suspend fun cerrarSesion(): Result<Unit> {
        cerroSesion = true
        return cierre
    }
}

class PerfilFalso(
    var perfil: Result<Perfil> = Result.success(Perfil(id = "u1", nombre = "Ana")),
) : PerfilRepository {
    var numeros: Result<EstadisticasPerfil> = Result.success(EstadisticasPerfil(anotaciones = 12))
    var guardado: Result<Perfil>? = null
    var cambios: List<Any?>? = null

    override suspend fun obtener() = perfil
    override suspend fun actualizar(id: String, cambios: PerfilEditable): Result<Perfil> = perfil
    override suspend fun estadisticas() = numeros
    override suspend fun actualizarTodo(
        id: String,
        nombre: String,
        moneda: Moneda,
        avatar: String,
        diaCobro: Int?,
        diaCobroCambio: Boolean,
    ): Result<Perfil> {
        cambios = listOf(id, nombre, moneda, avatar, diaCobro, diaCobroCambio)
        return guardado ?: perfil
    }
}

class RecordatorioFalso(
    var ajuste: AjusteRecordatorio = AjusteRecordatorio(),
) : RecordatorioRepository {
    var conocido: Pair<LocalDate?, Int>? = null
    override suspend fun leer() = EstadoRecordatorio(ajuste, null, 0)
    override suspend fun guardarAjuste(ajuste: AjusteRecordatorio) { this.ajuste = ajuste }
    override suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) { conocido = ultimaAnotacion to racha }
}

class RegistroFalso(
    var lista: Result<List<Registro>> = Result.success(emptyList()),
) : RegistroRepository {
    override suspend fun crear(nuevo: NuevoRegistro): Result<Registro> = error("No usado")
    override suspend fun listar(limite: Long?) = lista
    override suspend fun listarDesde(desde: LocalDate) = lista
    override suspend fun obtener(id: String): Result<Registro> = error("No usado")
    override suspend fun contarCreadosHoy(): Result<Int> = Result.success(0)
    override suspend fun actualizar(id: String, cambios: NuevoRegistro): Result<Registro> = error("No usado")
    override suspend fun eliminar(id: String): Result<Unit> = error("No usado")
}

class CategoriaFalsa(
    var categorias: Result<List<Categoria>> = Result.success(emptyList()),
) : CategoriaRepository {
    override suspend fun listar(tipo: TipoRegistro) = categorias.map { l -> l.filter { it.tipo == tipo && !it.archivada } }
    override suspend fun listarTodas() = categorias
    override suspend fun listarConArchivadas(tipo: TipoRegistro) = categorias.map { l -> l.filter { it.tipo == tipo } }
    override suspend fun crear(categoria: NuevaCategoria): Result<Unit> = error("No usado")
    override suspend fun archivar(id: String, archivada: Boolean): Result<Unit> = error("No usado")
    override suspend fun fijarImportancia(usuarioId: String, categoriaId: String, importancia: Int): Result<Unit> = error("No usado")
}

class ResumenFalso(
    var totales: Result<TotalesMes?> = Result.success(null),
    var historial: Result<List<TotalesMes>> = Result.success(emptyList()),
    var gastos: Result<List<GastoCategoriaMes>> = Result.success(emptyList()),
) : ResumenRepository {
    override suspend fun totalesDelMes() = totales
    override suspend fun historialMensual() = historial
    override suspend fun gastoPorCategoria() = gastos
}

class ReporteFalso(
    var ingresos: Result<List<IngresoCategoriaMes>> = Result.success(emptyList()),
) : ReporteRepository {
    override suspend fun ingresoPorCategoria() = ingresos
}

class PlanificadoFalso(
    var lista: Result<List<RegistroPlanificado>> = Result.success(emptyList()),
) : PlanificadoRepository {
    var creado: NuevoPlanificado? = null
    var creacion: Result<RegistroPlanificado>? = null
    var pago: Result<Registro?> = Result.success(null)
    var quitado: String? = null

    override suspend fun listar() = lista
    override suspend fun crear(nuevo: NuevoPlanificado): Result<RegistroPlanificado> {
        creado = nuevo
        return creacion ?: Result.success(
            RegistroPlanificado(
                id = "p-nuevo", usuarioId = "u1", categoriaId = nuevo.categoriaId, tipo = nuevo.tipo,
                nombre = nuevo.nombre, monto = nuevo.monto, medioPago = nuevo.medioPago,
                frecuencia = nuevo.frecuencia, proximaFecha = nuevo.proximaFecha,
            ),
        )
    }
    override suspend fun registrarPago(planificado: RegistroPlanificado) = pago
    override suspend fun quitar(id: String): Result<Unit> {
        quitado = id
        return Result.success(Unit)
    }
}

open class MetaFalsa : MetaRepository {
    var avances: Result<List<AvanceMeta>> = Result.success(emptyList())
    var avance: Result<AvanceMeta>? = null
    var aportes: Result<List<AporteMeta>> = Result.success(emptyList())
    var aporteAnotado: NuevoAporteMeta? = null
    var completada: Result<Boolean> = Result.success(true)
    var estadoNuevo: EstadoMeta? = null

    override suspend fun listarAvances() = avances
    override suspend fun obtenerAvance(metaId: String) = avance ?: error("Sin avance de prueba")
    override suspend fun listarAportes(metaId: String) = aportes
    override suspend fun listarAhorrosDesde(desde: LocalDate): Result<List<AporteMeta>> = Result.success(emptyList())
    override suspend fun obtener(metaId: String): Result<Meta> = error("No usado")
    override suspend fun actualizar(metaId: String, cambios: NuevaMeta): Result<Meta> = error("No usado")
    override suspend fun crear(nueva: NuevaMeta): Result<Meta> = error("No usado")
    override suspend fun anotarAporte(nuevo: NuevoAporteMeta): Result<AporteMeta> {
        aporteAnotado = nuevo
        return Result.success(AporteMeta("a-nuevo", nuevo.metaId, nuevo.tipo, nuevo.monto, nuevo.fecha, nuevo.nota))
    }
    override suspend fun cambiarEstado(metaId: String, estado: EstadoMeta): Result<Unit> {
        estadoNuevo = estado
        return Result.success(Unit)
    }
    override suspend fun completar(metaId: String) = completada
}

class DesafioFalso : DesafioRepository {
    var activos: Result<List<Desafio>> = Result.success(emptyList())
    var historial: Result<List<Desafio>> = Result.success(emptyList())
    var progresos: Result<List<ProgresoDesafio>> = Result.success(emptyList())
    var evaluados: Result<List<Desafio>> = Result.success(emptyList())
    var descarte: Result<Boolean> = Result.success(true)
    var descartado: String? = null

    override suspend fun listarActivos() = activos
    override suspend fun listarHistorial() = historial
    override suspend fun progreso() = progresos
    override suspend fun asignar(periodo: PeriodoDesafio, desafios: List<DesafioAsignado>): Result<List<Desafio>> = error("No usado")
    override suspend fun listarAutomaticosDesde(desde: LocalDate): Result<List<Desafio>> = error("No usado")
    override suspend fun descartar(id: String): Result<Boolean> {
        descartado = id
        return descarte
    }
    override suspend fun evaluar() = evaluados
}

class DeudaFalsa : DeudaRepository {
    var lista: Result<List<org.ucb.cashin.model.ResumenDeuda>> = Result.success(emptyList())
    var deuda: Result<org.ucb.cashin.model.ResumenDeuda>? = null
    var movs: Result<MovimientosGuardados> = Result.success(MovimientosGuardados(emptyList(), emptyList()))
    var creada: NuevaDeuda? = null
    var editada: Pair<String, CambiosDeuda>? = null
    var guardado: Result<Unit> = Result.success(Unit)
    var abono: NuevoAbonoDeuda? = null
    var eliminada: String? = null

    override suspend fun listar() = lista
    override suspend fun obtener(deudaId: String) = deuda ?: error("Sin deuda de prueba")
    override suspend fun crear(nueva: NuevaDeuda): Result<Deuda> {
        creada = nueva
        return guardado.map {
            Deuda(
                id = "d-nueva", usuarioId = "u1", tipo = nueva.tipo, contraparte = nueva.contraparte,
                descripcion = nueva.descripcion, montoTotal = nueva.montoTotal, fechaInicio = nueva.fechaInicio,
                fechaLimite = nueva.fechaLimite,
            )
        }
    }
    override suspend fun editar(deudaId: String, cambios: CambiosDeuda): Result<Unit> {
        editada = deudaId to cambios
        return guardado
    }
    override suspend fun cambiarFechaLimite(deudaId: String, fecha: LocalDate?): Result<Unit> = Result.success(Unit)
    override suspend fun eliminar(deudaId: String): Result<Unit> {
        eliminada = deudaId
        return guardado
    }
    override suspend fun movimientos(deudaId: String) = movs
    override suspend fun anotarAbono(nuevo: NuevoAbonoDeuda): Result<AbonoDeuda> {
        abono = nuevo
        return guardado.map { AbonoDeuda("ab-nuevo", nuevo.deudaId, nuevo.monto, nuevo.fecha, nuevo.nota) }
    }
    override suspend fun anotarAumento(nuevo: NuevoAumentoDeuda): Result<AumentoDeuda> =
        guardado.map { AumentoDeuda("au-nuevo", nuevo.deudaId, nuevo.monto, nuevo.fecha, nuevo.nota) }
    override suspend fun borrarAbono(abonoId: String): Result<Unit> = guardado
    override suspend fun borrarAumento(aumentoId: String): Result<Unit> = guardado
}

class ConfiguracionFalsa(var mensaje: String? = null) : ConfiguracionRepository {
    override suspend fun mensajeInicio() = mensaje
}

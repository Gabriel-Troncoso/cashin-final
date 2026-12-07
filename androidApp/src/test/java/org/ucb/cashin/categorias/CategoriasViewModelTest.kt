package org.ucb.cashin.categorias

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.ucb.cashin.R
import org.ucb.cashin.auth.domain.repository.AuthRepository
import org.ucb.cashin.auth.domain.model.EstadoSesion
import org.ucb.cashin.auth.domain.model.ResultadoRegistro
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository
import org.ucb.cashin.auth.domain.usecase.ObtenerUsuarioActualUseCase
import org.ucb.cashin.categorias.domain.usecase.ArchivarCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.CrearCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.FijarImportanciaCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.ListarCategoriasUseCase
import org.ucb.cashin.categorias.presentation.state.CategoriasEvent
import org.ucb.cashin.categorias.presentation.viewmodel.CategoriasViewModel
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow

@OptIn(ExperimentalCoroutinesApi::class)
class CategoriasViewModelTest {
    private val sistema = Categoria("sistema", null, "Alimentación", TipoRegistro.GASTO)
    private val propia = Categoria("propia", "u1", "Café", TipoRegistro.GASTO)
    private val archivada = Categoria("archivada", "u1", "Viajes", TipoRegistro.GASTO, archivada = true)

    private class FakeCategorias : CategoriasRepository {
        val categorias = mutableListOf<Categoria>()
        val lecturas = mutableListOf<TipoRegistro>()
        var nueva: NuevaCategoria? = null
        var accion: Pair<String, Boolean>? = null
        var importancia: Triple<String, String, Int>? = null
        var fallarLectura = false
        var fallarGuardado = false

        override suspend fun listarConArchivadas(tipo: TipoRegistro): Result<List<Categoria>> {
            lecturas += tipo
            return if (fallarLectura) Result.failure(IllegalStateException())
            else Result.success(categorias.filter { it.tipo == tipo })
        }
        override suspend fun crear(categoria: NuevaCategoria): Result<Unit> {
            if (fallarGuardado) return Result.failure(IllegalStateException())
            nueva = categoria
            categorias += Categoria("nueva", categoria.usuarioId, categoria.nombre, categoria.tipo,
                categoria.icono, categoria.color)
            return Result.success(Unit)
        }
        override suspend fun archivar(id: String, archivada: Boolean): Result<Unit> {
            if (fallarGuardado) return Result.failure(IllegalStateException())
            accion = id to archivada
            categorias.replaceAll { if (it.id == id) it.copy(archivada = archivada) else it }
            return Result.success(Unit)
        }
        override suspend fun fijarImportancia(usuarioId: String, categoriaId: String, importancia: Int): Result<Unit> {
            if (fallarGuardado) return Result.failure(IllegalStateException())
            this.importancia = Triple(usuarioId, categoriaId, importancia)
            return Result.success(Unit)
        }
    }

    private class FakeAuth(private val uid: String? = "u1") : AuthRepository {
        override val estadoSesion: Flow<EstadoSesion> = emptyFlow()
        override fun usuarioIdActual() = uid
        override fun correoActual(): String? = null
        override suspend fun registrar(nombre: String, correo: String, contrasena: String): Result<ResultadoRegistro> = error("No usado")
        override suspend fun ingresar(correo: String, contrasena: String): Result<Unit> = error("No usado")
        override suspend fun cambiarContrasena(nueva: String): Result<Unit> = error("No usado")
        override suspend fun cerrarSesion(): Result<Unit> = error("No usado")
    }

    private fun modelo(repo: FakeCategorias, uid: String? = "u1") = CategoriasViewModel(
        ListarCategoriasUseCase(repo), CrearCategoriaUseCase(repo), ArchivarCategoriaUseCase(repo),
        FijarImportanciaCategoriaUseCase(repo), ObtenerUsuarioActualUseCase(FakeAuth(uid)),
    )

    @Test fun ordenaYFiltraPorPestanaIncluyendoArchivadas() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeCategorias().apply {
                categorias += listOf(archivada, propia, sistema, Categoria("ingreso", null, "Sueldo", TipoRegistro.INGRESO))
            }
            val vm = modelo(repo)
            advanceUntilIdle()
            assertEquals(listOf("sistema", "propia", "archivada"), vm.uiState.value.categorias.map { it.id })
            vm.emitEvent(CategoriasEvent.CambiarTipo(TipoRegistro.INGRESO))
            advanceUntilIdle()
            assertEquals(listOf(TipoRegistro.GASTO, TipoRegistro.INGRESO), repo.lecturas)
            assertEquals(listOf("ingreso"), vm.uiState.value.categorias.map { it.id })
        } finally { Dispatchers.resetMain() }
    }

    @Test fun validaNombreRepetidoYGuardaCategoriaConUsuario() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeCategorias().apply { categorias += sistema }
            val vm = modelo(repo)
            advanceUntilIdle()
            vm.emitEvent(CategoriasEvent.AbrirDialogo)
            vm.emitEvent(CategoriasEvent.CambiarNombre("  alimentación "))
            vm.emitEvent(CategoriasEvent.Crear)
            assertEquals(R.string.categorias_error_repetida, vm.uiState.value.errorNombre)
            assertEquals(null, repo.nueva)
            vm.emitEvent(CategoriasEvent.CambiarNombre(" Café "))
            vm.emitEvent(CategoriasEvent.Crear)
            advanceUntilIdle()
            assertEquals("Café", repo.nueva?.nombre)
            assertEquals("u1", repo.nueva?.usuarioId)
            assertFalse(vm.uiState.value.dialogoAbierto)
            assertTrue(vm.uiState.value.categorias.any { it.nombre == "Café" })
        } finally { Dispatchers.resetMain() }
    }

    @Test fun archivaYDesarchivaSinBorrarYActualizaImportancia() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeCategorias().apply { categorias += propia }
            val vm = modelo(repo)
            advanceUntilIdle()
            vm.emitEvent(CategoriasEvent.Archivar(propia, true))
            advanceUntilIdle()
            assertEquals("propia" to true, repo.accion)
            assertTrue(vm.uiState.value.categorias.single().archivada)
            vm.emitEvent(CategoriasEvent.Archivar(propia, false))
            advanceUntilIdle()
            assertFalse(vm.uiState.value.categorias.single().archivada)
            vm.emitEvent(CategoriasEvent.AbrirImportancia(propia))
            vm.emitEvent(CategoriasEvent.CambiarImportancia(5))
            vm.emitEvent(CategoriasEvent.GuardarImportancia)
            advanceUntilIdle()
            assertEquals(Triple("u1", "propia", 5), repo.importancia)
            assertEquals(5, vm.uiState.value.categorias.single().importancia)
            assertEquals(null, vm.uiState.value.categoriaEditando)
        } finally { Dispatchers.resetMain() }
    }

    @Test fun conservaFormularioAnteErrorYRequiereSesion() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeCategorias().apply { fallarGuardado = true }
            val vm = modelo(repo)
            advanceUntilIdle()
            vm.emitEvent(CategoriasEvent.AbrirDialogo)
            vm.emitEvent(CategoriasEvent.CambiarNombre("Viajes"))
            vm.emitEvent(CategoriasEvent.Crear)
            advanceUntilIdle()
            assertTrue(vm.uiState.value.dialogoAbierto)
            assertEquals("Viajes", vm.uiState.value.nombre)
            assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.errorGuardar)

            val sinSesion = modelo(FakeCategorias(), null)
            advanceUntilIdle()
            sinSesion.emitEvent(CategoriasEvent.AbrirDialogo)
            sinSesion.emitEvent(CategoriasEvent.CambiarNombre("Viajes"))
            sinSesion.emitEvent(CategoriasEvent.Crear)
            assertEquals(ErrorApp.SIN_PERMISO, sinSesion.uiState.value.errorGuardar)
        } finally { Dispatchers.resetMain() }
    }

    @Test fun muestraErrorDeLecturaYPermiteReintentar() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val repo = FakeCategorias().apply { fallarLectura = true }
            val vm = modelo(repo)
            advanceUntilIdle()
            assertEquals(ErrorApp.DESCONOCIDO, vm.uiState.value.error)
            repo.fallarLectura = false
            vm.emitEvent(CategoriasEvent.Cargar)
            advanceUntilIdle()
            assertEquals(null, vm.uiState.value.error)
            assertFalse(vm.uiState.value.cargando)
        } finally { Dispatchers.resetMain() }
    }
}

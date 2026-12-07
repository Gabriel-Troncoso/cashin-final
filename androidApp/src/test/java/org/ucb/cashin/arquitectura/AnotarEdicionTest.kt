package org.ucb.cashin.arquitectura

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.Test
import org.junit.Assert.*
import org.ucb.cashin.model.*
import org.ucb.cashin.categorias.domain.repository.CategoriaRepository
import org.ucb.cashin.categorias.domain.usecase.CategoriaUseCases
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.registros.domain.usecase.RegistroUseCases
import kotlinx.coroutines.launch
import org.ucb.cashin.registros.presentation.state.AnotarEffect
import org.ucb.cashin.registros.presentation.state.AnotarEvent
import org.ucb.cashin.registros.presentation.viewmodel.AnotarViewModel
import java.math.BigDecimal
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class AnotarEdicionTest {
    @Test fun editaSinCambiarFechaNiPlanificadoYPermiteEliminar() = runTest {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        try {
            val original = Registro("r1", "u1", "c1", "p1", TipoRegistro.GASTO,
                BigDecimal("20"), MedioPago.EFECTIVO, Instant.parse("2026-01-10T12:00:00Z"))
            var eliminado: String? = null
            val repo = object : FakeRegistro() {
                override suspend fun obtener(id: String) = Result.success(original)
                override suspend fun actualizar(id: String, cambios: NuevoRegistro): Result<Registro> {
                    assertEquals("r1", id)
                    return Result.success(original.copy(monto = cambios.monto)).also { cambioGuardado = cambios }
                }
                override suspend fun eliminar(id: String): Result<Unit> {
                    eliminado = id
                    return Result.success(Unit)
                }
            }
            val categorias = object : CategoriaRepository {
                override suspend fun listar(tipo: TipoRegistro) = Result.success(listOf(Categoria("c1", "u1", "Café", tipo)))
                override suspend fun listarTodas() = error("No usado")
                override suspend fun listarConArchivadas(tipo: TipoRegistro) = listar(tipo)
                override suspend fun crear(categoria: NuevaCategoria): Result<Unit> = error("No usado")
                override suspend fun archivar(id: String, archivada: Boolean): Result<Unit> = error("No usado")
                override suspend fun fijarImportancia(usuarioId: String, categoriaId: String, importancia: Int): Result<Unit> = error("No usado")
            }
            val vm = AnotarViewModel(RegistroUseCases(repo), CategoriaUseCases(categorias), PerfilUseCases(FakePerfil()), "r1")
            val efectos = mutableListOf<AnotarEffect>()
            // El colector corre sin esperar turno, así recibe cada efecto apenas se emite.
            backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.effect.collect { efectos += it } }
            advanceUntilIdle()
            assertEquals("20", vm.uiState.value.monto)
            vm.emitEvent(AnotarEvent.CambiarMonto("35"))
            vm.emitEvent(AnotarEvent.Guardar)
            advanceUntilIdle()
            val cambios = cambioGuardado
            assertEquals(original.fechaHora, cambios?.fechaHora)
            assertEquals("p1", cambios?.planificadoId)
            assertEquals(BigDecimal("35"), cambios?.monto)
            assertEquals(AnotarEffect.Guardado(recompensa = null), efectos.last())
            vm.emitEvent(AnotarEvent.Eliminar)
            advanceUntilIdle()
            assertEquals("r1", eliminado)
            assertEquals(AnotarEffect.Eliminado, efectos.last())
        } finally { Dispatchers.resetMain() }
    }
    private var cambioGuardado: NuevoRegistro? = null
}

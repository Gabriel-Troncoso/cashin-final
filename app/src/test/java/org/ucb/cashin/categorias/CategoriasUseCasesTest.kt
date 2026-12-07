package org.ucb.cashin.categorias

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository
import org.ucb.cashin.categorias.domain.usecase.ArchivarCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.CrearCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.FijarImportanciaCategoriaUseCase
import org.ucb.cashin.categorias.domain.usecase.ListarCategoriasUseCase
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro

class CategoriasUseCasesTest {
    @Test fun delegaLasCuatroOperacionesAlContrato() = runBlocking {
        val categoria = Categoria("c1", "u1", "Viajes", TipoRegistro.GASTO)
        val nueva = NuevaCategoria("u1", "Viajes", TipoRegistro.GASTO)
        val llamadas = mutableListOf<String>()
        val repo = object : CategoriasRepository {
            override suspend fun listarConArchivadas(tipo: TipoRegistro): Result<List<Categoria>> {
                llamadas += "listar:$tipo"
                return Result.success(listOf(categoria))
            }
            override suspend fun crear(categoria: NuevaCategoria): Result<Unit> {
                llamadas += "crear:${categoria.nombre}"
                return Result.success(Unit)
            }
            override suspend fun archivar(id: String, archivada: Boolean): Result<Unit> {
                llamadas += "archivar:$id:$archivada"
                return Result.success(Unit)
            }
            override suspend fun fijarImportancia(usuarioId: String, categoriaId: String, importancia: Int): Result<Unit> {
                llamadas += "importancia:$usuarioId:$categoriaId:$importancia"
                return Result.success(Unit)
            }
        }

        assertEquals(listOf(categoria), ListarCategoriasUseCase(repo)(TipoRegistro.GASTO).getOrThrow())
        CrearCategoriaUseCase(repo)(nueva).getOrThrow()
        ArchivarCategoriaUseCase(repo)(categoria, true).getOrThrow()
        FijarImportanciaCategoriaUseCase(repo)("u1", "c1", 5).getOrThrow()
        assertEquals(listOf("listar:GASTO", "crear:Viajes", "archivar:c1:true", "importancia:u1:c1:5"), llamadas)
    }
}

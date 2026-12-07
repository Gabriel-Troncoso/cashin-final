package org.ucb.cashin.categorias.data.repository

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository
import org.ucb.cashin.categorias.domain.repository.CategoriaRepository
import org.ucb.cashin.categorias.data.datasource.CategoriaFirestoreDataSource

class CategoriaRepositoryImpl(private val source: CategoriaFirestoreDataSource) : CategoriaRepository {
    override suspend fun listar(tipo: TipoRegistro): Result<List<Categoria>> = source.listar(tipo)
    override suspend fun listarConArchivadas(tipo: TipoRegistro): Result<List<Categoria>> = source.listarConArchivadas(tipo)
    override suspend fun fijarImportancia(usuarioId: String, categoriaId: String, importancia: Int): Result<Unit> = source.fijarImportancia(usuarioId, categoriaId, importancia)
    override suspend fun crear(categoria: NuevaCategoria): Result<Unit> = source.crear(categoria)
    override suspend fun archivar(id: String, archivada: Boolean): Result<Unit> = source.archivar(id, archivada)
    override suspend fun listarTodas(): Result<List<Categoria>> = source.listarTodas()
}

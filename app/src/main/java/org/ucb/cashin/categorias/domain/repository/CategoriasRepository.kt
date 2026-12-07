package org.ucb.cashin.categorias.domain.repository

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro

/** Operaciones que necesita la pantalla Mis categorías. */
interface CategoriasRepository {
    suspend fun listarConArchivadas(tipo: TipoRegistro): Result<List<Categoria>>
    suspend fun crear(categoria: NuevaCategoria): Result<Unit>
    suspend fun archivar(id: String, archivada: Boolean): Result<Unit>
    suspend fun fijarImportancia(usuarioId: String, categoriaId: String, importancia: Int): Result<Unit>
}

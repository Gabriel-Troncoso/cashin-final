package org.ucb.cashin.categorias.domain.repository

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository

interface CategoriaRepository : CategoriasRepository {
    suspend fun listar(tipo: TipoRegistro): Result<List<Categoria>>
    suspend fun listarTodas(): Result<List<Categoria>>
}

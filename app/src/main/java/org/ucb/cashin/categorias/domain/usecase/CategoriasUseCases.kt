package org.ucb.cashin.categorias.domain.usecase

import org.ucb.cashin.categorias.domain.repository.CategoriasRepository
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro

class ListarCategoriasUseCase(private val repository: CategoriasRepository) {
    suspend operator fun invoke(tipo: TipoRegistro) = repository.listarConArchivadas(tipo)
}

class CrearCategoriaUseCase(private val repository: CategoriasRepository) {
    suspend operator fun invoke(categoria: NuevaCategoria) = repository.crear(categoria)
}

class ArchivarCategoriaUseCase(private val repository: CategoriasRepository) {
    suspend operator fun invoke(categoria: Categoria, archivada: Boolean) = repository.archivar(categoria.id, archivada)
}

class FijarImportanciaCategoriaUseCase(private val repository: CategoriasRepository) {
    suspend operator fun invoke(usuarioId: String, categoriaId: String, importancia: Int) =
        repository.fijarImportancia(usuarioId, categoriaId, importancia)
}

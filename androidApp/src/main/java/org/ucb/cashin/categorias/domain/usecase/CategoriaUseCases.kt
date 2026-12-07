package org.ucb.cashin.categorias.domain.usecase

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository
import org.ucb.cashin.categorias.domain.repository.CategoriaRepository

class OperacionListarCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(tipo: TipoRegistro): Result<List<Categoria>> = repository.listar(tipo)
}

class OperacionListarConArchivadasCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(tipo: TipoRegistro): Result<List<Categoria>> = repository.listarConArchivadas(tipo)
}

class OperacionCrearCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(categoria: NuevaCategoria): Result<Unit> = repository.crear(categoria)
}

class OperacionArchivarCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(id: String, archivada: Boolean): Result<Unit> = repository.archivar(id, archivada)
}

class OperacionListarTodasCategoriaUseCase(private val repository: CategoriaRepository) {
    suspend operator fun invoke(): Result<List<Categoria>> = repository.listarTodas()
}

class CategoriaUseCases(repository: CategoriaRepository) {
    val listar = OperacionListarCategoriaUseCase(repository)
    val listarConArchivadas = OperacionListarConArchivadasCategoriaUseCase(repository)
    val crear = OperacionCrearCategoriaUseCase(repository)
    val archivar = OperacionArchivarCategoriaUseCase(repository)
    val listarTodas = OperacionListarTodasCategoriaUseCase(repository)
}

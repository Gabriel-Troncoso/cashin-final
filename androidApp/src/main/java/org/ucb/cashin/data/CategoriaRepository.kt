package org.ucb.cashin.data

import org.ucb.cashin.core.data.llamada
import org.ucb.cashin.core.firestore.*
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.NuevaCategoria
import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository

/**
 * Lee y administra las categorías del usuario: las del sistema y las que él creó.
 */
class CategoriaRepository(private val firestore: FirestoreDataSource) : CategoriasRepository {

    /** Categorías activas de un tipo, para elegir al anotar un gasto o ingreso. */
    suspend fun listar(tipo: TipoRegistro): Result<List<Categoria>> = llamada {
        firestore.operar(categorias) {
            lista(categorias).filter { it.tipo == tipo && !it.archivada }.sortedBy { it.nombre }
        }
    }

    /** Categorías de un tipo con las archivadas incluidas, para la pantalla Mis categorías. */
    override suspend fun listarConArchivadas(tipo: TipoRegistro): Result<List<Categoria>> = llamada {
        firestore.operar(categorias) {
            lista(categorias).filter { it.tipo == tipo }.sortedBy { it.nombre }
        }
    }

    /** Guarda la importancia que la persona eligió; las categorías del sistema no se modifican. */
    override suspend fun fijarImportancia(usuarioId: String, categoriaId: String, importancia: Int): Result<Unit> = llamada {
        firestore.operar(categorias) {
            propietario(usuarioId)
            validar(importancia in 1..5)
            guardar(categorias, fila(categorias, categoriaId).copy(importancia = importancia))
            Unit
        }
    }

    /** Crea una categoría propia. El nombre no se repite para el mismo tipo. */
    override suspend fun crear(categoria: NuevaCategoria): Result<Unit> = llamada {
        firestore.operar { crearCategoria(categoria) }
    }

    /** Archiva (o desarchiva) una categoría. No se borra: el historial la sigue mostrando. */
    override suspend fun archivar(id: String, archivada: Boolean): Result<Unit> = llamada {
        firestore.operar(categorias) {
            val c = fila(categorias, id)
            validar(!c.esDelSistema)
            guardar(categorias, c.copy(archivada = archivada))
            Unit
        }
    }

    /** Todas las categorías, incluso las archivadas, para mostrar el historial completo. */
    suspend fun listarTodas(): Result<List<Categoria>> = llamada {
        firestore.operar(categorias) { lista(categorias) }
    }
}

package org.ucb.cashin.categorias.presentation.state

import androidx.annotation.StringRes
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.designsystem.theme.ColoresCategoria
import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.IMPORTANCIA_POR_DEFECTO
import org.ucb.cashin.model.TipoRegistro

/** Todo lo que la pantalla Mis categorías necesita para dibujarse. */
data class CategoriasUiState(
    val tipo: TipoRegistro = TipoRegistro.GASTO,
    /** Ya ordenadas: del sistema, propias y, al final, archivadas. */
    val categorias: List<Categoria> = emptyList(),
    val cargando: Boolean = true,
    val error: ErrorApp? = null,
    /** Error de archivar/desarchivar (la lista sigue visible). */
    val errorAccion: ErrorApp? = null,
    val dialogoAbierto: Boolean = false,
    val nombre: String = "",
    val icono: String = ICONOS.first(),
    val color: String = ColoresCategoria.first(),
    @StringRes val errorNombre: Int? = null,
    val errorGuardar: ErrorApp? = null,
    val guardando: Boolean = false,
    /** Categoría cuya importancia se está cambiando; null si la hoja está cerrada. */
    val categoriaEditando: Categoria? = null,
    val importanciaElegida: Int = IMPORTANCIA_POR_DEFECTO,
    val guardandoImportancia: Boolean = false,
    val errorImportancia: ErrorApp? = null,
)

/** Nombres de ícono que entiende `iconoCategoria()`. */
val ICONOS = listOf(
    "restaurant", "bus", "home", "health", "school", "movie", "work", "store", "gift",
    "laptop", "star", "family", "key", "trending", "refund", "more",
)

/**
 * "  Café " y "café" cuentan como el mismo nombre.
 * Se compara sin espacios de más y sin distinguir mayúsculas.
 */
fun mismoNombre(a: String, b: String): Boolean =
    org.ucb.cashin.categorias.domain.ValidacionCategoria.mismoNombre(a, b)

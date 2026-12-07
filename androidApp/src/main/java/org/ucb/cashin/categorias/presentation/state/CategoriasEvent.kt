package org.ucb.cashin.categorias.presentation.state

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.TipoRegistro

sealed interface CategoriasEvent {
    data object Cargar : CategoriasEvent
    data class CambiarTipo(val tipo: TipoRegistro) : CategoriasEvent
    data object AbrirDialogo : CategoriasEvent
    data object CerrarDialogo : CategoriasEvent
    data class CambiarNombre(val nombre: String) : CategoriasEvent
    data class CambiarIcono(val icono: String) : CategoriasEvent
    data class CambiarColor(val color: String) : CategoriasEvent
    data object Crear : CategoriasEvent
    data class Archivar(val categoria: Categoria, val archivada: Boolean) : CategoriasEvent
    data class AbrirImportancia(val categoria: Categoria) : CategoriasEvent
    data class CambiarImportancia(val importancia: Int) : CategoriasEvent
    data object GuardarImportancia : CategoriasEvent
    data object CerrarImportancia : CategoriasEvent
    data object Volver : CategoriasEvent
}

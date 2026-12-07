package org.ucb.cashin.categorias.domain

/** Reglas de nombres compartidas por Android e iOS. */
object ValidacionCategoria {
    const val MAX_NOMBRE = 50
    fun limitar(nombre: String): String = nombre.take(MAX_NOMBRE)
    fun mismoNombre(a: String, b: String): Boolean = a.trim().equals(b.trim(), ignoreCase = true)
}

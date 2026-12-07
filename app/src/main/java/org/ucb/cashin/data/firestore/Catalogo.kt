package org.ucb.cashin.data.firestore

import org.ucb.cashin.model.Categoria
import org.ucb.cashin.model.TipoRegistro

// Categorías iniciales. Cada cuenta recibe su propia copia para poder personalizar la importancia.
internal val catalogoInicial = listOf(
    Categoria("gasto_restaurant", null, "Alimentación", TipoRegistro.GASTO, "restaurant", "#4CAF50", importancia = 3),
    Categoria("gasto_bus", null, "Transporte", TipoRegistro.GASTO, "bus", "#2E7D32", importancia = 3),
    Categoria("gasto_home", null, "Vivienda", TipoRegistro.GASTO, "home", "#81C784", importancia = 4),
    Categoria("gasto_health", null, "Salud", TipoRegistro.GASTO, "health", "#FF8C32", importancia = 4),
    Categoria("gasto_school", null, "Educación", TipoRegistro.GASTO, "school", "#1F6E8C", importancia = 3),
    Categoria("gasto_movie", null, "Entretenimiento", TipoRegistro.GASTO, "movie", "#6A4FB0", importancia = 2),
    Categoria("gasto_more", null, "Otros gastos", TipoRegistro.GASTO, "more", "#9E9E9E", importancia = 2),
    Categoria("ingreso_work", null, "Sueldo", TipoRegistro.INGRESO, "work", "#2E7D32", importancia = 3),
    Categoria("ingreso_store", null, "Venta", TipoRegistro.INGRESO, "store", "#4CAF50", importancia = 3),
    Categoria("ingreso_gift", null, "Regalo", TipoRegistro.INGRESO, "gift", "#FF8C32", importancia = 3),
    Categoria("ingreso_more", null, "Otros ingresos", TipoRegistro.INGRESO, "more", "#9E9E9E", importancia = 3),
)

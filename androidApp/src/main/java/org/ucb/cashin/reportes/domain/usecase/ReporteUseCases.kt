package org.ucb.cashin.reportes.domain.usecase

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.IngresoCategoriaMes
import org.ucb.cashin.reportes.domain.repository.ReporteRepository

class OperacionIngresoPorCategoriaReporteUseCase(private val repository: ReporteRepository) {
    suspend operator fun invoke(): Result<List<IngresoCategoriaMes>> = repository.ingresoPorCategoria()
}

class ReporteUseCases(repository: ReporteRepository) {
    val ingresoPorCategoria = OperacionIngresoPorCategoriaReporteUseCase(repository)
}

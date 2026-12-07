package org.ucb.cashin.inicio.domain.usecase

import org.ucb.cashin.model.TipoRegistro
import org.ucb.cashin.model.GastoCategoriaMes
import org.ucb.cashin.model.TotalesMes
import org.ucb.cashin.inicio.domain.repository.ResumenRepository

class OperacionTotalesDelMesResumenUseCase(private val repository: ResumenRepository) {
    suspend operator fun invoke(): Result<TotalesMes?> = repository.totalesDelMes()
}

class OperacionHistorialMensualResumenUseCase(private val repository: ResumenRepository) {
    suspend operator fun invoke(): Result<List<TotalesMes>> = repository.historialMensual()
}

class OperacionGastoPorCategoriaResumenUseCase(private val repository: ResumenRepository) {
    suspend operator fun invoke(): Result<List<GastoCategoriaMes>> = repository.gastoPorCategoria()
}

class ResumenUseCases(repository: ResumenRepository) {
    val totalesDelMes = OperacionTotalesDelMesResumenUseCase(repository)
    val historialMensual = OperacionHistorialMensualResumenUseCase(repository)
    val gastoPorCategoria = OperacionGastoPorCategoriaResumenUseCase(repository)
}

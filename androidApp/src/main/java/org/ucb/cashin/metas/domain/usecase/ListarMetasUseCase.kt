package org.ucb.cashin.metas.domain.usecase

import org.ucb.cashin.metas.domain.repository.MetasConsultaRepository

class ListarMetasUseCase(private val repository: MetasConsultaRepository) {
    suspend operator fun invoke() = repository.listarAvances()
}

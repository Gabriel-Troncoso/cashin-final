package org.ucb.cashin.desafios.domain.usecase
import org.ucb.cashin.desafios.domain.repository.RenovacionDesafiosRepository
class RenovadorDesafios(private val repository: RenovacionDesafiosRepository) {
    suspend fun renovar() = repository.renovar()
}

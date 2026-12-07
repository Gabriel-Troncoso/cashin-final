package org.ucb.cashin.desafios.domain.repository
import org.ucb.cashin.model.Desafio
fun interface RenovacionDesafiosRepository {
    suspend fun renovar(): List<Desafio>
}

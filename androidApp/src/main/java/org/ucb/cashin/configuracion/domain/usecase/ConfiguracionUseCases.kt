package org.ucb.cashin.configuracion.domain.usecase


import org.ucb.cashin.configuracion.domain.repository.ConfiguracionRepository

class OperacionMensajeInicioConfiguracionUseCase(private val repository: ConfiguracionRepository) {
    suspend operator fun invoke(): String? = repository.mensajeInicio()
}

class ConfiguracionUseCases(repository: ConfiguracionRepository) {
    val mensajeInicio = OperacionMensajeInicioConfiguracionUseCase(repository)
}

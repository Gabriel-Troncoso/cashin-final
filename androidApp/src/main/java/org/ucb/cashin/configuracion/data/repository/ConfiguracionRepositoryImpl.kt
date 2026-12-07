package org.ucb.cashin.configuracion.data.repository


import org.ucb.cashin.configuracion.domain.repository.ConfiguracionRepository
import org.ucb.cashin.configuracion.data.datasource.ConfiguracionRemoteConfigDataSource

class ConfiguracionRepositoryImpl(private val source: ConfiguracionRemoteConfigDataSource) : ConfiguracionRepository {
    override suspend fun mensajeInicio(): String? = source.mensajeInicio()
}

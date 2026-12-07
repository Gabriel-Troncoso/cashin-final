package org.ucb.cashin.configuracion.domain.repository



interface ConfiguracionRepository {
    suspend fun mensajeInicio(): String?
}

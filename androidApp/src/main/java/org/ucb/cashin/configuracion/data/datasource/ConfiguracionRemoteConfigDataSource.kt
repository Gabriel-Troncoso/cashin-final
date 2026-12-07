package org.ucb.cashin.configuracion.data.datasource

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import com.google.firebase.remoteconfig.FirebaseRemoteConfigSettings
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import org.ucb.cashin.BuildConfig
import org.ucb.cashin.R

/** Configura el mensaje de Cashi desde Firebase Remote Config. */
class ConfiguracionRemoteConfigDataSource(private val remoto: FirebaseRemoteConfig) {

    /**
     * Un valor vacío conserva el saludo de strings.xml.
     * Si la red falla, usa el último valor activado o el saludo local.
     */
    suspend fun mensajeInicio(): String? {
        try {
            val opciones = FirebaseRemoteConfigSettings.Builder()
                .setMinimumFetchIntervalInSeconds(if (BuildConfig.DEBUG) 0L else 3600L)
                .setFetchTimeoutInSeconds(10L)
                .build()
            remoto.setConfigSettingsAsync(opciones).await()
            remoto.setDefaultsAsync(R.xml.remote_config_defaults).await()
            remoto.fetchAndActivate().await()
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            // Remote Config conserva los valores activados de descargas anteriores.
        }
        return remoto.getString("inicio_mensaje_cashi").trim().takeIf { it.isNotEmpty() }
    }
}

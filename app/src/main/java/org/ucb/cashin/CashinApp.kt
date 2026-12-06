package org.ucb.cashin

import android.app.Application
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.ucb.cashin.di.AppContainer
import org.ucb.cashin.di.moduloCashin
import org.ucb.cashin.notificaciones.crearCanalRecordatorio
import org.ucb.cashin.notificaciones.programar

/** Punto de entrada de la app: crea una sola vez el contenedor de dependencias. */
class CashinApp : Application() {

    /** null solo si falta configurar local.properties (ver README). */
    var container: AppContainer? = null
        private set

    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            androidContext(this@CashinApp)
            modules(moduloCashin)
        }.koin
        if (AppContainer.estaConfigurado) container = koin.get()
        // Recordatorio diario: el canal de notificaciones y la próxima alarma (si está activo).
        crearCanalRecordatorio(this)
        programar(this)
    }

    /** Para ViewModels: falla con un mensaje claro si se usa sin configurar. */
    fun requireContainer(): AppContainer =
        checkNotNull(container) { "Falta SUPABASE_URL/SUPABASE_KEY en local.properties" }
}

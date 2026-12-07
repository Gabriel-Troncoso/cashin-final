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

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        val koin = startKoin {
            androidContext(this@CashinApp)
            modules(moduloCashin)
        }.koin
        container = koin.get()
        // Recordatorio diario: el canal de notificaciones y la próxima alarma (si está activo).
        crearCanalRecordatorio(this)
        programar(this)
    }

    /** Para ViewModels: el contenedor con los repositorios. */
    fun requireContainer(): AppContainer = container
}

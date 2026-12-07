package org.ucb.cashin

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import org.ucb.cashin.di.sharedModules
import org.ucb.cashin.notificaciones.RecordatorioLocal
import org.ucb.cashin.notificaciones.crearCanalRecordatorio

/** Punto de entrada de la app: inicia Koin y el recordatorio diario. */
class CashinApp : Application() {

    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@CashinApp)
            modules(sharedModules())
        }
        // Recordatorio diario: el canal de notificaciones y el próximo aviso (si está activo).
        crearCanalRecordatorio(this)
        CoroutineScope(SupervisorJob() + Dispatchers.Main).launch { get<RecordatorioLocal>().programar() }
    }
}

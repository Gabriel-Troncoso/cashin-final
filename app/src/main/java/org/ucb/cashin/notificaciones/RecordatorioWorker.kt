package org.ucb.cashin.notificaciones

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

/**
 * Trabajo de WorkManager que corre a la hora elegida: muestra el aviso (si hoy todavía no se
 * anotó nada) y deja programado el siguiente. WorkManager lo conserva aunque se reinicie el teléfono.
 */
class RecordatorioWorker(
    contexto: Context,
    parametros: WorkerParameters,
) : CoroutineWorker(contexto, parametros), KoinComponent {

    private val recordatorio: RecordatorioLocal by inject()

    override suspend fun doWork(): Result {
        recordatorio.avisar()
        recordatorio.programar()
        return Result.success()
    }
}

package org.ucb.cashin.notificaciones

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import org.ucb.cashin.MainActivity
import org.ucb.cashin.R
import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import org.ucb.cashin.recordatorio.domain.repository.ProgramadorRecordatorio
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.reglas.TipoAviso
import org.ucb.cashin.reglas.debeAvisar
import org.ucb.cashin.reglas.mensajeRecordatorio
import org.ucb.cashin.reglas.proximoAviso
import org.ucb.cashin.core.util.Formato
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/*
 * Recordatorio diario: un aviso a la hora elegida si ese día todavía no se anotó nada.
 * Lo programa WorkManager (RecordatorioWorker) y lo muestra NotificationManager.
 * Qué decir y cuándo lo decide reglas/Recordatorio.kt.
 */

private const val CANAL = "recordatorio_diario"
private const val ID_NOTIFICACION = 2611
private const val TRABAJO = "recordatorio_diario"

/**
 * El recordatorio de la app: sus ajustes, la programación con WorkManager y el aviso.
 * Los ajustes se guardan donde diga [ajustes].
 */
class RecordatorioLocal(
    private val contexto: Context,
    private val ajustes: RecordatorioRepository,
) : ProgramadorRecordatorio {

    suspend fun ajuste(): AjusteRecordatorio = ajustes.leer().ajuste

    suspend fun racha(): Int = ajustes.leer().racha

    /** Lo que se sabe del perfil (al abrir Inicio) o de una anotación recién guardada. */
    suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) = ajustes.conocer(ultimaAnotacion, racha)

    /** Si el teléfono puede mostrar el aviso (en Android 13+ hace falta permiso). */
    override fun puedeNotificar(): Boolean {
        val permiso = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        return permiso && NotificationManagerCompat.from(contexto).areNotificationsEnabled()
    }

    /**
     * Programa el próximo aviso según el ajuste guardado, o lo cancela si está apagado.
     * Reemplaza al que estaba programado, así nunca hay dos.
     */
    override suspend fun programar() {
        val trabajos = WorkManager.getInstance(contexto)
        val ahora = LocalDateTime.now()
        val cuando = proximoAviso(ahora, ajuste())
        if (cuando == null) {
            trabajos.cancelUniqueWork(TRABAJO)
            return
        }
        val espera = Duration.between(ahora, cuando).toMillis().coerceAtLeast(0)
        val trabajo = OneTimeWorkRequestBuilder<RecordatorioWorker>()
            .setInitialDelay(espera, TimeUnit.MILLISECONDS)
            .build()
        trabajos.enqueueUniqueWork(TRABAJO, ExistingWorkPolicy.REPLACE, trabajo)
    }

    /** Muestra el aviso si hoy todavía no se anotó nada. Tocarlo abre la app. */
    suspend fun avisar() {
        val hoy = Formato.hoy()
        val estado = ajustes.leer()
        if (!debeAvisar(hoy, estado.ultimaAnotacion, estado.ajuste) || !puedeNotificar()) return

        val mensaje = mensajeRecordatorio(hoy, estado.ultimaAnotacion, estado.racha)
        val titulo = when (mensaje.tipo) {
            TipoAviso.RACHA_EN_RIESGO -> contexto.resources.getQuantityString(R.plurals.recordatorio_racha_titulo, mensaje.racha, mensaje.racha)
            TipoAviso.SIN_RACHA -> contexto.getString(R.string.recordatorio_sin_racha_titulo)
        }
        val texto = when (mensaje.tipo) {
            TipoAviso.RACHA_EN_RIESGO -> contexto.getString(R.string.recordatorio_racha_texto)
            TipoAviso.SIN_RACHA -> contexto.getString(R.string.recordatorio_sin_racha_texto)
        }
        val abrir = PendingIntent.getActivity(
            contexto,
            0,
            Intent(contexto, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notificacion = NotificationCompat.Builder(contexto, CANAL)
            .setSmallIcon(R.drawable.ic_notificacion)
            .setColor(ContextCompat.getColor(contexto, R.color.naranja))
            .setContentTitle(titulo)
            .setContentText(texto)
            .setContentIntent(abrir)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(contexto).notify(ID_NOTIFICACION, notificacion)
        } catch (_: SecurityException) {
            // Se quitó el permiso entre la revisión y el aviso: no hay nada más que hacer.
        }
    }
}

/** El canal de notificaciones (Android 8+). Se crea al abrir la app; crearlo dos veces no hace nada. */
fun crearCanalRecordatorio(contexto: Context) {
    val canal = NotificationChannel(
        CANAL,
        contexto.getString(R.string.recordatorio_canal),
        NotificationManager.IMPORTANCE_DEFAULT,
    ).apply { description = contexto.getString(R.string.recordatorio_canal_desc) }
    contexto.getSystemService(NotificationManager::class.java).createNotificationChannel(canal)
}

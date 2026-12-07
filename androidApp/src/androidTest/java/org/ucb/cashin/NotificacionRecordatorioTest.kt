package org.ucb.cashin

import android.Manifest
import android.app.NotificationManager
import android.app.Notification
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.ucb.cashin.notificaciones.RecordatorioLocal
import org.ucb.cashin.notificaciones.crearCanalRecordatorio
import org.ucb.cashin.recordatorio.domain.model.EstadoRecordatorio
import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import org.ucb.cashin.reglas.AjusteRecordatorio
import java.time.LocalDate

/** La notificación local del recordatorio diario, mostrada de verdad en el emulador. */
class NotificacionRecordatorioTest {
    private val contexto get() = InstrumentationRegistry.getInstrumentation().targetContext
    private val gestor get() = contexto.getSystemService(NotificationManager::class.java)

    private class Ajustes(private val ultimaAnotacion: LocalDate?, private val racha: Int) : RecordatorioRepository {
        override suspend fun leer() = EstadoRecordatorio(AjusteRecordatorio(activo = true, soloLaborables = false), ultimaAnotacion, racha)
        override suspend fun guardarAjuste(ajuste: AjusteRecordatorio) = Unit
        override suspend fun conocer(ultimaAnotacion: LocalDate?, racha: Int) = Unit
    }

    private fun avisoMostrado(): Notification? =
        gestor.activeNotifications.firstOrNull { it.id == ID_NOTIFICACION }?.notification

    @Before fun prepararPermisoYCanal() {
        InstrumentationRegistry.getInstrumentation().uiAutomation
            .grantRuntimePermission(contexto.packageName, Manifest.permission.POST_NOTIFICATIONS)
        crearCanalRecordatorio(contexto)
        gestor.cancel(ID_NOTIFICACION)
    }

    @Test fun avisaConLaRachaSiHoyNoSeAnoto() {
        val hoy = LocalDate.now()
        runBlocking { RecordatorioLocal(contexto, Ajustes(hoy.minusDays(1), 3)).avisar() }

        val aviso = assertAviso()
        val titulo = contexto.resources.getQuantityString(R.plurals.recordatorio_racha_titulo, 3, 3)
        assertEquals(titulo, aviso.extras.getCharSequence(Notification.EXTRA_TITLE).toString())
        assertEquals(contexto.getString(R.string.recordatorio_racha_texto), aviso.extras.getCharSequence(Notification.EXTRA_TEXT).toString())
    }

    @Test fun noAvisaSiHoyYaSeAnoto() {
        runBlocking { RecordatorioLocal(contexto, Ajustes(LocalDate.now(), 3)).avisar() }
        assertNull(avisoMostrado())
    }

    private fun assertAviso(): Notification {
        // NotificationManager publica el aviso en otro hilo: se espera hasta 2 segundos.
        repeat(20) {
            avisoMostrado()?.let { return it }
            Thread.sleep(100)
        }
        val aviso = avisoMostrado()
        assertNotNull("No apareció el aviso del recordatorio", aviso)
        return aviso!!
    }

    private companion object {
        /** El mismo id que usa RecordatorioLocal (notificaciones/Recordatorio.kt). */
        const val ID_NOTIFICACION = 2611
    }
}

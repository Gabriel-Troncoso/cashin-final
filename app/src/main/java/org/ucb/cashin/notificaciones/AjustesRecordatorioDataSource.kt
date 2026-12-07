package org.ucb.cashin.notificaciones

import android.content.Context
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.reglas.HORA_POR_DEFECTO
import java.time.LocalDate

/**
 * Dónde se guardan los ajustes del recordatorio y lo último que la app supo de las anotaciones.
 * Koin decide qué implementación se usa (ver DataModule).
 */
interface AjustesRecordatorioDataSource {
    fun ajuste(): AjusteRecordatorio
    fun guardarAjuste(ajuste: AjusteRecordatorio)

    /** Día de la última anotación conocida (null si no se sabe). */
    val ultimaAnotacion: LocalDate?
    val racha: Int

    /** Lo que se sabe del perfil (al abrir Inicio) o de una anotación recién guardada. */
    fun conocer(ultimaAnotacion: LocalDate?, racha: Int)
}

/**
 * Implementación TEMPORAL con SharedPreferences: se reemplaza por una con Room.
 * Para cambiarla solo hay que registrar la nueva implementación en DataModule.
 */
class AjustesRecordatorioPreferencias(private val contexto: Context) : AjustesRecordatorioDataSource {

    private val prefs get() = contexto.getSharedPreferences("recordatorio", Context.MODE_PRIVATE)

    override fun ajuste(): AjusteRecordatorio = AjusteRecordatorio(
        activo = prefs.getBoolean("activo", false),
        hora = prefs.getInt("hora", HORA_POR_DEFECTO),
        minuto = prefs.getInt("minuto", 0),
        soloLaborables = prefs.getBoolean("solo_laborables", false),
    )

    override fun guardarAjuste(ajuste: AjusteRecordatorio) {
        prefs.edit()
            .putBoolean("activo", ajuste.activo)
            .putInt("hora", ajuste.hora)
            .putInt("minuto", ajuste.minuto)
            .putBoolean("solo_laborables", ajuste.soloLaborables)
            .apply()
    }

    override val ultimaAnotacion: LocalDate?
        get() = prefs.getLong("ultima_anotacion", Long.MIN_VALUE).takeIf { it != Long.MIN_VALUE }?.let(LocalDate::ofEpochDay)

    override val racha: Int get() = prefs.getInt("racha", 0)

    override fun conocer(ultimaAnotacion: LocalDate?, racha: Int) {
        prefs.edit()
            .putLong("ultima_anotacion", ultimaAnotacion?.toEpochDay() ?: Long.MIN_VALUE)
            .putInt("racha", racha)
            .apply()
    }
}

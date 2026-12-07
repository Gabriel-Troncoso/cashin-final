package org.ucb.cashin

import androidx.room3.Room
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test
import org.ucb.cashin.database.CashinDatabase
import org.ucb.cashin.recordatorio.data.datasource.AjusteRecordatorioEntity
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioEntity

class CashinDatabaseTest {
    @Test fun conservaLosAjustesYLaActividadEnLaMismaFila() = runBlocking {
        val db = baseEnMemoria()
        try {
            val dao = db.ajustes()
            dao.inicializar(AjusteRecordatorioEntity())
            dao.guardarActividad(20_000, 3)
            dao.guardarAjuste(true, 8, 30, true)
            assertEquals(AjusteRecordatorioEntity(1, true, 8, 30, true, 20_000, 3), dao.leer())
        } finally {
            db.close()
        }
    }

    @Test fun actualizaLaUltimaTasaSinDuplicarla() = runBlocking {
        val db = baseEnMemoria()
        try {
            val dao = db.tiposDeCambio()
            dao.guardar(TipoCambioEntity(7.0, 1000))
            val nueva = TipoCambioEntity(7.2, 2000)
            dao.guardar(nueva)
            assertEquals(nueva, dao.leer())
        } finally {
            db.close()
        }
    }

    private fun baseEnMemoria(): CashinDatabase =
        Room.inMemoryDatabaseBuilder<CashinDatabase>(InstrumentationRegistry.getInstrumentation().targetContext)
            .setDriver(BundledSQLiteDriver())
            .build()
}

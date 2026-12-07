package org.ucb.cashin.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import org.ucb.cashin.recordatorio.data.datasource.AjusteRecordatorioDao
import org.ucb.cashin.recordatorio.data.datasource.AjusteRecordatorioEntity
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioDao
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioEntity

@Database(entities = [AjusteRecordatorioEntity::class, TipoCambioEntity::class], version = 1)
abstract class CashinDatabase : RoomDatabase() {
    abstract fun ajustes(): AjusteRecordatorioDao
    abstract fun tiposDeCambio(): TipoCambioDao

    companion object {
        fun abrir(contexto: Context): CashinDatabase =
            Room.databaseBuilder<CashinDatabase>(
                context = contexto,
                name = contexto.getDatabasePath("cashin.db").absolutePath,
            ).setDriver(BundledSQLiteDriver()).build()
    }
}

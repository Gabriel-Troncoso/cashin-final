package org.ucb.cashin.tipocambio.data.datasource

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.PrimaryKey
import androidx.room3.Query
import androidx.room3.Upsert
import org.ucb.cashin.tipocambio.domain.model.TipoCambio

@Entity(tableName = "tipo_cambio")
data class TipoCambioEntity(val bolivianos: Double, val actualizadoEn: Long, @PrimaryKey val id: Int = 1)

@Dao
interface TipoCambioDao {
    @Query("SELECT * FROM tipo_cambio WHERE id = 1")
    suspend fun leer(): TipoCambioEntity?

    @Upsert
    suspend fun guardar(tasa: TipoCambioEntity)
}

interface TipoCambioLocalDataSource {
    suspend fun leer(): TipoCambio?
    suspend fun guardar(tasa: TipoCambio)
}

class TipoCambioRoomDataSource(private val dao: TipoCambioDao) : TipoCambioLocalDataSource {
    override suspend fun leer() = dao.leer()?.let { TipoCambio(it.bolivianos, it.actualizadoEn, desdeCache = true) }
    override suspend fun guardar(tasa: TipoCambio) = dao.guardar(TipoCambioEntity(tasa.bolivianos, tasa.actualizadoEn))
}

package org.ucb.cashin.recordatorio.data.datasource

import androidx.room3.Dao
import androidx.room3.Entity
import androidx.room3.Insert
import androidx.room3.OnConflictStrategy
import androidx.room3.PrimaryKey
import androidx.room3.Query
import org.ucb.cashin.reglas.AjusteRecordatorio
import org.ucb.cashin.reglas.HORA_POR_DEFECTO

@Entity(tableName = "ajuste_recordatorio")
data class AjusteRecordatorioEntity(
    @PrimaryKey val id: Int = 1,
    val activo: Boolean = false,
    val hora: Int = HORA_POR_DEFECTO,
    val minuto: Int = 0,
    val soloLaborables: Boolean = false,
    val ultimaAnotacion: Long? = null,
    val racha: Int = 0,
) {
    fun ajuste() = AjusteRecordatorio(activo, hora, minuto, soloLaborables)
}

@Dao
interface AjusteRecordatorioDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun inicializar(fila: AjusteRecordatorioEntity)

    @Query("SELECT * FROM ajuste_recordatorio WHERE id = 1")
    suspend fun leer(): AjusteRecordatorioEntity?

    @Query("UPDATE ajuste_recordatorio SET activo = :activo, hora = :hora, minuto = :minuto, soloLaborables = :laborables WHERE id = 1")
    suspend fun guardarAjuste(activo: Boolean, hora: Int, minuto: Int, laborables: Boolean)

    @Query("UPDATE ajuste_recordatorio SET ultimaAnotacion = :dia, racha = :racha WHERE id = 1")
    suspend fun guardarActividad(dia: Long?, racha: Int)
}

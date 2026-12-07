package org.ucb.cashin.tipocambio.data.repository

import org.ucb.cashin.tipocambio.data.datasource.TipoCambioLocalDataSource
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.ucb.cashin.tipocambio.domain.model.TipoCambio
import org.ucb.cashin.tipocambio.domain.repository.TipoCambioRepository
import org.ucb.cashin.tipocambio.data.datasource.*

class TipoCambioRepositoryImpl(
    private val remoto: TipoCambioRemoteDataSource,
    private val local: TipoCambioLocalDataSource,
) : TipoCambioRepository {
    override suspend fun obtener(): TipoCambio {
        val tasa = try {
            remoto.obtener().toModel()
        } catch (cancelacion: CancellationException) {
            throw cancelacion
        } catch (error: Exception) {
            return local.leer() ?: throw error
        }
        local.guardar(tasa)
        return tasa
    }
}

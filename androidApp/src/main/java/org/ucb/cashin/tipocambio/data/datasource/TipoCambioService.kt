package org.ucb.cashin.tipocambio.data.datasource

import org.ucb.cashin.tipocambio.data.datasource.TipoCambioLocalDataSource
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import org.ucb.cashin.tipocambio.domain.model.TipoCambio
import org.ucb.cashin.tipocambio.domain.repository.TipoCambioRepository

@Serializable
data class TipoCambioDto(
    val result: String,
    @SerialName("base_code") val base: String,
    @SerialName("time_last_update_unix") val actualizadoEn: Long,
    val rates: Map<String, Double>,
)

fun TipoCambioDto.toModel(): TipoCambio {
    require(result == "success" && base == "USD" && actualizadoEn > 0)
    val tasa = requireNotNull(rates["BOB"])
    require(tasa.isFinite() && tasa > 0)
    return TipoCambio(tasa, actualizadoEn)
}

fun interface TipoCambioRemoteDataSource {
    suspend fun obtener(): TipoCambioDto
}

class TipoCambioService(private val cliente: HttpClient) : TipoCambioRemoteDataSource {
    override suspend fun obtener(): TipoCambioDto = cliente.get("https://open.er-api.com/v6/latest/USD").body()
}

package org.ucb.cashin.tipocambio

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Request
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Test
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioLocalDataSource
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioService
import org.ucb.cashin.tipocambio.data.repository.TipoCambioRepositoryImpl
import org.ucb.cashin.tipocambio.domain.model.TipoCambio

/**
 * Integración del cliente Ktor real con el servicio y el repositorio del tipo de cambio.
 * El motor OkHttp recibe un interceptor que responde como el servidor, así la prueba
 * no sale a internet: se prueba la petición, la lectura del JSON y el uso de la caché.
 */
class TipoCambioKtorTest {

    private val jsonOk = """
        {
          "result": "success",
          "provider": "https://www.exchangerate-api.com",
          "base_code": "USD",
          "time_last_update_unix": 1800000000,
          "rates": { "USD": 1, "BOB": 6.96, "EUR": 0.92 }
        }
    """.trimIndent()

    private val pedidas = mutableListOf<Request>()

    /** Mismo cliente que arma DataModule, pero con un servidor falso en el motor. */
    private fun cliente(codigo: Int, cuerpo: String) = HttpClient(OkHttp) {
        expectSuccess = true
        install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        engine {
            addInterceptor { cadena ->
                pedidas += cadena.request()
                Response.Builder()
                    .request(cadena.request())
                    .protocol(Protocol.HTTP_1_1)
                    .code(codigo)
                    .message(if (codigo == 200) "OK" else "Error")
                    .header("Content-Type", "application/json")
                    .body(cuerpo.toResponseBody("application/json".toMediaType()))
                    .build()
            }
        }
    }

    private class Cache(var tasa: TipoCambio? = null) : TipoCambioLocalDataSource {
        override suspend fun leer() = tasa?.copy(desdeCache = true)
        override suspend fun guardar(tasa: TipoCambio) { this.tasa = tasa }
    }

    @Test fun pideLaTasaEnDolaresYLeeElJson() = runTest {
        val dto = TipoCambioService(cliente(200, jsonOk)).obtener()

        assertEquals("GET", pedidas.single().method)
        assertEquals("https://open.er-api.com/v6/latest/USD", pedidas.single().url.toString())
        assertEquals("USD", dto.base)
        assertEquals(6.96, dto.rates.getValue("BOB"), 0.0)
    }

    @Test fun guardaEnCacheLaTasaQueLlegaDelServidor() = runTest {
        val cache = Cache()
        val repo = TipoCambioRepositoryImpl(TipoCambioService(cliente(200, jsonOk)), cache)

        val tasa = repo.obtener()

        assertEquals(TipoCambio(6.96, 1_800_000_000), tasa)
        assertEquals(tasa, cache.tasa)
    }

    @Test fun usaLaCacheSiElServidorResponde500() = runTest {
        val cache = Cache(TipoCambio(6.90, 1_700_000_000))
        val repo = TipoCambioRepositoryImpl(TipoCambioService(cliente(500, "{}")), cache)

        val tasa = repo.obtener()

        assertTrue(tasa.desdeCache)
        assertEquals(6.90, tasa.bolivianos, 0.0)
    }

    @Test fun fallaSinCacheSiLlegaUnJsonRoto() = runTest {
        val repo = TipoCambioRepositoryImpl(TipoCambioService(cliente(200, "{ esto no es json")), Cache())

        try {
            repo.obtener()
            fail("Debía fallar con un JSON roto y sin caché")
        } catch (esperado: Exception) {
            // La pantalla muestra el error; no hay nada guardado que mostrar.
        }
    }

    @Test fun noGuardaUnaRespuestaSinBolivianos() = runTest {
        val cache = Cache()
        val sinBob = jsonOk.replace("\"BOB\": 6.96, ", "")
        val repo = TipoCambioRepositoryImpl(TipoCambioService(cliente(200, sinBob)), cache)

        try {
            repo.obtener()
            fail("Debía rechazar una respuesta sin BOB")
        } catch (esperado: IllegalArgumentException) {
            assertNull(cache.tasa)
        }
    }
}

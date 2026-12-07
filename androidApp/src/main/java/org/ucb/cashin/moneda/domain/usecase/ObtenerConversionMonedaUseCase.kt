package org.ucb.cashin.moneda.domain.usecase

import kotlinx.coroutines.CancellationException
import org.ucb.cashin.model.Moneda
import org.ucb.cashin.moneda.domain.model.ConversionMoneda
import org.ucb.cashin.perfil.domain.repository.PerfilRepository
import org.ucb.cashin.tipocambio.domain.repository.TipoCambioRepository
import java.math.BigDecimal

/**
 * Lee la moneda del perfil y, si es dólar, pide el tipo de cambio (Ktor, o el último guardado en Room).
 * Si algo falla, los montos se siguen mostrando en bolivianos.
 */
class ObtenerConversionMonedaUseCase(
    private val perfilRepository: PerfilRepository,
    private val tipoCambioRepository: TipoCambioRepository,
) {
    suspend operator fun invoke(): ConversionMoneda {
        val moneda = perfilRepository.obtener().getOrNull()?.moneda ?: Moneda.BOB
        if (moneda != Moneda.USD) return ConversionMoneda()
        val tasa = try {
            tipoCambioRepository.obtener().bolivianos
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            null
        }
        return if (tasa != null && tasa > 0) ConversionMoneda(Moneda.USD, BigDecimal.valueOf(tasa)) else ConversionMoneda()
    }
}

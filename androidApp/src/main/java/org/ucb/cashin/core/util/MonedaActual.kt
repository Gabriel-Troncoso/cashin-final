package org.ucb.cashin.core.util

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.ucb.cashin.moneda.domain.model.ConversionMoneda

/**
 * La moneda que usa [Formato] para mostrar y leer montos.
 * Es estado de Compose: al cambiarla, se vuelven a dibujar los textos que muestran montos.
 */
object MonedaActual {
    var conversion: ConversionMoneda by mutableStateOf(ConversionMoneda())
        private set

    fun aplicar(nueva: ConversionMoneda) {
        conversion = nueva
    }

    /** Al cerrar sesión se vuelve a bolivianos. */
    fun reiniciar() {
        conversion = ConversionMoneda()
    }
}

package org.ucb.cashin.di

import org.koin.dsl.module
import org.ucb.cashin.recordatorio.domain.GuardarAjusteUseCase
import org.ucb.cashin.recordatorio.domain.ObtenerAjusteUseCase
import org.ucb.cashin.tipocambio.domain.ObtenerTipoCambioUseCase

/** Casos de uso. Se llena al pasar cada feature a Clean Architecture. */
val domainModule = module {
    // --- recordatorio / tipocambio / room ---
    factory { ObtenerAjusteUseCase(get()) }
    factory { GuardarAjusteUseCase(get()) }
    factory { ObtenerTipoCambioUseCase(get()) }
}

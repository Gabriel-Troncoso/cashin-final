package org.ucb.cashin.di

import org.koin.dsl.module
import org.ucb.cashin.metas.domain.usecase.ListarMetasUseCase
import org.ucb.cashin.categorias.domain.usecase.*
import org.ucb.cashin.auth.domain.usecase.*
import org.ucb.cashin.recordatorio.domain.GuardarAjusteUseCase
import org.ucb.cashin.recordatorio.domain.ObtenerAjusteUseCase
import org.ucb.cashin.tipocambio.domain.ObtenerTipoCambioUseCase

/** Casos de uso. Se llena al pasar cada feature a Clean Architecture. */
val domainModule = module {
    factory { ListarMetasUseCase(get()) }
    factory { ListarCategoriasUseCase(get()) }
    factory { CrearCategoriaUseCase(get()) }
    factory { ArchivarCategoriaUseCase(get()) }
    factory { FijarImportanciaCategoriaUseCase(get()) }
    factory { ObservarSesionUseCase(get()) }
    factory { IngresarUseCase(get()) }
    factory { RegistrarUseCase(get()) }
    factory { ObtenerUsuarioActualUseCase(get()) }
    factory { ObtenerCorreoActualUseCase(get()) }
    factory { CerrarSesionUseCase(get()) }
    factory { CambiarContrasenaUseCase(get()) }

    // --- recordatorio / tipocambio / room ---
    factory { ObtenerAjusteUseCase(get()) }
    factory { GuardarAjusteUseCase(get()) }
    factory { ObtenerTipoCambioUseCase(get()) }
}

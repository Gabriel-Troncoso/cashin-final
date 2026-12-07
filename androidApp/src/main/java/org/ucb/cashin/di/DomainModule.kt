package org.ucb.cashin.di

import org.ucb.cashin.categorias.domain.usecase.CategoriaUseCases
import org.ucb.cashin.registros.domain.usecase.RegistroUseCases
import org.ucb.cashin.metas.domain.usecase.MetaUseCases
import org.ucb.cashin.perfil.domain.usecase.PerfilUseCases
import org.ucb.cashin.deudas.domain.usecase.DeudaUseCases
import org.ucb.cashin.desafios.domain.usecase.DesafioUseCases
import org.ucb.cashin.planificados.domain.usecase.PlanificadoUseCases
import org.ucb.cashin.inicio.domain.usecase.ResumenUseCases
import org.ucb.cashin.reportes.domain.usecase.ReporteUseCases
import org.ucb.cashin.configuracion.domain.usecase.ConfiguracionUseCases
import org.koin.dsl.module
import org.ucb.cashin.metas.domain.usecase.ListarMetasUseCase
import org.ucb.cashin.categorias.domain.usecase.*
import org.ucb.cashin.auth.domain.usecase.*
import org.ucb.cashin.recordatorio.domain.usecase.GuardarAjusteUseCase
import org.ucb.cashin.recordatorio.domain.usecase.ObtenerAjusteUseCase
import org.ucb.cashin.tipocambio.domain.usecase.ObtenerTipoCambioUseCase

/** Casos de uso. Se llena al pasar cada feature a Clean Architecture. */
val domainModule = module {
    factory { org.ucb.cashin.desafios.domain.usecase.RenovadorDesafios(get()) }
    factory { org.ucb.cashin.recordatorio.domain.usecase.ActividadRecordatorioUseCases(get()) }
    factory { CategoriaUseCases(get()) }
    factory { RegistroUseCases(get()) }
    factory { MetaUseCases(get()) }
    factory { PerfilUseCases(get()) }
    factory { DeudaUseCases(get()) }
    factory { DesafioUseCases(get()) }
    factory { PlanificadoUseCases(get()) }
    factory { ResumenUseCases(get()) }
    factory { ReporteUseCases(get()) }
    factory { ConfiguracionUseCases(get()) }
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

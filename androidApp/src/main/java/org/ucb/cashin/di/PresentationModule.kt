package org.ucb.cashin.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import org.ucb.cashin.auth.presentation.viewmodel.CrearCuentaViewModel
import org.ucb.cashin.auth.presentation.viewmodel.LoginViewModel
import org.ucb.cashin.auth.presentation.viewmodel.SesionViewModel
import org.ucb.cashin.categorias.presentation.viewmodel.CategoriasViewModel
import org.ucb.cashin.deudas.presentation.viewmodel.DetalleDeudaViewModel
import org.ucb.cashin.deudas.presentation.viewmodel.DeudasViewModel
import org.ucb.cashin.deudas.presentation.viewmodel.FormularioDeudaViewModel
import org.ucb.cashin.inicio.presentation.viewmodel.InicioViewModel
import org.ucb.cashin.metas.presentation.viewmodel.DetalleMetaViewModel
import org.ucb.cashin.metas.presentation.viewmodel.MetasViewModel
import org.ucb.cashin.metas.presentation.viewmodel.NuevaMetaViewModel
import org.ucb.cashin.moneda.presentation.viewmodel.MonedaViewModel
import org.ucb.cashin.perfil.presentation.viewmodel.CambiarContrasenaViewModel
import org.ucb.cashin.perfil.presentation.viewmodel.EditarPerfilViewModel
import org.ucb.cashin.perfil.presentation.viewmodel.PerfilViewModel
import org.ucb.cashin.recordatorio.presentation.viewmodel.RecordatorioViewModel
import org.ucb.cashin.tipocambio.presentation.viewmodel.TipoCambioViewModel
import org.ucb.cashin.planificados.presentation.viewmodel.NuevoPlanificadoViewModel
import org.ucb.cashin.planificados.presentation.viewmodel.PlanificadosViewModel
import org.ucb.cashin.racha.presentation.viewmodel.RachaViewModel
import org.ucb.cashin.registros.presentation.viewmodel.AnotarViewModel
import org.ucb.cashin.registros.presentation.viewmodel.HistorialViewModel
import org.ucb.cashin.reportes.presentation.viewmodel.ReportesViewModel

/** Todos los ViewModels. Las pantallas los piden con koinViewModel(). */
val presentationModule = module {
    // Cuenta
    viewModelOf(::SesionViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::CrearCuentaViewModel)

    // Inicio, anotar e historial
    viewModel {
        InicioViewModel(get(), get(), get(), get(), get(), get())
    }
    // registroId: null para anotar algo nuevo, o el id de la anotación que se edita.
    viewModel { (registroId: String?) -> AnotarViewModel(get(), get(), get(), registroId, get()) }
    viewModelOf(::HistorialViewModel)
    viewModelOf(::ReportesViewModel)

    // Metas
    viewModelOf(::MetasViewModel)
    // metaId: null para una meta nueva, o el id de la meta que se edita.
    viewModel { (metaId: String?) -> NuevaMetaViewModel(get(), metaId) }
    viewModel { (metaId: String) -> DetalleMetaViewModel(get(), metaId) }

    // Menú del Perfil
    viewModelOf(::CategoriasViewModel)
    viewModelOf(::PlanificadosViewModel)
    viewModelOf(::NuevoPlanificadoViewModel)
    viewModelOf(::DeudasViewModel)
    viewModelOf(::DetalleDeudaViewModel)
    viewModelOf(::FormularioDeudaViewModel)
    viewModelOf(::PerfilViewModel)
    viewModelOf(::EditarPerfilViewModel)
    viewModelOf(::CambiarContrasenaViewModel)
    // --- recordatorio / tipocambio / room ---
    viewModelOf(::RecordatorioViewModel)
    viewModelOf(::TipoCambioViewModel)
    viewModelOf(::RachaViewModel)
    viewModelOf(::MonedaViewModel)
}

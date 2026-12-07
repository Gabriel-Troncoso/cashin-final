package org.ucb.cashin.di

import org.koin.core.module.dsl.viewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module
import org.ucb.cashin.auth.presentation.viewmodel.CrearCuentaViewModel
import org.ucb.cashin.auth.presentation.viewmodel.LoginViewModel
import org.ucb.cashin.auth.presentation.viewmodel.SesionViewModel
import org.ucb.cashin.categorias.presentation.viewmodel.CategoriasViewModel
import org.ucb.cashin.ui.desafios.DesafiosViewModel
import org.ucb.cashin.ui.deudas.DetalleDeudaViewModel
import org.ucb.cashin.ui.deudas.DeudasViewModel
import org.ucb.cashin.ui.deudas.FormularioDeudaViewModel
import org.ucb.cashin.ui.inicio.InicioViewModel
import org.ucb.cashin.ui.metas.DetalleMetaViewModel
import org.ucb.cashin.ui.metas.MetasViewModel
import org.ucb.cashin.ui.metas.NuevaMetaViewModel
import org.ucb.cashin.ui.perfil.CambiarContrasenaViewModel
import org.ucb.cashin.ui.perfil.EditarPerfilViewModel
import org.ucb.cashin.ui.perfil.PerfilViewModel
import org.ucb.cashin.recordatorio.presentation.RecordatorioViewModel
import org.ucb.cashin.tipocambio.presentation.TipoCambioViewModel
import org.ucb.cashin.ui.planificados.NuevoPlanificadoViewModel
import org.ucb.cashin.ui.planificados.PlanificadosViewModel
import org.ucb.cashin.ui.racha.RachaViewModel
import org.ucb.cashin.ui.registros.AnotarViewModel
import org.ucb.cashin.ui.registros.HistorialViewModel
import org.ucb.cashin.ui.reportes.ReportesViewModel

/** Todos los ViewModels. Las pantallas los piden con koinViewModel(). */
val presentationModule = module {
    // Cuenta
    viewModelOf(::SesionViewModel)
    viewModelOf(::LoginViewModel)
    viewModelOf(::CrearCuentaViewModel)

    // Inicio, anotar e historial
    viewModel {
        InicioViewModel(get(), get(), get(), get(), get(), get(), get(), get())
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
    viewModelOf(::DesafiosViewModel)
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
}

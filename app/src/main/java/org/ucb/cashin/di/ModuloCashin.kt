package org.ucb.cashin.di

import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module
import org.ucb.cashin.ui.auth.LoginViewModel

internal val moduloCashin = module {
    single { AppContainer(androidContext().resources, androidContext()) }
    single { get<AppContainer>().authRepository }
    single { checkNotNull(get<AppContainer>().configuracionRepository) }
    viewModel { LoginViewModel(get()) }
}

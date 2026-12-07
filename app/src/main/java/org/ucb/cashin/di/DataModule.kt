package org.ucb.cashin.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.ucb.cashin.data.AuthRepository
import org.ucb.cashin.data.CategoriaRepository
import org.ucb.cashin.data.ConfiguracionRepository
import org.ucb.cashin.data.DesafioRepository
import org.ucb.cashin.data.DeudaRepository
import org.ucb.cashin.data.MetaRepository
import org.ucb.cashin.data.PerfilRepository
import org.ucb.cashin.data.PlanificadoRepository
import org.ucb.cashin.data.RegistroRepository
import org.ucb.cashin.data.RenovadorDesafios
import org.ucb.cashin.data.ReporteRepository
import org.ucb.cashin.data.ResumenRepository
import org.ucb.cashin.data.firestore.FirestoreDataSource
import org.ucb.cashin.notificaciones.AjustesRecordatorioDataSource
import org.ucb.cashin.notificaciones.AjustesRecordatorioPreferencias
import org.ucb.cashin.notificaciones.RecordatorioLocal
import org.ucb.cashin.ui.inicio.NivelesVistos

/** Firebase, la fuente de datos de Firestore y los repositorios: una sola instancia de cada uno. */
val dataModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseRemoteConfig.getInstance() }
    single { FirestoreDataSource(get(), get()) }

    single { AuthRepository(get()) }
    single { CategoriaRepository(get()) }
    single { RegistroRepository(get()) }
    single { PerfilRepository(get()) }
    single { ResumenRepository(get()) }
    single { PlanificadoRepository(get()) }
    single { MetaRepository(get()) }
    single { DesafioRepository(get()) }
    single { ReporteRepository(get()) }
    single { DeudaRepository(get()) }
    single { ConfiguracionRepository(get()) }

    // Asigna solos los desafíos de la semana y del mes. Usa los textos de strings.xml.
    single {
        RenovadorDesafios(get(), get(), get(), get(), get(), get(), get(), androidContext().resources)
    }

    // Recordatorio diario. Los ajustes se guardan por ahora con SharedPreferences;
    // para pasarlos a Room solo cambia esta línea.
    single<AjustesRecordatorioDataSource> { AjustesRecordatorioPreferencias(androidContext()) }
    single { RecordatorioLocal(androidContext(), get()) }

    single { NivelesVistos() }
}

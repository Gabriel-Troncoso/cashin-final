package org.ucb.cashin.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.ucb.cashin.database.CashinDatabase
import org.ucb.cashin.recordatorio.data.AjustesRecordatorioRoomDataSource
import org.ucb.cashin.recordatorio.data.RecordatorioRepositoryImpl
import org.ucb.cashin.recordatorio.domain.RecordatorioRepository
import org.ucb.cashin.recordatorio.domain.ProgramadorRecordatorio
import org.ucb.cashin.tipocambio.data.TipoCambioLocalDataSource
import org.ucb.cashin.tipocambio.data.TipoCambioRemoteDataSource
import org.ucb.cashin.tipocambio.data.TipoCambioRepositoryImpl
import org.ucb.cashin.tipocambio.data.TipoCambioRoomDataSource
import org.ucb.cashin.tipocambio.data.TipoCambioService
import org.ucb.cashin.tipocambio.domain.TipoCambioRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.ucb.cashin.auth.data.datasource.AuthFirebaseDataSource
import org.ucb.cashin.auth.data.repository.AuthRepositoryImpl
import org.ucb.cashin.auth.domain.repository.AuthRepository
import org.ucb.cashin.data.CategoriaRepository
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository
import org.ucb.cashin.data.ConfiguracionRepository
import org.ucb.cashin.data.DesafioRepository
import org.ucb.cashin.data.DeudaRepository
import org.ucb.cashin.data.MetaRepository
import org.ucb.cashin.metas.domain.repository.MetasConsultaRepository
import org.ucb.cashin.data.PerfilRepository
import org.ucb.cashin.data.PlanificadoRepository
import org.ucb.cashin.data.RegistroRepository
import org.ucb.cashin.data.RenovadorDesafios
import org.ucb.cashin.data.ReporteRepository
import org.ucb.cashin.data.ResumenRepository
import org.ucb.cashin.core.firestore.FirestoreDataSource
import org.ucb.cashin.notificaciones.RecordatorioLocal
import org.ucb.cashin.ui.inicio.NivelesVistos

/** Firebase, la fuente de datos de Firestore y los repositorios: una sola instancia de cada uno. */
val dataModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseRemoteConfig.getInstance() }
    single { FirestoreDataSource(get(), get()) }

    single { AuthFirebaseDataSource(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single { CategoriaRepository(get()) }
    single<CategoriasRepository> { get<CategoriaRepository>() }
    single { RegistroRepository(get()) }
    single { PerfilRepository(get()) }
    single { ResumenRepository(get()) }
    single { PlanificadoRepository(get()) }
    single { MetaRepository(get()) }
    single<MetasConsultaRepository> { get<MetaRepository>() }
    single { DesafioRepository(get()) }
    single { ReporteRepository(get()) }
    single { DeudaRepository(get()) }
    single { ConfiguracionRepository(get()) }

    // Asigna solos los desafíos de la semana y del mes. Usa los textos de strings.xml.
    single {
        RenovadorDesafios(get(), get(), get(), get(), get(), get(), get(), androidContext().resources)
    }

    single { RecordatorioLocal(androidContext(), get()) }

    single { NivelesVistos() }

    // --- recordatorio / tipocambio / room ---
    single { CashinDatabase.abrir(androidContext()) }
    single { AjustesRecordatorioRoomDataSource(get<CashinDatabase>().ajustes(), androidContext()) }
    single<RecordatorioRepository> { RecordatorioRepositoryImpl(get()) }
    single<ProgramadorRecordatorio> { get<RecordatorioLocal>() }
    single {
        HttpClient(OkHttp) {
            expectSuccess = true
            install(HttpTimeout) { requestTimeoutMillis = 8_000 }
            install(ContentNegotiation) { json(Json { ignoreUnknownKeys = true }) }
        }
    }
    single<TipoCambioRemoteDataSource> { TipoCambioService(get()) }
    single<TipoCambioLocalDataSource> { TipoCambioRoomDataSource(get<CashinDatabase>().tiposDeCambio()) }
    single<TipoCambioRepository> { TipoCambioRepositoryImpl(get(), get()) }
}

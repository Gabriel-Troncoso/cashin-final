package org.ucb.cashin.di

import io.ktor.client.HttpClient
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json
import org.ucb.cashin.database.CashinDatabase
import org.ucb.cashin.recordatorio.data.datasource.AjustesRecordatorioRoomDataSource
import org.ucb.cashin.recordatorio.data.repository.RecordatorioRepositoryImpl
import org.ucb.cashin.recordatorio.domain.repository.RecordatorioRepository
import org.ucb.cashin.recordatorio.domain.repository.ProgramadorRecordatorio
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioLocalDataSource
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioRemoteDataSource
import org.ucb.cashin.tipocambio.data.repository.TipoCambioRepositoryImpl
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioRoomDataSource
import org.ucb.cashin.tipocambio.data.datasource.TipoCambioService
import org.ucb.cashin.tipocambio.domain.repository.TipoCambioRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module
import org.ucb.cashin.auth.data.datasource.AuthFirebaseDataSource
import org.ucb.cashin.auth.data.repository.AuthRepositoryImpl
import org.ucb.cashin.auth.domain.repository.AuthRepository
import org.ucb.cashin.categorias.domain.repository.CategoriaRepository
import org.ucb.cashin.categorias.data.datasource.CategoriaFirestoreDataSource
import org.ucb.cashin.categorias.data.repository.CategoriaRepositoryImpl
import org.ucb.cashin.categorias.domain.repository.CategoriasRepository
import org.ucb.cashin.configuracion.domain.repository.ConfiguracionRepository
import org.ucb.cashin.configuracion.data.datasource.ConfiguracionRemoteConfigDataSource
import org.ucb.cashin.configuracion.data.repository.ConfiguracionRepositoryImpl
import org.ucb.cashin.desafios.domain.repository.DesafioRepository
import org.ucb.cashin.desafios.data.datasource.DesafioFirestoreDataSource
import org.ucb.cashin.desafios.data.repository.DesafioRepositoryImpl
import org.ucb.cashin.deudas.domain.repository.DeudaRepository
import org.ucb.cashin.deudas.data.datasource.DeudaFirestoreDataSource
import org.ucb.cashin.deudas.data.repository.DeudaRepositoryImpl
import org.ucb.cashin.metas.domain.repository.MetaRepository
import org.ucb.cashin.metas.data.datasource.MetaFirestoreDataSource
import org.ucb.cashin.metas.data.repository.MetaRepositoryImpl
import org.ucb.cashin.metas.domain.repository.MetasConsultaRepository
import org.ucb.cashin.perfil.domain.repository.PerfilRepository
import org.ucb.cashin.perfil.data.datasource.PerfilFirestoreDataSource
import org.ucb.cashin.perfil.data.repository.PerfilRepositoryImpl
import org.ucb.cashin.planificados.domain.repository.PlanificadoRepository
import org.ucb.cashin.planificados.data.datasource.PlanificadoFirestoreDataSource
import org.ucb.cashin.planificados.data.repository.PlanificadoRepositoryImpl
import org.ucb.cashin.registros.domain.repository.RegistroRepository
import org.ucb.cashin.registros.data.datasource.RegistroFirestoreDataSource
import org.ucb.cashin.registros.data.repository.RegistroRepositoryImpl
import org.ucb.cashin.desafios.data.repository.RenovadorDesafiosImpl
import org.ucb.cashin.desafios.domain.repository.RenovacionDesafiosRepository
import org.ucb.cashin.reportes.domain.repository.ReporteRepository
import org.ucb.cashin.reportes.data.datasource.ReporteFirestoreDataSource
import org.ucb.cashin.reportes.data.repository.ReporteRepositoryImpl
import org.ucb.cashin.inicio.domain.repository.ResumenRepository
import org.ucb.cashin.inicio.data.datasource.ResumenFirestoreDataSource
import org.ucb.cashin.inicio.data.repository.ResumenRepositoryImpl
import org.ucb.cashin.core.firestore.FirestoreDataSource
import org.ucb.cashin.notificaciones.RecordatorioLocal
import org.ucb.cashin.inicio.presentation.state.NivelesVistos

/** Firebase, la fuente de datos de Firestore y los repositorios: una sola instancia de cada uno. */
val dataModule = module {
    single { FirebaseAuth.getInstance() }
    single { FirebaseFirestore.getInstance() }
    single { FirebaseRemoteConfig.getInstance() }
    single { FirestoreDataSource(get(), get()) }

    single { AuthFirebaseDataSource(get()) }
    single<AuthRepository> { AuthRepositoryImpl(get()) }
    single<CategoriasRepository> { get<CategoriaRepository>() }
    single<MetasConsultaRepository> { get<MetaRepository>() }

    single { CategoriaFirestoreDataSource(get()) }
    single<CategoriaRepository> { CategoriaRepositoryImpl(get()) }
    single { RegistroFirestoreDataSource(get()) }
    single<RegistroRepository> { RegistroRepositoryImpl(get()) }
    single { MetaFirestoreDataSource(get()) }
    single<MetaRepository> { MetaRepositoryImpl(get()) }
    single { PerfilFirestoreDataSource(get()) }
    single<PerfilRepository> { PerfilRepositoryImpl(get()) }
    single { DeudaFirestoreDataSource(get()) }
    single<DeudaRepository> { DeudaRepositoryImpl(get()) }
    single { DesafioFirestoreDataSource(get()) }
    single<DesafioRepository> { DesafioRepositoryImpl(get()) }
    single { PlanificadoFirestoreDataSource(get()) }
    single<PlanificadoRepository> { PlanificadoRepositoryImpl(get()) }
    single { ResumenFirestoreDataSource(get()) }
    single<ResumenRepository> { ResumenRepositoryImpl(get()) }
    single { ReporteFirestoreDataSource(get()) }
    single<ReporteRepository> { ReporteRepositoryImpl(get()) }
    single { ConfiguracionRemoteConfigDataSource(get()) }
    single<ConfiguracionRepository> { ConfiguracionRepositoryImpl(get()) }

    // Asigna solos los desafíos de la semana y del mes. Usa los textos de strings.xml.
    single<RenovacionDesafiosRepository> {
        RenovadorDesafiosImpl(get(), get(), get(), get(), get(), get(), get(), androidContext().resources)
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

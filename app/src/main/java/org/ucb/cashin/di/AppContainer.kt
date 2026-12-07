package org.ucb.cashin.di

import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import org.ucb.cashin.data.ConfiguracionRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import org.ucb.cashin.data.firestore.FirestoreDataSource
import android.content.Context
import android.content.res.Resources
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.compose.auth.ComposeAuth
import io.github.jan.supabase.compose.auth.googleNativeLogin
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.functions.Functions
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.serializer.KotlinXSerializer
import kotlinx.serialization.json.Json
import org.ucb.cashin.BuildConfig
import org.ucb.cashin.data.AuthRepository
import org.ucb.cashin.data.CategoriaRepository
import org.ucb.cashin.data.DesafioRepository
import org.ucb.cashin.data.DeudaRepository
import org.ucb.cashin.data.PreferenciasCuenta
import org.ucb.cashin.data.MetaRepository
import org.ucb.cashin.data.PerfilRepository
import org.ucb.cashin.data.PlanificadoRepository
import org.ucb.cashin.data.RegistroRepository
import org.ucb.cashin.data.RenovadorDesafios
import org.ucb.cashin.data.ReporteRepository
import org.ucb.cashin.data.ResumenRepository
import org.ucb.cashin.notificaciones.RecordatorioLocal

/**
 * Crea una sola vez la conexión con Supabase y los repositorios que usa toda la app.
 * Cada repositorio se crea recién cuando alguien lo necesita por primera vez.
 * [recursos] (de la Application) solo lo usa el renovador de desafíos para escribir sus títulos.
 * [contexto] (la Application) lo usa el recordatorio diario, que se guarda en el teléfono.
 */
class AppContainer(private val recursos: Resources, contexto: Context) {

    val configuracionRepository: ConfiguracionRepository? by lazy {
        if (BuildConfig.USA_FIREBASE) ConfiguracionRepository(FirebaseRemoteConfig.getInstance()) else null
    }

    private val firestore by lazy {
        FirestoreDataSource(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance())
    }

    private fun <T> repositorio(firebase: (FirestoreDataSource) -> T, sql: (SupabaseClient) -> T): T =
        if (BuildConfig.USA_FIREBASE) firebase(firestore) else sql(supabase)

    val supabase: SupabaseClient by lazy { crearSupabase() }

    private fun crearSupabase() = createSupabaseClient(
        supabaseUrl = BuildConfig.SUPABASE_URL,
        supabaseKey = BuildConfig.SUPABASE_KEY,
    ) {
        defaultSerializer = KotlinXSerializer(
            Json {
                ignoreUnknownKeys = true   // si la BD agrega columnas, la app no se rompe
                encodeDefaults = true      // al guardar, se envían todos los campos
            },
        )
        install(Auth)
        install(Postgrest)
        install(Functions)
        // HU-02 (Sprint 5): ingresar con Google con la hoja de cuentas del teléfono (Credential Manager).
        // Sin client ID no se instala: el botón avisa que falta configurarlo en vez de cerrar la app.
        if (googleConfigurado) {
            install(ComposeAuth) { googleNativeLogin(serverClientId = BuildConfig.GOOGLE_WEB_CLIENT_ID) }
        }
    }

    val authRepository: AuthRepository by lazy { repositorio(::AuthRepository, ::AuthRepository) }

    // Sprint 2
    val categoriaRepository: CategoriaRepository by lazy { repositorio(::CategoriaRepository, ::CategoriaRepository) }
    val registroRepository: RegistroRepository by lazy { repositorio(::RegistroRepository, ::RegistroRepository) }
    val perfilRepository: PerfilRepository by lazy { repositorio(::PerfilRepository, ::PerfilRepository) }
    val resumenRepository: ResumenRepository by lazy { repositorio(::ResumenRepository, ::ResumenRepository) }

    // Sprint 3
    val planificadoRepository: PlanificadoRepository by lazy { repositorio(::PlanificadoRepository, ::PlanificadoRepository) }
    val metaRepository: MetaRepository by lazy { repositorio(::MetaRepository, ::MetaRepository) }

    // Sprint 4
    val desafioRepository: DesafioRepository by lazy { repositorio(::DesafioRepository, ::DesafioRepository) }

    // Sprint 5
    val reporteRepository: ReporteRepository by lazy { repositorio(::ReporteRepository, ::ReporteRepository) }
    val deudaRepository: DeudaRepository by lazy { repositorio(::DeudaRepository, ::DeudaRepository) }
    val recordatorio: RecordatorioLocal = RecordatorioLocal(contexto.applicationContext)
    val preferenciasCuenta: PreferenciasCuenta = PreferenciasCuenta(contexto.applicationContext)

    /** HU-22: asigna solos los desafíos de la semana y del mes (una vez por periodo). */
    val renovadorDesafios: RenovadorDesafios by lazy {
        RenovadorDesafios(
            authRepository, desafioRepository, resumenRepository, registroRepository, metaRepository,
            planificadoRepository, categoriaRepository, recursos,
        )
    }

    /**
     * HU-24: último nivel que Inicio mostró en esta sesión de la app (solo en memoria), por usuario
     * para que cerrar sesión y entrar con otra cuenta no celebre de más.
     * Si al volver a Inicio el nivel es mayor, se celebra "¡Subiste al nivel N!".
     */
    val ultimoNivelVisto: MutableMap<String, Int> = mutableMapOf()
    val ultimoXpVisto: MutableMap<String, Int> = mutableMapOf()

    companion object {
        /** Indica si las claves de Supabase están configuradas en local.properties. */
        val estaConfigurado: Boolean
            get() = BuildConfig.USA_FIREBASE || BuildConfig.SUPABASE_URL.startsWith("https://") && BuildConfig.SUPABASE_KEY.isNotBlank()

        /** HU-02: si GOOGLE_WEB_CLIENT_ID está en local.properties. */
        val googleConfigurado: Boolean
            get() = BuildConfig.GOOGLE_WEB_CLIENT_ID.isNotBlank()
    }
}
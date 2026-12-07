package org.ucb.cashin.di

import android.content.Context
import android.content.res.Resources
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.remoteconfig.FirebaseRemoteConfig
import org.ucb.cashin.data.AuthRepository
import org.ucb.cashin.data.CategoriaRepository
import org.ucb.cashin.data.ConfiguracionRepository
import org.ucb.cashin.data.DesafioRepository
import org.ucb.cashin.data.DeudaRepository
import org.ucb.cashin.data.MetaRepository
import org.ucb.cashin.data.PerfilRepository
import org.ucb.cashin.data.PlanificadoRepository
import org.ucb.cashin.data.PreferenciasCuenta
import org.ucb.cashin.data.RegistroRepository
import org.ucb.cashin.data.RenovadorDesafios
import org.ucb.cashin.data.ReporteRepository
import org.ucb.cashin.data.ResumenRepository
import org.ucb.cashin.data.firestore.FirestoreDataSource
import org.ucb.cashin.notificaciones.RecordatorioLocal

/**
 * Crea una sola vez los repositorios que usa toda la app (todos sobre Firebase).
 * Cada repositorio se crea recién cuando alguien lo necesita por primera vez.
 * [recursos] (de la Application) solo lo usa el renovador de desafíos para escribir sus títulos.
 * [contexto] (la Application) lo usa el recordatorio diario, que se guarda en el teléfono.
 */
class AppContainer(private val recursos: Resources, contexto: Context) {

    val configuracionRepository: ConfiguracionRepository by lazy {
        ConfiguracionRepository(FirebaseRemoteConfig.getInstance())
    }

    private val firestore by lazy {
        FirestoreDataSource(FirebaseAuth.getInstance(), FirebaseFirestore.getInstance())
    }

    val authRepository: AuthRepository by lazy { AuthRepository(firestore) }

    // Sprint 2
    val categoriaRepository: CategoriaRepository by lazy { CategoriaRepository(firestore) }
    val registroRepository: RegistroRepository by lazy { RegistroRepository(firestore) }
    val perfilRepository: PerfilRepository by lazy { PerfilRepository(firestore) }
    val resumenRepository: ResumenRepository by lazy { ResumenRepository(firestore) }

    // Sprint 3
    val planificadoRepository: PlanificadoRepository by lazy { PlanificadoRepository(firestore) }
    val metaRepository: MetaRepository by lazy { MetaRepository(firestore) }

    // Sprint 4
    val desafioRepository: DesafioRepository by lazy { DesafioRepository(firestore) }

    // Sprint 5
    val reporteRepository: ReporteRepository by lazy { ReporteRepository(firestore) }
    val deudaRepository: DeudaRepository by lazy { DeudaRepository(firestore) }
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
}

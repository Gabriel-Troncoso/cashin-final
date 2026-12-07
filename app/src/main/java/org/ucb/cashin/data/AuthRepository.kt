package org.ucb.cashin.data

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.tasks.await
import org.ucb.cashin.data.firestore.FirestoreDataSource
import org.ucb.cashin.model.ErrorApp
import org.ucb.cashin.model.ErrorAppException

/** Estado de la sesión, simplificado para la UI. */
enum class EstadoSesion { CARGANDO, CON_SESION, SIN_SESION }

/** Resultado de crear una cuenta. */
enum class ResultadoRegistro {
    /** La cuenta quedó activa y con sesión iniciada. */
    LISTO,
    /** Firebase envió un correo de verificación; el usuario debe confirmarlo y luego ingresar. */
    CONFIRMAR_CORREO,
}

/** Cuenta del usuario con Firebase Authentication: registro, ingreso, contraseña y sesión. */
class AuthRepository(private val firestore: FirestoreDataSource) {

    private val firebase: FirebaseAuth get() = firestore.auth

    /** La recuperación de contraseña de Firebase envía un enlace por correo. */
    val recuperaPorEnlace: Boolean get() = true

    /** Emite el estado de sesión. La navegación raíz (CashinRaiz) reacciona a este Flow. */
    val estadoSesion: Flow<EstadoSesion> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener {
            val usuario = it.currentUser
            trySend(
                if (usuario != null && usuario.isEmailVerified) EstadoSesion.CON_SESION
                else EstadoSesion.SIN_SESION,
            )
        }
        firebase.addAuthStateListener(listener)
        awaitClose { firebase.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    /** Id del usuario actual. */
    fun usuarioIdActual(): String? = firebase.uid

    fun correoActual(): String? = firebase.currentUser?.email

    /** Crea la cuenta, guarda el nombre y envía el correo de verificación. */
    suspend fun registrar(nombre: String, correo: String, contrasena: String): Result<ResultadoRegistro> =
        llamada {
            val usuario = checkNotNull(firebase.createUserWithEmailAndPassword(correo.trim(), contrasena).await().user)
            try {
                usuario.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(nombre.trim()).build()).await()
                usuario.sendEmailVerification().await()
            } finally {
                firebase.signOut()
            }
            ResultadoRegistro.CONFIRMAR_CORREO
        }

    suspend fun ingresar(correo: String, contrasena: String): Result<Unit> = llamada {
        val usuario = checkNotNull(firebase.signInWithEmailAndPassword(correo.trim(), contrasena).await().user)
        if (!usuario.isEmailVerified) {
            firebase.signOut()
            throw ErrorAppException(ErrorApp.CORREO_NO_CONFIRMADO)
        }
    }

    /** Envía al correo el enlace de Firebase para elegir una contraseña nueva. */
    suspend fun enviarCodigoRecuperacion(correo: String): Result<Unit> = llamada {
        firebase.sendPasswordResetEmail(correo.trim()).await()
    }

    /** Firebase no usa código de recuperación: la contraseña se cambia desde el enlace del correo. */
    suspend fun cambiarContrasenaConCodigo(correo: String, codigo: String, nueva: String): Result<Unit> =
        llamada { throw ErrorAppException(ErrorApp.CODIGO_INVALIDO) }

    /** Si la cuenta entró con correo y contraseña. Solo esas pueden cambiar su contraseña desde la app. */
    fun esCuentaConCorreo(): Boolean =
        firebase.currentUser?.providerData?.any { it.providerId == "password" } == true

    /** La cuenta entró con Google (para la bienvenida de la primera vez). */
    fun esCuentaDeGoogle(): Boolean =
        firebase.currentUser?.providerData?.any { it.providerId == "google.com" } == true

    suspend fun ingresarConGoogle(token: String): Result<Unit> = llamada {
        firebase.signInWithCredential(GoogleAuthProvider.getCredential(token, null)).await()
    }

    /** Perfil → Cambiar contraseña: con la sesión iniciada no hace falta la contraseña anterior. */
    suspend fun cambiarContrasena(nueva: String): Result<Unit> = llamada {
        checkNotNull(firebase.currentUser).updatePassword(nueva).await()
    }

    /** Cierra la sesión y borra los datos guardados en memoria. */
    suspend fun cerrarSesion(): Result<Unit> = llamada {
        firebase.signOut()
        firestore.mutex.withLock { firestore.limpiar() }
    }
}

package org.ucb.cashin.core.data

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import org.ucb.cashin.core.model.ErrorApp
import org.ucb.cashin.core.model.ErrorAppException
import java.io.IOException

/**
 * Ejecuta una llamada a Firebase y devuelve Result<T>, traduciendo los errores a [ErrorApp].
 * Todos los métodos de los repositorios pasan por aquí.
 */
suspend fun <T> llamada(bloque: suspend () -> T): Result<T> =
    try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e // nunca tragarse la cancelación de corrutinas
    } catch (e: Throwable) {
        Result.failure(ErrorAppException(traducirError(e), e))
    }

/** Convierte un error de Firebase o de red en un [ErrorApp]. */
internal fun traducirError(e: Throwable): ErrorApp {
    if (e is ErrorAppException) return e.error
    if (generateSequence(e) { it.cause }.any { it is IOException }) return ErrorApp.SIN_CONEXION

    when (e) {
        is FirebaseNetworkException -> return ErrorApp.SIN_CONEXION
        is FirebaseTooManyRequestsException -> return ErrorApp.DEMASIADOS_INTENTOS
        is FirebaseAuthException -> return when (e.errorCode) {
            "ERROR_EMAIL_ALREADY_IN_USE", "ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL" -> ErrorApp.CORREO_YA_REGISTRADO
            "ERROR_WEAK_PASSWORD" -> ErrorApp.CONTRASENA_DEBIL
            "ERROR_INVALID_EMAIL" -> ErrorApp.DATO_INVALIDO
            "ERROR_INVALID_CREDENTIAL", "ERROR_WRONG_PASSWORD", "ERROR_USER_NOT_FOUND" -> ErrorApp.CREDENCIALES_INVALIDAS
            else -> ErrorApp.DESCONOCIDO
        }
        is FirebaseFirestoreException -> return when (e.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> ErrorApp.SIN_PERMISO
            FirebaseFirestoreException.Code.UNAVAILABLE, FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> ErrorApp.SIN_CONEXION
            FirebaseFirestoreException.Code.INVALID_ARGUMENT -> ErrorApp.DATO_INVALIDO
            else -> ErrorApp.DESCONOCIDO
        }
    }

    return ErrorApp.DESCONOCIDO
}

package org.ucb.cashin.auth.domain.repository

import kotlinx.coroutines.flow.Flow
import org.ucb.cashin.auth.domain.model.EstadoSesion
import org.ucb.cashin.auth.domain.model.ResultadoRegistro

interface AuthRepository {
    val estadoSesion: Flow<EstadoSesion>
    fun usuarioIdActual(): String?
    fun correoActual(): String?
    suspend fun registrar(nombre: String, correo: String, contrasena: String): Result<ResultadoRegistro>
    suspend fun ingresar(correo: String, contrasena: String): Result<Unit>
    suspend fun cambiarContrasena(nueva: String): Result<Unit>
    suspend fun cerrarSesion(): Result<Unit>
}

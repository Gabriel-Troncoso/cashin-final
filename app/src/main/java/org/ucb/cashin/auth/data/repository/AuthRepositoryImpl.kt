package org.ucb.cashin.auth.data.repository

import org.ucb.cashin.auth.data.datasource.AuthFirebaseDataSource
import org.ucb.cashin.auth.domain.repository.AuthRepository

class AuthRepositoryImpl(private val fuente: AuthFirebaseDataSource) : AuthRepository {
    override val estadoSesion = fuente.estadoSesion
    override fun usuarioIdActual() = fuente.usuarioIdActual()
    override fun correoActual() = fuente.correoActual()
    override suspend fun registrar(nombre: String, correo: String, contrasena: String) =
        fuente.registrar(nombre, correo, contrasena)
    override suspend fun ingresar(correo: String, contrasena: String) = fuente.ingresar(correo, contrasena)
    override suspend fun cambiarContrasena(nueva: String) = fuente.cambiarContrasena(nueva)
    override suspend fun cerrarSesion() = fuente.cerrarSesion()
}

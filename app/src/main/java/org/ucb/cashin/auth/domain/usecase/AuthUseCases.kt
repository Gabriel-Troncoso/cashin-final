package org.ucb.cashin.auth.domain.usecase

import org.ucb.cashin.auth.domain.repository.AuthRepository

class ObservarSesionUseCase(private val auth: AuthRepository) {
    operator fun invoke() = auth.estadoSesion
}

class IngresarUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(correo: String, contrasena: String) = auth.ingresar(correo, contrasena)
}

class RegistrarUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(nombre: String, correo: String, contrasena: String) =
        auth.registrar(nombre, correo, contrasena)
}

class ObtenerUsuarioActualUseCase(private val auth: AuthRepository) {
    operator fun invoke() = auth.usuarioIdActual()
}

class ObtenerCorreoActualUseCase(private val auth: AuthRepository) {
    operator fun invoke() = auth.correoActual()
}

class CerrarSesionUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.cerrarSesion()
}

class CambiarContrasenaUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(nueva: String) = auth.cambiarContrasena(nueva)
}

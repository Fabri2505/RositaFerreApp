package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.domain.repository.AuthRepository
import javax.inject.Inject

class RegistrarUsuarioUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(nombre: String, correo: String, password: String, telefono: String) =
        repo.registrar(nombre, correo, password, telefono)
}
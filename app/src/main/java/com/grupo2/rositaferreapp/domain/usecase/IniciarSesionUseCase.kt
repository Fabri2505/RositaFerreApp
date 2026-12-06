package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.domain.repository.AuthRepository
import javax.inject.Inject

class IniciarSesionUseCase @Inject constructor(private val repo: AuthRepository) {
    suspend operator fun invoke(correo: String, password: String) = repo.login(correo, password)
}
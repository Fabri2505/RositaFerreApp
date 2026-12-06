package com.grupo2.rositaferreapp.datos.repository

import com.grupo2.rositaferreapp.datos.local.TokenManager
import com.grupo2.rositaferreapp.datos.remote.api.AuthApiService
import com.grupo2.rositaferreapp.datos.remote.dto.AuthDataDto
import com.grupo2.rositaferreapp.datos.remote.dto.LoginRequestDto
import com.grupo2.rositaferreapp.datos.remote.dto.RegistroRequestDto
import com.grupo2.rositaferreapp.domain.repository.AuthRepository
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val apiAuth: AuthApiService,
    private val tokenManager: TokenManager
) : AuthRepository {

    override suspend fun login(correo: String, password: String): Result<AuthDataDto> = runCatching {
        val response = apiAuth.login(LoginRequestDto(correo, password))
        if (response.success) {
            tokenManager.token = response.data.token
            response.data
        } else {
            throw Exception(response.message ?: "Credenciales incorrectas")
        }
    }

    override suspend fun registrar(
        nombre: String,
        correo: String,
        password: String,
        telefono: String
    ): Result<AuthDataDto> = runCatching {
        val response = apiAuth.registrar(RegistroRequestDto(nombre, correo, password, telefono))
        if (response.success) {
            tokenManager.token = response.data.token
            response.data
        } else {
            throw Exception(response.message ?: "No se pudo completar el registro")
        }
    }
}
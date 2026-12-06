package com.grupo2.rositaferreapp.domain.repository

import com.grupo2.rositaferreapp.datos.remote.dto.AuthDataDto

interface AuthRepository {
    suspend fun login(correo: String, password: String): Result<AuthDataDto>
    suspend fun registrar(nombre: String, correo: String, password: String, telefono: String): Result<AuthDataDto>
}
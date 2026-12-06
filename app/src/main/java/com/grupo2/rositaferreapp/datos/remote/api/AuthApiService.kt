package com.grupo2.rositaferreapp.datos.remote.api

import com.grupo2.rositaferreapp.datos.remote.dto.ApiResponseDto
import com.grupo2.rositaferreapp.datos.remote.dto.AuthDataDto
import com.grupo2.rositaferreapp.datos.remote.dto.LoginRequestDto
import com.grupo2.rositaferreapp.datos.remote.dto.RegistroRequestDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {
    @POST("auth/registro")
    suspend fun registrar(@Body request: RegistroRequestDto): ApiResponseDto<AuthDataDto>

    @POST("auth/login")
    suspend fun login(@Body request: LoginRequestDto): ApiResponseDto<AuthDataDto>

    @GET("auth/perfil")
    suspend fun getPerfil(): ApiResponseDto<AuthDataDto>
}
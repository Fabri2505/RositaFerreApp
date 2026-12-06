package com.grupo2.rositaferreapp.datos.remote.dto

data class LoginRequestDto(
    val correo: String,
    val password: String
)

data class RegistroRequestDto(
    val nombre: String,
    val correo: String,
    val password: String,
    val telefono: String = ""
)

data class AuthDataDto(
    val token: String?,
    val nombre: String?,
    val correo: String?,
    val rol: String?
)
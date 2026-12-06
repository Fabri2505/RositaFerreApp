package com.grupo2.rositaferreapp.datos.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T,
    val message: String? = null,
    val timestamp: String? = null
)

data class ListaDataDto<T>(
    val items: List<T>,
    val nextKey: String? = null
)
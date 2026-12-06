package com.grupo2.rositaferreapp.ui.viewmodel

data class AuthUiState(
    val isLoading: Boolean = false,
    val usuarioNombre: String? = null,
    val esAdmin: Boolean = false
)
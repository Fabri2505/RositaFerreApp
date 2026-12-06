package com.grupo2.rositaferreapp.ui.viewmodel

import com.grupo2.rositaferreapp.datos.Producto

data class CatalogoUiState(
    val productos: List<Producto> = emptyList(),
    val isLoading: Boolean = false
)
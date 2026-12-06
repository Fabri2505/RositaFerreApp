package com.grupo2.rositaferreapp.ui.viewmodel

import com.grupo2.rositaferreapp.datos.PedidoAdmin

data class PedidosUiState(
    val pedidos: List<PedidoAdmin> = emptyList(),
    val isLoading: Boolean = false
)
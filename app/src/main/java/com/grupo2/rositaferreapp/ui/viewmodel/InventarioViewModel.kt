package com.grupo2.rositaferreapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.rositaferreapp.datos.StockProducto
import com.grupo2.rositaferreapp.domain.usecase.GestionarInventarioUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class InventarioUiState(
    val stockConsultado: StockProducto? = null,   // último producto consultado (detalle de producto)
    val consultando: Boolean = false,
    val guardando: Boolean = false
)

@HiltViewModel
class InventarioViewModel @Inject constructor(
    private val gestionarInventarioUseCase: GestionarInventarioUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(InventarioUiState())
    val uiState = _uiState.asStateFlow()

    /** Cliente: stock real del producto antes de comprar (PantallaDetalleProducto). */
    fun consultarStock(sku: String) {
        if (sku.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(consultando = true) }
            gestionarInventarioUseCase.consultarStock(sku)
                .onSuccess { stock -> _uiState.update { it.copy(stockConsultado = stock, consultando = false) } }
                .onFailure { _uiState.update { it.copy(consultando = false) } } // sin conexión: se usa el stock local
        }
    }

    /** Admin: fija el stock de un producto (PantallaAdminInventario). */
    fun fijarStock(sku: String, nuevoStock: Int, onResultado: (ok: Boolean, mensaje: String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            gestionarInventarioUseCase.fijarStock(sku, nuevoStock)
                .onSuccess { stock ->
                    _uiState.update { it.copy(guardando = false) }
                    onResultado(true, "Stock actualizado en AWS (${stock.stock} und)")
                }
                .onFailure { error ->
                    _uiState.update { it.copy(guardando = false) }
                    onResultado(false, error.message ?: "No se pudo actualizar el stock en AWS")
                }
        }
    }
}

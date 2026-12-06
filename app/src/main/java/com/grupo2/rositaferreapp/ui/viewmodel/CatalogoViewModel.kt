package com.grupo2.rositaferreapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.rositaferreapp.datos.DatosCatalogo
import com.grupo2.rositaferreapp.datos.Producto
import com.grupo2.rositaferreapp.domain.usecase.EliminarProductoUseCase
import com.grupo2.rositaferreapp.domain.usecase.GetProductosUseCase
import com.grupo2.rositaferreapp.domain.usecase.GuardarProductoUseCase
import com.grupo2.rositaferreapp.ui.event.UiEvent
import com.grupo2.rositaferreapp.ui.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class CatalogoViewModel @Inject constructor(
    private val getProductosUseCase: GetProductosUseCase,
    private val guardarProductoUseCase: GuardarProductoUseCase,
    private val eliminarProductoUseCase: EliminarProductoUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(CatalogoUiState())
    val uiState = _uiState.asStateFlow()

    init {
        cargarProductos()
    }

    fun cargarProductos() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getProductosUseCase()
                .onSuccess { lista ->
                    // Deja DatosCatalogo igual que AWS (ids, productos nuevos y eliminados)
                    DatosCatalogo.reemplazarDesdeServidor(lista)
                    _uiState.update { it.copy(productos = lista, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al cargar productos"))
                }
        }
    }

    fun guardarProducto(producto: Producto, esNuevo: Boolean, onGuardado: () -> Unit = {}) {
        viewModelScope.launch {
            guardarProductoUseCase(producto, esNuevo)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Producto guardado correctamente"))
                    cargarProductos()
                    onGuardado()
                }
                .onFailure { error ->
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al guardar producto"))
                }
        }
    }

    fun eliminarProducto(sku: String) {
        viewModelScope.launch {
            eliminarProductoUseCase(sku)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Producto eliminado"))
                    cargarProductos()
                }
                .onFailure { error ->
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al eliminar producto"))
                }
        }
    }
}
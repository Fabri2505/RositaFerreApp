package com.grupo2.rositaferreapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.rositaferreapp.datos.ItemStock
import com.grupo2.rositaferreapp.datos.PedidoAdmin
import com.grupo2.rositaferreapp.domain.usecase.CrearPedidoUseCase
import com.grupo2.rositaferreapp.domain.usecase.GestionarDespachoUseCase
import com.grupo2.rositaferreapp.domain.usecase.GestionarInventarioUseCase
import com.grupo2.rositaferreapp.domain.usecase.GetPedidosUseCase
import com.grupo2.rositaferreapp.ui.event.UiEvent
import com.grupo2.rositaferreapp.ui.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PedidosViewModel @Inject constructor(
    private val crearPedidoUseCase: CrearPedidoUseCase,
    private val getPedidosUseCase: GetPedidosUseCase,
    private val gestionarDespachoUseCase: GestionarDespachoUseCase,
    private val gestionarInventarioUseCase: GestionarInventarioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(PedidosUiState())
    val uiState = _uiState.asStateFlow()

    fun cargarPedidos(esAdmin: Boolean = false) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            getPedidosUseCase(esAdmin)
                .onSuccess { lista ->
                    _uiState.update { it.copy(pedidos = lista, isLoading = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al cargar pedidos"))
                }
        }
    }

    /**
     * 1. Descuenta el stock del carrito en AWS (todo o nada). Si algo no alcanza, no se registra el pedido.
     * 2. Registra el pedido (POST /pedidos).
     * 3. Si el pedido falla, devuelve el stock descontado.
     */
    fun registrarPedido(pedido: PedidoAdmin, items: List<ItemStock> = emptyList(), onRegistrado: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            if (items.isNotEmpty()) {
                val stock = gestionarInventarioUseCase.descontarStock(items)
                if (stock.isFailure) {
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(
                        stock.exceptionOrNull()?.message ?: "No hay stock suficiente para tu pedido"
                    ))
                    return@launch
                }
            }

            crearPedidoUseCase(pedido)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Pedido ${pedido.codigo} registrado"))
                    cargarPedidos()
                    onRegistrado()
                }
                .onFailure { error ->
                    if (items.isNotEmpty()) {
                        gestionarInventarioUseCase.devolverStock(items, "Pedido ${pedido.codigo} no registrado")
                    }
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al registrar el pedido"))
                }
        }
    }

    fun asignarChofer(codigo: String, chofer: String, placa: String) {
        viewModelScope.launch {
            gestionarDespachoUseCase.asignarChofer(codigo, chofer, placa)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Chofer $chofer asignado"))
                    cargarPedidos(esAdmin = true)
                }
        }
    }

    fun confirmarEntregaChofer(codigo: String) {
        viewModelScope.launch {
            gestionarDespachoUseCase.confirmarEntregaChofer(codigo)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Entrega confirmada por conductor"))
                    cargarPedidos(esAdmin = true)
                }
        }
    }

    fun confirmarPedidoRecibido(codigo: String) {
        viewModelScope.launch {
            gestionarDespachoUseCase.confirmarRecepcionAdmin(codigo)
                .onSuccess {
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Pedido #$codigo marcado como Terminado"))
                    cargarPedidos(esAdmin = true)
                }
        }
    }
}
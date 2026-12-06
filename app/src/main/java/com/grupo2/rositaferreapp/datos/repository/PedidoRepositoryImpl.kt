package com.grupo2.rositaferreapp.datos.repository

import com.grupo2.rositaferreapp.datos.GestorPedidos
import com.grupo2.rositaferreapp.datos.PedidoAdmin
import com.grupo2.rositaferreapp.datos.remote.api.PedidoApiService
import com.grupo2.rositaferreapp.datos.remote.dto.ChoferRequestDto
import com.grupo2.rositaferreapp.datos.remote.dto.PedidoDto
import com.grupo2.rositaferreapp.domain.repository.PedidoRepository
import javax.inject.Inject

class PedidoRepositoryImpl @Inject constructor(
    private val apiPedido: PedidoApiService
) : PedidoRepository {

    override suspend fun crearPedido(pedido: PedidoAdmin): Result<Boolean> = runCatching {
        val dto = PedidoDto(
            codigo = pedido.codigo,
            usuario = pedido.usuario,
            cantidadProductos = pedido.cantidadProductos,
            resumenProductos = pedido.resumenProductos,
            montoTotal = pedido.montoTotal,
            metodoPago = pedido.metodoPago,
            comprobante = pedido.comprobante,
            destino = pedido.destino,
            receptor = pedido.receptor,
            estado = pedido.estado,
            chofer = pedido.chofer,
            placa = pedido.placa,
            confirmadoPorChofer = pedido.confirmadoPorChofer
        )
        val response = apiPedido.crearPedido(dto)
        if (response.success) true
        else throw Exception(response.message?.ifBlank { "No se pudo guardar el pedido en AWS" } ?: "Error desconocido")
    }

    override suspend fun getPedidos(esAdmin: Boolean): Result<List<PedidoAdmin>> = runCatching {
        val response = if (esAdmin) apiPedido.getAdminPedidos() else apiPedido.getPedidosCliente()
        if (response.success) response.data.items.map { it.toDomain() }
        else GestorPedidos.listaPedidos
    }

    override suspend fun asignarChofer(codigo: String, chofer: String, placa: String): Result<Boolean> = runCatching {
        GestorPedidos.asignarChofer(codigo, chofer, placa)
        val response = apiPedido.asignarChofer(codigo, ChoferRequestDto(chofer, placa))
        if (response.success) true
        else throw Exception(response.message?.ifBlank { "Error al asignar chofer en AWS" } ?: "Error desconocido")
    }

    override suspend fun confirmarEntregaChofer(codigo: String): Result<Boolean> = runCatching {
        GestorPedidos.confirmarEntregaChofer(codigo)
        val response = apiPedido.confirmarEntregaChofer(codigo)
        if (response.success) true
        else throw Exception(response.message?.ifBlank { "Error al confirmar entrega en AWS" } ?: "Error desconocido")
    }

    override suspend fun confirmarRecepcionAdmin(codigo: String): Result<Boolean> = runCatching {
        GestorPedidos.aceptarPedidoRecibidoAdmin(codigo)
        val response = apiPedido.confirmarRecepcionAdmin(codigo)
        if (response.success) true
        else throw Exception(response.message?.ifBlank { "Error al confirmar recepción en AWS" } ?: "Error desconocido")
    }
}
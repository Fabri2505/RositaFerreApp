package com.grupo2.rositaferreapp.domain.repository

import com.grupo2.rositaferreapp.datos.PedidoAdmin

interface PedidoRepository {
    suspend fun crearPedido(pedido: PedidoAdmin): Result<Boolean>
    suspend fun getPedidos(esAdmin: Boolean = false): Result<List<PedidoAdmin>>
    suspend fun asignarChofer(codigo: String, chofer: String, placa: String): Result<Boolean>
    suspend fun confirmarEntregaChofer(codigo: String): Result<Boolean>
    suspend fun confirmarRecepcionAdmin(codigo: String): Result<Boolean>
}
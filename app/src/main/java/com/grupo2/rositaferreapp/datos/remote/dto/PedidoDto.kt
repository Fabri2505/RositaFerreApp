package com.grupo2.rositaferreapp.datos.remote.dto

import com.grupo2.rositaferreapp.datos.PedidoAdmin

data class ChoferRequestDto(
    val chofer: String,
    val placa: String
)

data class ChoferDto(
    val nombre: String?,
    val placa: String?,
    val telefono: String?
)

data class PedidoDto(
    val codigo: String?,
    val usuario: String?,
    val cantidadProductos: Int?,
    val resumenProductos: String?,
    val montoTotal: Double?,
    val metodoPago: String?,
    val comprobante: String?,
    val destino: String?,
    val receptor: String?,
    val estado: String?,
    val chofer: String?,
    val placa: String?,
    val confirmadoPorChofer: Boolean?
) {
    fun toDomain(): PedidoAdmin {
        return PedidoAdmin(
            codigo = codigo.orEmpty(),
            usuario = usuario.orEmpty(),
            cantidadProductos = cantidadProductos ?: 0,
            resumenProductos = resumenProductos.orEmpty(),
            montoTotal = montoTotal ?: 0.0,
            metodoPago = metodoPago.orEmpty(),
            comprobante = comprobante.orEmpty(),
            destino = destino.orEmpty(),
            receptor = receptor.orEmpty(),
            estado = estado ?: "En Camino",
            chofer = chofer ?: "Sin asignar",
            placa = placa.orEmpty(),
            confirmadoPorChofer = confirmadoPorChofer ?: false
        )
    }
}
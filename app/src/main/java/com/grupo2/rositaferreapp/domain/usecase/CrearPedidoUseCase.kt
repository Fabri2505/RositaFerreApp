package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.datos.PedidoAdmin
import com.grupo2.rositaferreapp.domain.repository.PedidoRepository
import javax.inject.Inject

class CrearPedidoUseCase @Inject constructor(private val repo: PedidoRepository) {
    suspend operator fun invoke(pedido: PedidoAdmin) = repo.crearPedido(pedido)
}
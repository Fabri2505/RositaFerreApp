// GetPedidosUseCase.kt
package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.domain.repository.PedidoRepository
import javax.inject.Inject

class GetPedidosUseCase @Inject constructor(private val repo: PedidoRepository) {
    suspend operator fun invoke(esAdmin: Boolean = false) = repo.getPedidos(esAdmin)
}
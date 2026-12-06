package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.datos.ItemStock
import com.grupo2.rositaferreapp.domain.repository.InventarioRepository
import javax.inject.Inject

class GestionarInventarioUseCase @Inject constructor(private val repo: InventarioRepository) {
    suspend fun consultarStock(sku: String) = repo.consultarStock(sku)

    suspend fun verificarStock(items: List<ItemStock>) = repo.verificarStock(items)

    suspend fun descontarStock(items: List<ItemStock>) = repo.descontarStock(items)

    suspend fun fijarStock(sku: String, stock: Int) = repo.fijarStock(sku, stock)

    suspend fun devolverStock(items: List<ItemStock>, motivo: String) =
        items.map { repo.ajustarStock(it.sku, it.cantidad, motivo) }
}

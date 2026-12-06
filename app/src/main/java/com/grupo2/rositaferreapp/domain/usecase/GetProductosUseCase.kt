package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.domain.repository.ProductoRepository
import javax.inject.Inject

class GetProductosUseCase @Inject constructor(private val repo: ProductoRepository) {
    suspend operator fun invoke() = repo.getProductos()
}
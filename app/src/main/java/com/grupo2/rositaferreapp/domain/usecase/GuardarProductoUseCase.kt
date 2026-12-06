package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.datos.Producto
import com.grupo2.rositaferreapp.domain.repository.ProductoRepository
import javax.inject.Inject

class GuardarProductoUseCase @Inject constructor(private val repo: ProductoRepository) {
    suspend operator fun invoke(producto: Producto, esNuevo: Boolean) = repo.guardarProducto(producto, esNuevo)
}
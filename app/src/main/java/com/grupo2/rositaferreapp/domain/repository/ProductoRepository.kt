package com.grupo2.rositaferreapp.domain.repository

import com.grupo2.rositaferreapp.datos.Producto

interface ProductoRepository {
    suspend fun getProductos(): Result<List<Producto>>
    suspend fun getStockCritico(): Result<List<Producto>>
    suspend fun guardarProducto(producto: Producto, esNuevo: Boolean): Result<Boolean>
    suspend fun eliminarProducto(sku: String): Result<Boolean>
}
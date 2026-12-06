package com.grupo2.rositaferreapp.domain.repository

import com.grupo2.rositaferreapp.datos.ItemStock
import com.grupo2.rositaferreapp.datos.ResultadoStock
import com.grupo2.rositaferreapp.datos.StockProducto

interface InventarioRepository {
    suspend fun consultarStock(sku: String): Result<StockProducto>
    suspend fun verificarStock(items: List<ItemStock>): Result<ResultadoStock>
    /** Descuenta todo el carrito (todo o nada). Falla con el detalle si algo no alcanza. */
    suspend fun descontarStock(items: List<ItemStock>): Result<ResultadoStock>
    suspend fun fijarStock(sku: String, stock: Int): Result<StockProducto>
    /** Suma (+) o resta (-) unidades. Se usa para devolver stock si el pedido no se pudo registrar. */
    suspend fun ajustarStock(sku: String, ajuste: Int, motivo: String): Result<StockProducto>
}

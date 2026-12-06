package com.grupo2.rositaferreapp.datos.repository

import com.google.gson.Gson
import com.grupo2.rositaferreapp.datos.DatosCatalogo
import com.grupo2.rositaferreapp.datos.ItemStock
import com.grupo2.rositaferreapp.datos.ResultadoStock
import com.grupo2.rositaferreapp.datos.StockProducto
import com.grupo2.rositaferreapp.datos.remote.api.InventarioApiService
import com.grupo2.rositaferreapp.datos.remote.dto.AjusteStockRequestDto
import com.grupo2.rositaferreapp.datos.remote.dto.ApiResponseDto
import com.grupo2.rositaferreapp.datos.remote.dto.ItemCantidadDto
import com.grupo2.rositaferreapp.datos.remote.dto.ItemsRequestDto
import com.grupo2.rositaferreapp.datos.remote.dto.VerificacionDto
import com.grupo2.rositaferreapp.domain.repository.InventarioRepository
import retrofit2.HttpException
import javax.inject.Inject

class InventarioRepositoryImpl @Inject constructor(
    private val apiInventario: InventarioApiService
) : InventarioRepository {

    override suspend fun consultarStock(sku: String): Result<StockProducto> = llamar {
        val response = apiInventario.getStockProducto(sku)
        if (!response.success) throw Exception(response.message ?: "No se pudo consultar el stock")
        response.data.toDomain().also { actualizarCatalogoLocal(it.sku, it.stock) }
    }

    override suspend fun verificarStock(items: List<ItemStock>): Result<ResultadoStock> = llamar {
        val response = apiInventario.verificarCarrito(items.toRequest())
        if (!response.success) throw Exception(response.message ?: "No se pudo verificar el stock")
        response.data.toDomain()
    }

    override suspend fun descontarStock(items: List<ItemStock>): Result<ResultadoStock> = runCatching {
        try {
            val response = apiInventario.descontarStock(items.toRequest())
            if (!response.success) throw Exception(response.message ?: "No se pudo descontar el stock")
            response.data.items.forEach { item ->
                val restante = item.stockRestante
                if (item.sku != null && restante != null) actualizarCatalogoLocal(item.sku, restante)
            }
            response.data.toDomain()
        } catch (e: HttpException) {
            // 409: algún producto no alcanza. El cuerpo trae el detalle por producto.
            val cuerpo = e.response()?.errorBody()?.string()
            val detalle = runCatching { Gson().fromJson(cuerpo, RespuestaVerificacion::class.java) }.getOrNull()
            val problemas = detalle?.data?.toDomain()?.problemas.orEmpty()
            val mensaje = if (problemas.isNotEmpty()) problemas.joinToString("\n")
                          else detalle?.message ?: "Stock insuficiente (${e.code()})"
            throw Exception(mensaje)
        }
    }

    override suspend fun fijarStock(sku: String, stock: Int): Result<StockProducto> = llamar {
        val response = apiInventario.ajustarStock(sku, AjusteStockRequestDto(stock = stock, motivo = "Ajuste desde la app"))
        if (!response.success) throw Exception(response.message ?: "No se pudo actualizar el stock")
        response.data.toDomain().also { actualizarCatalogoLocal(it.sku, it.stock) }
    }

    override suspend fun ajustarStock(sku: String, ajuste: Int, motivo: String): Result<StockProducto> = llamar {
        val response = apiInventario.ajustarStock(sku, AjusteStockRequestDto(ajuste = ajuste, motivo = motivo))
        if (!response.success) throw Exception(response.message ?: "No se pudo ajustar el stock")
        response.data.toDomain().also { actualizarCatalogoLocal(it.sku, it.stock) }
    }

    // ---------------------------------------------------------------- helpers

    private fun List<ItemStock>.toRequest() = ItemsRequestDto(map { ItemCantidadDto(it.sku, it.cantidad) })

    /** Ejecuta la llamada y convierte los errores HTTP en un mensaje legible (el "message" del backend). */
    private suspend fun <T> llamar(bloque: suspend () -> T): Result<T> = runCatching {
        try {
            bloque()
        } catch (e: HttpException) {
            val cuerpo = e.response()?.errorBody()?.string()
            val mensaje = runCatching { Gson().fromJson(cuerpo, ApiResponseDto::class.java).message }.getOrNull()
            throw Exception(mensaje?.ifBlank { null } ?: "Error del servidor (${e.code()})")
        }
    }

    /** Mantiene DatosCatalogo al día para que el cliente vea el stock nuevo sin recargar. Se busca por SKU. */
    private fun actualizarCatalogoLocal(sku: String, stock: Int) {
        val idx = DatosCatalogo.listaProductos.indexOfFirst { it.sku.equals(sku, ignoreCase = true) }
        if (idx == -1) return
        val actual = DatosCatalogo.listaProductos[idx]
        if (actual.stock == stock) return
        DatosCatalogo.listaProductos[idx] = actual.copy(
            stock = stock,
            etiqueta = if (stock == 0) "Agotado" else if (stock < 30) "Stock Bajo" else actual.etiqueta,
            detalleExtra = if (stock == 0) "Agotado" else "Stock: $stock und"
        )
    }

    private data class RespuestaVerificacion(val success: Boolean, val data: VerificacionDto?, val message: String?)
}

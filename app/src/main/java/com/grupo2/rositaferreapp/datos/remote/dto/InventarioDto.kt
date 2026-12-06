package com.grupo2.rositaferreapp.datos.remote.dto

import com.grupo2.rositaferreapp.datos.ResultadoStock
import com.grupo2.rositaferreapp.datos.StockProducto

// Respuestas de la Lambda de inventario (lamdba_inventario). Vienen dentro de ApiResponseDto<T>.

data class InventarioItemDto(
    val id: String?,
    val sku: String?,
    val nombre: String?,
    val categoria: String?,
    val stock: Int?,
    val stockMinimo: Int?,
    val estado: String?,        // "AGOTADO" | "STOCK_BAJO" | "DISPONIBLE"
    val estadoTexto: String?,   // "Agotado" | "Stock Bajo" | "Disponible"
    val disponible: Boolean?,
    val mensaje: String?,       // "¡Últimas 8 unidades!", "Stock disponible: 45 unidades"...
    val stockAnterior: Int? = null
) {
    fun toDomain() = StockProducto(
        sku = sku.orEmpty(),
        nombre = nombre.orEmpty(),
        stock = stock ?: 0,
        estado = estado ?: "DISPONIBLE",
        disponible = disponible ?: ((stock ?: 0) > 0),
        mensaje = mensaje.orEmpty()
    )
}

data class ResumenInventarioDto(
    val total: Int,
    val disponibles: Int,
    val stockBajo: Int,
    val agotados: Int,
    val unidadesTotales: Int,
    val stockMinimo: Int
)

// GET /inventario -> data = { items, nextKey, resumen }
data class InventarioListaDto(
    val items: List<InventarioItemDto>,
    val nextKey: String? = null,
    val resumen: ResumenInventarioDto? = null
)

// POST /inventario/verificar y /inventario/descontar
data class ItemCantidadDto(val id: String, val cantidad: Int)   // id = SKU ("HER-001")
data class ItemsRequestDto(val items: List<ItemCantidadDto>)

data class VerificacionItemDto(
    val id: String?,
    val sku: String?,
    val nombre: String?,
    val cantidadSolicitada: Int?,
    val stock: Int?,
    val alcanza: Boolean?,
    val faltante: Int?,
    val mensaje: String?,
    val descontado: Int? = null,
    val stockRestante: Int? = null
)

data class VerificacionDto(
    val disponible: Boolean,
    val items: List<VerificacionItemDto> = emptyList()
) {
    fun toDomain() = ResultadoStock(
        disponible = disponible,
        problemas = items.filter { it.alcanza == false }
            .map { "${it.nombre.orEmpty().ifBlank { it.sku.orEmpty() }}: ${it.mensaje.orEmpty()}" }
    )
}

// PATCH /admin/inventario/{id}: "stock" (valor final) o "ajuste" (+10 / -5)
data class AjusteStockRequestDto(
    val stock: Int? = null,
    val ajuste: Int? = null,
    val motivo: String? = null
)

package com.grupo2.rositaferreapp.datos

// Modelos de inventario usados por la UI (se mapean desde InventarioDto.kt)

data class StockProducto(
    val sku: String,
    val nombre: String,
    val stock: Int,
    val estado: String,      // "AGOTADO" | "STOCK_BAJO" | "DISPONIBLE"
    val disponible: Boolean,
    val mensaje: String      // texto listo para mostrar al cliente
)

data class ItemStock(val sku: String, val cantidad: Int)

data class ResultadoStock(
    val disponible: Boolean,
    val problemas: List<String> = emptyList()   // ej. "Pintura Látex...: Solo quedan 8 unidades"
)

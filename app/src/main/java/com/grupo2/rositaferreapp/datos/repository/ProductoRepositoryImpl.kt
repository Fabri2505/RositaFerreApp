package com.grupo2.rositaferreapp.datos.repository

import com.grupo2.rositaferreapp.datos.DatosCatalogo
import com.grupo2.rositaferreapp.datos.Producto
import com.google.gson.Gson
import com.grupo2.rositaferreapp.datos.remote.api.ProductoApiService
import com.grupo2.rositaferreapp.datos.remote.dto.ApiResponseDto
import com.grupo2.rositaferreapp.datos.remote.dto.ProductoDto
import com.grupo2.rositaferreapp.domain.repository.ProductoRepository
import retrofit2.HttpException
import javax.inject.Inject

class ProductoRepositoryImpl @Inject constructor(
    private val apiProducto: ProductoApiService
) : ProductoRepository {

    override suspend fun getProductos(): Result<List<Producto>> = runCatching {
        try {
            val response = apiProducto.getProductos()
            if (response.success) response.data.items.map { it.toDomain() }
            else DatosCatalogo.listaProductos
        } catch (e: Exception) {
            DatosCatalogo.listaProductos
        }
    }

    override suspend fun getStockCritico(): Result<List<Producto>> = runCatching {
        try {
            val response = apiProducto.getStockCritico()
            if (response.success) response.data.items.map { it.toDomain() }
            else DatosCatalogo.listaProductos.filter { it.stock < 30 }
        } catch (e: Exception) {
            DatosCatalogo.listaProductos.filter { it.stock < 30 }
        }
    }

    override suspend fun guardarProducto(producto: Producto, esNuevo: Boolean): Result<Boolean> = llamar {
        val dto = ProductoDto(
            // Al crear, el backend asigna el siguiente id libre (no se envía el id local)
            id = if (esNuevo) null else producto.id.toString(),
            sku = producto.sku,
            nombre = producto.nombre,
            marca = producto.marca,
            subtituloMarca = producto.subtituloMarca,
            categoria = producto.categoria,
            precio = producto.precio,
            precioAnterior = producto.precioAnterior,
            detalleExtra = producto.detalleExtra.ifBlank { "Stock: ${producto.stock} und" },
            etiqueta = producto.etiqueta,
            esEtiquetaNaranja = producto.esEtiquetaNaranja,
            stock = producto.stock,
            descripcion = producto.descripcion,
            incluyeCaja = producto.incluyeCaja
        )
        val response = if (esNuevo) apiProducto.crearProducto(dto)
                       else apiProducto.actualizarProducto(producto.sku, dto)
        if (!response.success) throw Exception(response.message ?: "No se pudo guardar el producto")
        true
    }

    override suspend fun eliminarProducto(sku: String): Result<Boolean> = llamar {
        val response = apiProducto.eliminarProducto(sku)
        if (!response.success) throw Exception(response.message ?: "No se pudo eliminar el producto")
        true
    }

    /** Convierte errores HTTP (400/404/409) en el "message" que devuelve la Lambda. */
    private suspend fun <T> llamar(bloque: suspend () -> T): Result<T> = runCatching {
        try {
            bloque()
        } catch (e: HttpException) {
            val cuerpo = e.response()?.errorBody()?.string()
            val mensaje = runCatching { Gson().fromJson(cuerpo, ApiResponseDto::class.java).message }.getOrNull()
            throw Exception(mensaje?.ifBlank { null } ?: "Error del servidor (${e.code()})")
        }
    }
}
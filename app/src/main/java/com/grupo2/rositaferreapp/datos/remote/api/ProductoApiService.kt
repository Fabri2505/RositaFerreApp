package com.grupo2.rositaferreapp.datos.remote.api

import com.grupo2.rositaferreapp.datos.remote.dto.ApiResponseDto
import com.grupo2.rositaferreapp.datos.remote.dto.ListaDataDto
import com.grupo2.rositaferreapp.datos.remote.dto.ProductoDto
import retrofit2.http.*

interface ProductoApiService {
    @GET("categorias")
    suspend fun getCategorias(): ApiResponseDto<List<String>>

    @GET("productos")
    suspend fun getProductos(): ApiResponseDto<ListaDataDto<ProductoDto>>

    @GET("productos/{id}")
    suspend fun getProductoPorId(@Path("id") id: Int): ApiResponseDto<ProductoDto>

    @GET("admin/productos")
    suspend fun getAdminProductos(): ApiResponseDto<ListaDataDto<ProductoDto>>

    @POST("admin/productos")
    suspend fun crearProducto(@Body producto: ProductoDto): ApiResponseDto<ProductoDto>

    // {id} acepta el id de DynamoDB o el SKU. Se envía el SKU, que coincide siempre.
    @PUT("admin/productos/{id}")
    suspend fun actualizarProducto(
        @Path("id") id: String,
        @Body producto: ProductoDto
    ): ApiResponseDto<ProductoDto>

    @DELETE("admin/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: String): ApiResponseDto<Any>

    @GET("admin/stock-critico")
    suspend fun getStockCritico(): ApiResponseDto<ListaDataDto<ProductoDto>>
}
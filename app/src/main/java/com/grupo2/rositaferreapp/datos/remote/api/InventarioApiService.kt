package com.grupo2.rositaferreapp.datos.remote.api

import com.grupo2.rositaferreapp.datos.remote.dto.AjusteStockRequestDto
import com.grupo2.rositaferreapp.datos.remote.dto.ApiResponseDto
import com.grupo2.rositaferreapp.datos.remote.dto.InventarioItemDto
import com.grupo2.rositaferreapp.datos.remote.dto.InventarioListaDto
import com.grupo2.rositaferreapp.datos.remote.dto.ItemsRequestDto
import com.grupo2.rositaferreapp.datos.remote.dto.VerificacionDto
import retrofit2.http.*

/**
 * {id} acepta el id de DynamoDB ("2") o el SKU ("HER-001").
 * Usamos siempre el SKU: los id de DatosCatalogo no coinciden con los de DynamoDB.
 */
interface InventarioApiService {
    @GET("inventario")
    suspend fun getInventario(
        @Query("categoria") categoria: String? = null,
        @Query("estado") estado: String? = null
    ): ApiResponseDto<InventarioListaDto>

    @GET("inventario/{id}")
    suspend fun getStockProducto(@Path("id") sku: String): ApiResponseDto<InventarioItemDto>

    @POST("inventario/verificar")
    suspend fun verificarCarrito(@Body request: ItemsRequestDto): ApiResponseDto<VerificacionDto>

    @POST("inventario/descontar")
    suspend fun descontarStock(@Body request: ItemsRequestDto): ApiResponseDto<VerificacionDto>

    @PATCH("admin/inventario/{id}")
    suspend fun ajustarStock(
        @Path("id") sku: String,
        @Body request: AjusteStockRequestDto
    ): ApiResponseDto<InventarioItemDto>
}

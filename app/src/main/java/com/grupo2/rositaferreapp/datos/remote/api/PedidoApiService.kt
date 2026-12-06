package com.grupo2.rositaferreapp.datos.remote.api

import com.grupo2.rositaferreapp.datos.remote.dto.*
import retrofit2.http.*

interface PedidoApiService {
    @POST("pedidos")
    suspend fun crearPedido(@Body pedido: PedidoDto): ApiResponseDto<PedidoDto>

    @GET("pedidos")
    suspend fun getPedidosCliente(): ApiResponseDto<ListaDataDto<PedidoDto>>

    @GET("pedidos/{codigo}")
    suspend fun getPedidoPorCodigo(@Path("codigo") codigo: String): ApiResponseDto<PedidoDto>

    @GET("admin/pedidos")
    suspend fun getAdminPedidos(): ApiResponseDto<ListaDataDto<PedidoDto>>

    @PATCH("admin/pedidos/{codigo}/chofer")
    suspend fun asignarChofer(
        @Path("codigo") codigo: String,
        @Body chofer: ChoferRequestDto
    ): ApiResponseDto<PedidoDto>

    @PATCH("admin/pedidos/{codigo}/entrega-chofer")
    suspend fun confirmarEntregaChofer(@Path("codigo") codigo: String): ApiResponseDto<PedidoDto>

    @PATCH("admin/pedidos/{codigo}/recepcion")
    suspend fun confirmarRecepcionAdmin(@Path("codigo") codigo: String): ApiResponseDto<PedidoDto>

    @GET("admin/choferes")
    suspend fun getChoferes(): ApiResponseDto<List<ChoferDto>>
}
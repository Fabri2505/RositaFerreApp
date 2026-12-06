package com.grupo2.rositaferreapp.di

import com.grupo2.rositaferreapp.datos.local.TokenManager
import com.grupo2.rositaferreapp.datos.remote.api.AuthApiService
import com.grupo2.rositaferreapp.datos.remote.api.InventarioApiService
import com.grupo2.rositaferreapp.datos.remote.api.PedidoApiService
import com.grupo2.rositaferreapp.datos.remote.api.ProductoApiService
import com.grupo2.rositaferreapp.datos.repository.AuthRepositoryImpl
import com.grupo2.rositaferreapp.datos.repository.InventarioRepositoryImpl
import com.grupo2.rositaferreapp.datos.repository.PedidoRepositoryImpl
import com.grupo2.rositaferreapp.datos.repository.ProductoRepositoryImpl
import com.grupo2.rositaferreapp.domain.repository.AuthRepository
import com.grupo2.rositaferreapp.domain.repository.InventarioRepository
import com.grupo2.rositaferreapp.domain.repository.PedidoRepository
import com.grupo2.rositaferreapp.domain.repository.ProductoRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // Reemplazar con la URL de AWS de tu compañero
    private const val BASE_URL = "https://vzk4sumwd6.execute-api.us-east-1.amazonaws.com/"

    @Provides
    @Singleton
    fun provideOkHttpClient(tokenManager: TokenManager): OkHttpClient {
        return OkHttpClient.Builder()
            .addInterceptor { chain ->
                val requestBuilder = chain.request().newBuilder()
                tokenManager.token?.let { token ->
                    requestBuilder.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(requestBuilder.build())
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideRetrofit(okHttpClient: OkHttpClient): Retrofit {
        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    @Provides
    @Singleton
    fun provideAuthApiService(retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)

    @Provides
    @Singleton
    fun provideProductoApiService(retrofit: Retrofit): ProductoApiService =
        retrofit.create(ProductoApiService::class.java)

    @Provides
    @Singleton
    fun providePedidoApiService(retrofit: Retrofit): PedidoApiService =
        retrofit.create(PedidoApiService::class.java)

    @Provides
    @Singleton
    fun provideInventarioApiService(retrofit: Retrofit): InventarioApiService =
        retrofit.create(InventarioApiService::class.java)

    @Provides
    @Singleton
    fun provideInventarioRepository(apiInventario: InventarioApiService): InventarioRepository =
        InventarioRepositoryImpl(apiInventario)

    @Provides
    @Singleton
    fun provideAuthRepository(apiAuth: AuthApiService, tokenManager: TokenManager): AuthRepository =
        AuthRepositoryImpl(apiAuth, tokenManager)

    @Provides
    @Singleton
    fun provideProductoRepository(apiProducto: ProductoApiService): ProductoRepository =
        ProductoRepositoryImpl(apiProducto)

    @Provides
    @Singleton
    fun providePedidoRepository(apiPedido: PedidoApiService): PedidoRepository =
        PedidoRepositoryImpl(apiPedido)
}
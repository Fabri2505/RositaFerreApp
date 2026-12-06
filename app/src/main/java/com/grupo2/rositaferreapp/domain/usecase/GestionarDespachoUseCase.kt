package com.grupo2.rositaferreapp.domain.usecase

import com.grupo2.rositaferreapp.domain.repository.PedidoRepository
import javax.inject.Inject

class GestionarDespachoUseCase @Inject constructor(private val repo: PedidoRepository) {
    suspend fun asignarChofer(codigo: String, chofer: String, placa: String) =
        repo.asignarChofer(codigo, chofer, placa)

    suspend fun confirmarEntregaChofer(codigo: String) =
        repo.confirmarEntregaChofer(codigo)

    suspend fun confirmarRecepcionAdmin(codigo: String) =
        repo.confirmarRecepcionAdmin(codigo)
}
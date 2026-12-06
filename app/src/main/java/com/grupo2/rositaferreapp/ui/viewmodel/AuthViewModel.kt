package com.grupo2.rositaferreapp.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.grupo2.rositaferreapp.domain.usecase.IniciarSesionUseCase
import com.grupo2.rositaferreapp.domain.usecase.RegistrarUsuarioUseCase
import com.grupo2.rositaferreapp.ui.event.UiEvent
import com.grupo2.rositaferreapp.ui.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val iniciarSesionUseCase: IniciarSesionUseCase,
    private val registrarUsuarioUseCase: RegistrarUsuarioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState = _uiState.asStateFlow()

    fun login(correo: String, password: String, onExito: (String, Boolean) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            iniciarSesionUseCase(correo, password)
                .onSuccess { auth ->
                    val nombre = auth.nombre ?: correo
                    val esAdmin = auth.rol.equals("ADMIN", ignoreCase = true)
                    _uiState.update { it.copy(isLoading = false, usuarioNombre = nombre, esAdmin = esAdmin) }
                    onExito(nombre, esAdmin)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al iniciar sesión"))
                }
        }
    }

    fun registrar(nombre: String, correo: String, password: String, telefono: String, onExito: (String) -> Unit) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            registrarUsuarioUseCase(nombre, correo, password, telefono)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, usuarioNombre = nombre) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje("Registro exitoso"))
                    onExito(nombre)
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false) }
                    eventBus.sendEvent(UiEvent.MostrarMensaje(error.message ?: "Error al registrar cuenta"))
                }
        }
    }
}
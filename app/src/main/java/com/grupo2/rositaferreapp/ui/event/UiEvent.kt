package com.grupo2.rositaferreapp.ui.event

sealed interface UiEvent {
    data class MostrarMensaje(val mensaje: String) : UiEvent
}
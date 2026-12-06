package com.grupo2.rositaferreapp.componentes

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import com.grupo2.rositaferreapp.ui.event.UiEvent
import com.grupo2.rositaferreapp.ui.event.UiEventBus
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppScaffold(
    eventBus: UiEventBus,
    content: @Composable (PaddingValues) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        eventBus.events.collectLatest { event ->
            when (event) {
                is UiEvent.MostrarMensaje -> {
                    snackbarHostState.showSnackbar(event.mensaje)
                }
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { paddingValues ->
        content(paddingValues)
    }
}
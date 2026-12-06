package com.grupo2.rositaferreapp.componentes

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.grupo2.rositaferreapp.ui.theme.NaranjaPrincipal

@Composable
fun LoadingScreen(mensaje: String = "Cargando información...") {
    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator(color = NaranjaPrincipal)
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
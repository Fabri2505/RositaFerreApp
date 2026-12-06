package com.grupo2.rositaferreapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.grupo2.rositaferreapp.componentes.AppScaffold
import com.grupo2.rositaferreapp.navegacion.ControladorNavegacion
import com.grupo2.rositaferreapp.navegacion.RutaPantalla
import com.grupo2.rositaferreapp.ui.event.UiEventBus
import com.grupo2.rositaferreapp.ui.pantallas.*
import com.grupo2.rositaferreapp.ui.theme.RositaFerreAppTheme
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var eventBus: UiEventBus

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            RositaFerreAppTheme {
                val navController = remember { ControladorNavegacion() }

                AppScaffold(eventBus = eventBus) { paddingValues ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(paddingValues)
                    ) {
                        when (navController.pantallaActual) {
                            RutaPantalla.BIENVENIDA -> PantallaBienvenida(navController)
                            RutaPantalla.LOGIN -> PantallaLogin(navController)
                            RutaPantalla.LOGIN_ADMIN -> PantallaLoginAdmin(navController)
                            RutaPantalla.PANEL_ADMIN -> PantallaPanelAdmin(navController)
                            RutaPantalla.ADMIN_PRODUCTOS -> PantallaAdminProductos(navController)
                            RutaPantalla.ADMIN_INVENTARIO -> PantallaAdminInventario(navController)
                            RutaPantalla.ADMIN_PEDIDOS -> PantallaAdminPedidos(navController)
                            RutaPantalla.REGISTRO -> PantallaRegistro(navController)
                            RutaPantalla.CATALOGO -> PantallaCatalogo(navController)
                            RutaPantalla.DETALLE -> PantallaDetalleProducto(navController)
                            RutaPantalla.CARRITO -> PantallaCarrito(navController)
                            RutaPantalla.ENTREGA -> PantallaEntrega(navController)
                            RutaPantalla.PAGO -> PantallaPago(navController)
                            RutaPantalla.PAGO_EXITOSO -> PantallaPagoExitoso(navController)
                            RutaPantalla.PEDIDOS -> PantallaPedidos(navController)
                            RutaPantalla.ESTADO_PEDIDO -> PantallaEstadoPedido(navController)
                            RutaPantalla.RECLAMO -> PantallaReclamo(navController)
                        }
                    }
                }
            }
        }
    }
}
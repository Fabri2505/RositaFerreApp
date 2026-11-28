package com.grupo2.rositaferreapp.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo2.rositaferreapp.R
import com.grupo2.rositaferreapp.navegacion.ControladorNavegacion
import com.grupo2.rositaferreapp.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPanelAdmin(navController: ControladorNavegacion) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ferreteriarosita),
                            contentDescription = null,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.size(28.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Rosita S.A.C.", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(color = NaranjaPrincipal, shape = RoundedCornerShape(4.dp)) {
                                    Text("ADMIN", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Home, contentDescription = null, tint = AzulSecundario, modifier = Modifier.size(12.dp))
                                Spacer(modifier = Modifier.width(2.dp))
                                Text("SJL Principal", fontSize = 11.sp, color = AzulSecundario, fontWeight = FontWeight.Bold)
                                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = AzulSecundario, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { }) {
                        Icon(Icons.Default.Notifications, contentDescription = "Alertas", tint = Color(0xFFD32F2F))
                    }
                    Surface(
                        color = Color(0xFFFDECEA), // Fondo rojito claro
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .padding(end = 12.dp)
                            .clickable { navController.irABienvenida() }
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar Sesión", tint = Color(0xFFD32F2F), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Salir", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = BlancoTarjeta)
            )
        },
        bottomBar = {
            Column(modifier = Modifier.fillMaxWidth()) {
                HorizontalDivider(color = ContenedorAlto)
                Surface(color = BlancoTarjeta, modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ItemBarraInferior("Dashboard", Icons.Default.Menu, true)
                        ItemBarraInferior("Productos", Icons.Default.ShoppingCart, false) { navController.irAAdminProductos() }
                        ItemBarraInferior("Inventario", Icons.Default.Home, false) { navController.irAAdminInventario() }
                        ItemBarraInferior("Pedidos", Icons.Default.List, false) { navController.irAAdminPedidos() }
                    }
                }
            }
        },
        containerColor = FondoPantalla
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            // Saludo y Filtros Temporales
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(8.dp).background(AzulSecundario, CircleShape))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Almacén Central SJL • Turno Mañana", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = AzulSecundario)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Hola, Ing. Juan 👋", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)

            }
            Text("Control general de operaciones y despacho ferretero", fontSize = 12.sp, color = TextoSecundario)

            Spacer(modifier = Modifier.height(20.dp))

            // Despachos Pendientes
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Despachos Pendientes", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
                // Se eliminó la etiqueta de "3 urgentes" a petición
            }

            Spacer(modifier = Modifier.height(10.dp))

            ItemDespacho(pedido = "#ROS-88501", cliente = "Constructora Los Andes", tipo = "Obra Prioritaria", monto = "S/ 4,250.00", estado = "Pago al contado", accion = "Aprobar Despacho", alClick = { navController.irAAdminPedidos() })
            Spacer(modifier = Modifier.height(8.dp))
            ItemDespacho(pedido = "#ROS-88503", cliente = "Maestro Carlos M.", tipo = "Mostrador / Recojo", monto = "S/ 833.90", estado = "Yape verificado", accion = "En preparación", esSecundario = true, alClick = { navController.irAAdminPedidos() })

            Spacer(modifier = Modifier.height(12.dp))
            // Se quitó el (24)
            Text("Ver todos los pedidos en curso →", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = AzulSecundario, modifier = Modifier.fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally).clickable { navController.irAAdminPedidos() })

            Spacer(modifier = Modifier.height(24.dp))

            // Stock Crítico
            Surface(color = Color(0xFFD32F2F), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Warning, contentDescription = null, tint = Color.White, modifier = Modifier.size(32.dp))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Acción Requerida", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                        Text("5 artículos requieren ajuste o reposición de stock.", fontSize = 11.sp, color = Color.White)
                    }
                    Surface(color = Color.White, shape = RoundedCornerShape(6.dp), modifier = Modifier.clickable { navController.irAAdminInventario() }) {
                        Text("Ir al Inventario", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Ahora se le pasa el recurso de la imagen real a la función
            ItemStockCritico("Cemento Sol Tipo I 42.5kg", "Quedan 18 bolsas (Mín: 100)", true, R.drawable.cemento) { navController.irAAdminInventario() }
            Spacer(modifier = Modifier.height(8.dp))
            ItemStockCritico("Fierro 1/2\" Aceros Arequipa", "Quedan 12 varillas (Mín: 80)", false, R.drawable.fierro) { navController.irAAdminInventario() }

            Spacer(modifier = Modifier.height(24.dp))

            // Acciones Frecuentes (Grid 2x2)
            Text("Acciones Rápidas", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TarjetaAccion("Nuevo Producto", "Registrar SKU y código", Icons.Default.AddCircle, Modifier.weight(1f).clickable { navController.irAAdminProductos() })
                TarjetaAccion("Ajuste de Stock", "Gestión de inventario", Icons.Default.Edit, Modifier.weight(1f).clickable { navController.irAAdminInventario() })
            }

            Spacer(modifier = Modifier.height(10.dp))
            // Solo dejamos Gestión de Pedidos, el otro (Cierre Caja) se quitó, así que dejamos el espacio vacío a la derecha
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TarjetaAccion("Gestión de Pedidos", "Despachos y entregas", Icons.Default.List, Modifier.weight(1f).clickable { navController.irAAdminPedidos() })
                Spacer(modifier = Modifier.weight(1f)) // Este spacer ocupa el lugar del botón eliminado para no romper el grid
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
fun ItemDespacho(pedido: String, cliente: String, tipo: String, monto: String, estado: String, accion: String, esSecundario: Boolean = false, alClick: () -> Unit = {}) {
    Surface(color = BlancoTarjeta, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(pedido, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold, color = AzulSecundario)
                    Spacer(modifier = Modifier.width(6.dp))
                    Surface(color = ContenedorBajo, shape = RoundedCornerShape(4.dp)) {
                        Text(tipo, fontSize = 9.sp, color = TextoSecundario, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                }
                Text(monto, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(cliente, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
                Text(estado, fontSize = 11.sp, color = TextoSecundario)
            }
            Spacer(modifier = Modifier.height(12.dp))

            if (esSecundario) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = alClick, modifier = Modifier.weight(1f).height(36.dp), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(0.dp)) {
                        Text("Empacando", fontSize = 11.sp, color = TextoSecundario)
                    }
                    OutlinedButton(onClick = alClick, modifier = Modifier.weight(1f).height(36.dp), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(0.dp)) {
                        Text(accion, fontSize = 11.sp, color = TextoOscuro)
                    }
                }
            } else {
                Button(onClick = alClick, colors = ButtonDefaults.buttonColors(containerColor = NaranjaPrincipal), modifier = Modifier.fillMaxWidth().height(40.dp), shape = RoundedCornerShape(8.dp)) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(accion, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

// Actualizada para recibir el ID de la imagen y mostrarla
@Composable
fun ItemStockCritico(nombre: String, estado: String, muyCritico: Boolean, imagenId: Int, alClick: () -> Unit = {}) {
    Surface(color = BlancoTarjeta, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = imagenId),
                contentDescription = nombre,
                modifier = Modifier
                    .size(48.dp)
                    .background(ContenedorBajo, RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(nombre, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                    if (muyCritico) {
                        Surface(color = Color(0xFFD32F2F), shape = RoundedCornerShape(4.dp)) {
                            Text("Crítico", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                        }
                    }
                }
                Text(estado, fontSize = 11.sp, color = if(muyCritico) Color(0xFFD32F2F) else TextoSecundario)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(onClick = alClick, colors = ButtonDefaults.buttonColors(containerColor = if (muyCritico) Color(0xFF8D6E63) else ContenedorAlto), shape = RoundedCornerShape(8.dp), contentPadding = PaddingValues(horizontal = 10.dp), modifier = Modifier.height(32.dp)) {
                Text(if (muyCritico) "Inventario" else "Inventario", fontSize = 10.sp, color = if(muyCritico) Color.White else TextoOscuro)
            }
        }
    }
}

@Composable
fun TarjetaAccion(titulo: String, subtitulo: String, icono: ImageVector, modifier: Modifier = Modifier) {
    Surface(color = BlancoTarjeta, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp, modifier = modifier) {
        Column(modifier = Modifier.padding(14.dp)) {
            Icon(icono, contentDescription = null, tint = NaranjaPrincipal, modifier = Modifier.size(24.dp))
            Spacer(modifier = Modifier.height(10.dp))
            Text(titulo, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro)
            Text(subtitulo, fontSize = 10.sp, color = TextoSecundario)
        }
    }
}

@Composable
private fun ItemBarraInferior(titulo: String, icono: ImageVector, activo: Boolean, alClick: () -> Unit = {}) {
    val colorItem = if (activo) NaranjaPrincipal else TextoSecundario
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { alClick() }.padding(horizontal = 8.dp, vertical = 4.dp)) {
        Icon(icono, contentDescription = titulo, tint = colorItem, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(titulo, fontSize = 11.sp, fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium, color = colorItem)
    }
}
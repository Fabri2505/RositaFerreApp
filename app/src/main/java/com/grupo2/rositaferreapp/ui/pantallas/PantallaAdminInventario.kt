package com.grupo2.rositaferreapp.ui.pantallas

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo2.rositaferreapp.R
import com.grupo2.rositaferreapp.datos.DatosCatalogo
import com.grupo2.rositaferreapp.datos.Producto
import com.grupo2.rositaferreapp.navegacion.ControladorNavegacion
import com.grupo2.rositaferreapp.ui.theme.*
import androidx.hilt.navigation.compose.hiltViewModel
import com.grupo2.rositaferreapp.ui.viewmodel.CatalogoViewModel
import com.grupo2.rositaferreapp.ui.viewmodel.InventarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdminInventario(
    navController: ControladorNavegacion,
    catalogoViewModel: CatalogoViewModel = hiltViewModel(),
    inventarioViewModel: InventarioViewModel = hiltViewModel()
) {
    val contexto = LocalContext.current

    // Al entrar, trae los productos de AWS: DatosCatalogo queda con los mismos ids/stock que DynamoDB
    LaunchedEffect(Unit) { catalogoViewModel.cargarProductos() }

    var tabSeleccionado by remember { mutableStateOf("Todos") }
    var textoBusqueda by remember { mutableStateOf("") }
    // Gatillo para recomponer contadores cuando cambia el stock de cualquier ítem
    var versionInventario by remember { mutableIntStateOf(0) }

    // Se lee directo de DatosCatalogo para recomponer cuando llegan los datos de AWS
    val todosLosProductos = DatosCatalogo.listaProductos.toList()

    // 1. Filtro de búsqueda en tiempo real
    val productosFiltradosBusqueda = todosLosProductos.filter {
        it.nombre.contains(textoBusqueda, ignoreCase = true) ||
                it.sku.contains(textoBusqueda, ignoreCase = true)
    }

    // 2. Filtro de Tabs sobre los resultados de búsqueda
    val productosMostrar = when (tabSeleccionado) {
        "Agotados" -> productosFiltradosBusqueda.filter { it.stock == 0 }
        "Stock Bajo" -> productosFiltradosBusqueda.filter { it.stock in 1..29 }
        else -> productosFiltradosBusqueda
    }

    // Contadores dinámicos para los Tabs
    val totalAgotados = todosLosProductos.count { it.stock == 0 }
    val totalBajo = todosLosProductos.count { it.stock in 1..29 }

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
                            }
                        }
                    }
                },
                actions = {
                    IconButton(onClick = { }) { Icon(Icons.Default.Notifications, contentDescription = "Alertas", tint = Color(0xFFD32F2F)) }
                    Surface(
                        color = Color(0xFFFDECEA),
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
            Surface(color = BlancoTarjeta, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ItemBarraInferiorAdminInventario("Dashboard", Icons.Default.Menu, false) { navController.irAPanelAdmin() }
                    ItemBarraInferiorAdminInventario("Productos", Icons.Default.ShoppingCart, false) { navController.irAAdminProductos() }
                    ItemBarraInferiorAdminInventario("Inventario", Icons.Default.Home, true) { }
                    ItemBarraInferiorAdminInventario("Pedidos", Icons.Default.List, false) { navController.irAAdminPedidos() }
                }
            }
        },
        containerColor = FondoPantalla
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // --- BLOQUE 1: CABECERAS Y ALERTAS ---
            item {
                Column {
                    Text("CENTRO DE OPERACIONES", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = TextoSecundario)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Text("Gestión de Inventario", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Surface(color = BlancoTarjeta, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).background(ContenedorBajo, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Home, contentDescription = null, tint = AzulSecundario)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Sede Operativa Activa", fontSize = 10.sp, color = AzulSecundario, fontWeight = FontWeight.Bold)
                                Text("Almacén Central San Juan de L...", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("Sector SJL Industrial - Módulo Principal", fontSize = 10.sp, color = TextoSecundario)
                            }
                        }
                    }

                    if (totalBajo > 0 || totalAgotados > 0) {
                        Spacer(modifier = Modifier.height(16.dp))
                        Surface(color = Color(0xFFFDECEA), shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.Top) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFD32F2F), modifier = Modifier.size(24.dp).padding(top = 4.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("ATENCIÓN PRIORITARIA", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
                                    Text("$totalAgotados productos AGOTADOS y $totalBajo en NIVEL CRÍTICO", fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFB71C1C), lineHeight = 18.sp)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("Riesgo de parada en despacho mayorista.", fontSize = 11.sp, color = TextoOscuro, lineHeight = 14.sp)
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Button(
                                        onClick = { Toast.makeText(contexto, "Orden de reposición generada", Toast.LENGTH_SHORT).show() },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD32F2F)),
                                        modifier = Modifier.fillMaxWidth().height(40.dp),
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Icon(Icons.Default.ShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Generar Orden de Compra", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // --- BLOQUE 2: BUSCADOR Y TABS ---
            item {
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(
                            value = textoBusqueda,
                            onValueChange = { textoBusqueda = it },
                            placeholder = { Text("Buscar SKU o producto...", fontSize = 13.sp, color = TextoSecundario) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = TextoSecundario) },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.White,
                                unfocusedContainerColor = Color.White,
                                focusedBorderColor = AzulSecundario,
                                unfocusedBorderColor = ContenedorAlto
                            )
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = { Toast.makeText(contexto, "Escáner listo", Toast.LENGTH_SHORT).show() },
                            colors = ButtonDefaults.buttonColors(containerColor = AzulSecundario),
                            modifier = Modifier.height(50.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(painterResource(id = R.drawable.ic_launcher_foreground), contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Escanear", fontSize = 13.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TabFiltroAdminInventario("Todos", "${todosLosProductos.size}", tabSeleccionado == "Todos", Modifier.weight(1f)) { tabSeleccionado = "Todos" }
                        TabFiltroAdminInventario("Agotados", "$totalAgotados", tabSeleccionado == "Agotados", Modifier.weight(1.2f), Color(0xFFD32F2F)) { tabSeleccionado = "Agotados" }
                        TabFiltroAdminInventario("Stock Bajo", "$totalBajo", tabSeleccionado == "Stock Bajo", Modifier.weight(1.2f), NaranjaPrincipal) { tabSeleccionado = "Stock Bajo" }
                    }
                }
            }

            // --- BLOQUE 3: LISTA DE PRODUCTOS ---
            if (productosMostrar.isEmpty()) {
                item {
                    Text("No hay resultados para esta vista.", fontSize = 14.sp, color = TextoSecundario, modifier = Modifier.padding(16.dp))
                }
            } else {
                items(productosMostrar, key = { it.id }) { producto ->
                    TarjetaProductoInventario(
                        producto = producto,
                        onGuardarStock = { nuevoStock ->
                            // 1. Actualiza en memoria compartida para que el Cliente lo vea al instante (AGOTADO si es 0)
                            val idx = DatosCatalogo.listaProductos.indexOfFirst { it.sku == producto.sku }
                            if (idx != -1) {
                                val actual = DatosCatalogo.listaProductos[idx]
                                DatosCatalogo.listaProductos[idx] = actual.copy(
                                    stock = nuevoStock,
                                    etiqueta = if (nuevoStock == 0) "Agotado" else if (nuevoStock < 30) "Stock Bajo" else actual.etiqueta,
                                    detalleExtra = if (nuevoStock == 0) "Agotado" else "Stock: $nuevoStock und"
                                )
                                versionInventario++
                            }

                            // 2. Sincroniza con AWS (PATCH /admin/inventario/{sku}). Se usa el SKU porque
                            //    los id locales no coinciden con DynamoDB. Antes se usaba HttpURLConnection,
                            //    que no admite PATCH: el cambio nunca llegaba a AWS.
                            inventarioViewModel.fijarStock(producto.sku, nuevoStock) { _, msg ->
                                Toast.makeText(contexto, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun TabFiltroAdminInventario(texto: String, cantidad: String, seleccionado: Boolean, modifier: Modifier, colorInsignia: Color = AzulSecundario, alClick: () -> Unit) {
    Surface(
        color = if (seleccionado) AzulSecundario else BlancoTarjeta,
        shape = RoundedCornerShape(20.dp),
        shadowElevation = if (seleccionado) 2.dp else 0.dp,
        border = if (!seleccionado) androidx.compose.foundation.BorderStroke(1.dp, ContenedorAlto) else null,
        modifier = modifier.clickable { alClick() }
    ) {
        Row(modifier = Modifier.padding(vertical = 8.dp, horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
            if (!seleccionado && colorInsignia != AzulSecundario) {
                Box(modifier = Modifier.size(6.dp).background(colorInsignia, CircleShape))
                Spacer(modifier = Modifier.width(4.dp))
            }
            Text(
                text = texto,
                color = if (seleccionado) Color.White else TextoSecundario,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(6.dp))
            Surface(color = if (seleccionado) Color.White.copy(alpha = 0.2f) else colorInsignia, shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = cantidad,
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
fun TarjetaProductoInventario(
    producto: Producto,
    onGuardarStock: (Int) -> Unit
) {
    var stockInput by remember(producto.id, producto.stock) { mutableStateOf(producto.stock.toString()) }
    var stockFijado by remember(producto.id, producto.stock) { mutableIntStateOf(producto.stock) }
    var mostrarConfirmacion by remember { mutableStateOf(false) }

    val esBajo = stockFijado in 1..29
    val esAgotado = stockFijado == 0
    val colorBorde = if (esAgotado) Color(0xFFD32F2F) else if (esBajo) NaranjaPrincipal else ContenedorAlto

    Surface(
        color = BlancoTarjeta,
        shape = RoundedCornerShape(12.dp),
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, colorBorde),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            if (esAgotado) {
                Surface(color = Color(0xFFD32F2F), shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    Text("AGOTADO", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            } else if (esBajo) {
                Surface(color = NaranjaPrincipal, shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    Text("STOCK BAJO ($stockFijado)", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            } else {
                Surface(color = ContenedorBajo, shape = RoundedCornerShape(4.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                    Text("DISPONIBLE ($stockFijado UNIDADES)", color = AzulSecundario, fontSize = 9.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                }
            }

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("SKU: ${producto.sku}", fontSize = 10.sp, color = TextoSecundario, fontWeight = FontWeight.Bold)
                    Text(producto.nombre, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro, lineHeight = 18.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.LocationOn, contentDescription = null, tint = AzulSecundario, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Anaquel Principal", fontSize = 11.sp, color = TextoSecundario)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("• Mínimo: 30", fontSize = 11.sp, color = TextoSecundario)
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Image(
                    painter = painterResource(id = producto.imagenId),
                    contentDescription = null,
                    modifier = Modifier.size(60.dp).background(FondoPantalla, RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = ContenedorAlto)
            Spacer(modifier = Modifier.height(12.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Surface(color = FondoPantalla, shape = RoundedCornerShape(8.dp), border = androidx.compose.foundation.BorderStroke(1.dp, ContenedorAlto), modifier = Modifier.weight(1f).height(44.dp)) {
                    Row(modifier = Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                            val actual = stockInput.toIntOrNull() ?: 0
                            if (actual > 0) stockInput = (actual - 1).toString()
                            mostrarConfirmacion = false
                        }, contentAlignment = Alignment.Center) {
                            Text("−", fontSize = 20.sp, color = AzulSecundario, fontWeight = FontWeight.Bold)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().background(Color.White), contentAlignment = Alignment.Center) {
                            Text(stockInput, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
                        }
                        Box(modifier = Modifier.weight(1f).fillMaxHeight().clickable {
                            val actual = stockInput.toIntOrNull() ?: 0
                            stockInput = (actual + 1).toString()
                            mostrarConfirmacion = false
                        }, contentAlignment = Alignment.Center) {
                            Text("+", fontSize = 20.sp, color = AzulSecundario, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))

                Button(
                    onClick = {
                        val nuevo = stockInput.toIntOrNull() ?: 0
                        stockFijado = nuevo
                        mostrarConfirmacion = true
                        onGuardarStock(nuevo)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = if (mostrarConfirmacion) Color(0xFF4CAF50) else AzulSecundario),
                    modifier = Modifier.weight(1f).height(44.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    if (mostrarConfirmacion) {
                        Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Guardado", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    } else {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Actualizar", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun ItemBarraInferiorAdminInventario(titulo: String, icono: ImageVector, activo: Boolean, alClick: () -> Unit = {}) {
    val colorItem = if (activo) NaranjaPrincipal else TextoSecundario
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { alClick() }.padding(horizontal = 8.dp, vertical = 4.dp)) {
        Icon(icono, contentDescription = titulo, tint = colorItem, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(titulo, fontSize = 11.sp, fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium, color = colorItem)
    }
}
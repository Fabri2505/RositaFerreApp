package com.grupo2.rositaferreapp.ui.pantallas

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import android.widget.Toast
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.grupo2.rositaferreapp.R
import com.grupo2.rositaferreapp.datos.DatosCatalogo
import com.grupo2.rositaferreapp.datos.Producto
import com.grupo2.rositaferreapp.navegacion.ControladorNavegacion
import com.grupo2.rositaferreapp.ui.theme.*
import com.grupo2.rositaferreapp.ui.viewmodel.CatalogoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaAdminProductos(
    navController: ControladorNavegacion,
    catalogoViewModel: CatalogoViewModel = hiltViewModel()
) {
    val contexto = LocalContext.current
    // Al entrar, trae los productos de AWS (DatosCatalogo queda igual que DynamoDB)
    LaunchedEffect(Unit) { catalogoViewModel.cargarProductos() }

    // Estado por defecto es "Todos"
    var tabSeleccionado by remember { mutableStateOf("Todos") }
    var textoBuscar by remember { mutableStateOf("") }

    // Control de estado del formulario
    var mostrarFormulario by remember { mutableStateOf(false) }
    var productoEditando by remember { mutableStateOf<Producto?>(null) }
    var publicado by remember { mutableStateOf(true) }

    // Campos editables del formulario (se cargan al abrir Editar / Nuevo)
    var formNombre by remember { mutableStateOf("") }
    var formSku by remember { mutableStateOf("") }
    var formCategoria by remember { mutableStateOf(DatosCatalogo.categorias[1]) }
    var formMarca by remember { mutableStateOf("") }
    var formPrecio by remember { mutableStateOf("") }
    var formStock by remember { mutableStateOf("") }
    var menuCategoria by remember { mutableStateOf(false) }
    var productoAEliminar by remember { mutableStateOf<Producto?>(null) }

    LaunchedEffect(mostrarFormulario, productoEditando) {
        if (mostrarFormulario) {
            val p = productoEditando
            formNombre = p?.nombre ?: ""
            formSku = p?.sku ?: ""
            formCategoria = p?.categoria?.takeIf { it in DatosCatalogo.categorias && it != "Todos" } ?: DatosCatalogo.categorias[1]
            formMarca = p?.marca ?: ""
            formPrecio = p?.precio?.toString() ?: ""
            formStock = p?.stock?.toString() ?: ""
        }
    }

    // Confirmación antes de eliminar
    productoAEliminar?.let { aEliminar ->
        AlertDialog(
            onDismissRequest = { productoAEliminar = null },
            title = { Text("Eliminar producto") },
            text = { Text("¿Eliminar \"${aEliminar.nombre}\" (${aEliminar.sku})? Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    catalogoViewModel.eliminarProducto(aEliminar.sku)
                    productoAEliminar = null
                }) { Text("Eliminar", color = Color(0xFFD32F2F), fontWeight = FontWeight.Bold) }
            },
            dismissButton = { TextButton(onClick = { productoAEliminar = null }) { Text("Cancelar") } }
        )
    }

    // Obtenemos los productos reales y aplicamos el filtro de BÚSQUEDA DE TEXTO
    val productosBusqueda = DatosCatalogo.listaProductos.filter {
        it.nombre.contains(textoBuscar, ignoreCase = true) ||
                it.sku.contains(textoBuscar, ignoreCase = true) ||
                it.marca.contains(textoBuscar, ignoreCase = true)
    }

    // A esos productos buscados, les aplicamos el filtro de CATEGORÍA
    val productosMostrar = if (tabSeleccionado == "Todos") {
        productosBusqueda
    } else {
        productosBusqueda.filter { it.categoria == tabSeleccionado }
    }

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
                    IconButton(onClick = { }) { Icon(Icons.Default.Notifications, contentDescription = "Alertas") }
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
            Surface(color = BlancoTarjeta, shadowElevation = 8.dp, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp, horizontal = 4.dp), horizontalArrangement = Arrangement.SpaceAround, verticalAlignment = Alignment.CenterVertically) {
                    ItemBarraInferiorAdmin("Dashboard", Icons.Default.Menu, false) { navController.irAPanelAdmin() }
                    ItemBarraInferiorAdmin("Productos", Icons.Default.ShoppingCart, true) { }
                    ItemBarraInferiorAdmin("Inventario", Icons.Default.Home, false) { navController.irAAdminInventario() }
                    ItemBarraInferiorAdmin("Pedidos", Icons.Default.List, false) { navController.irAAdminPedidos() }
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
            // Cabecera Catálogo
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("Catálogo y Productos", fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(6.dp).background(NaranjaPrincipal, CircleShape))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${DatosCatalogo.listaProductos.size} productos registrados", fontSize = 12.sp, color = TextoSecundario)
                    }
                }

                Button(
                    onClick = {
                        productoEditando = null
                        mostrarFormulario = true
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NaranjaPrincipal),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Nuevo", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Buscador
            OutlinedTextField(
                value = textoBuscar,
                onValueChange = { textoBuscar = it },
                placeholder = { Text("Buscar por código SKU o nombre...", fontSize = 13.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = { Icon(painterResource(id = R.drawable.ic_launcher_foreground), contentDescription = "Barcode", modifier = Modifier.size(20.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(14.dp))

            // TABS DE CATEGORÍAS (Desplazables horizontalmente)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TabFiltroAdmin("Todos", "${DatosCatalogo.listaProductos.size}", tabSeleccionado == "Todos") { tabSeleccionado = "Todos" }

                // Generar dinámicamente un botón por cada categoría que existe
                DatosCatalogo.categorias.forEach { categoria ->
                    val cantidad = DatosCatalogo.listaProductos.count { it.categoria == categoria }
                    if(cantidad > 0) {
                        TabFiltroAdmin(categoria, "$cantidad", tabSeleccionado == categoria) { tabSeleccionado = categoria }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ====== FORMULARIO DE EDICIÓN ======
            if (mostrarFormulario) {
                Surface(color = BlancoTarjeta, shape = RoundedCornerShape(14.dp), shadowElevation = 2.dp, modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(34.dp).background(DuraznoClaro, CircleShape), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Edit, contentDescription = null, tint = NaranjaOscuro, modifier = Modifier.size(18.dp))
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(if(productoEditando != null) "Editando Producto" else "Crear Producto", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, color = TextoOscuro)
                                    Text("Información principal", fontSize = 11.sp, color = TextoSecundario)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(16.dp))

                        Text("Nombre del Producto *", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = formNombre,
                            onValueChange = { formNombre = it },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = OutlinedTextFieldDefaults.colors(unfocusedContainerColor = ContenedorBajo),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Código SKU", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = formSku,
                                    onValueChange = { formSku = it.uppercase() },
                                    // El SKU identifica el producto en AWS: solo se elige al crear
                                    readOnly = productoEditando != null,
                                    singleLine = true,
                                    placeholder = { Text("HER-030", fontSize = 12.sp) },
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Categoría", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                Box {
                                    OutlinedTextField(
                                        value = formCategoria,
                                        onValueChange = {},
                                        readOnly = true,
                                        singleLine = true,
                                        trailingIcon = {
                                            IconButton(onClick = { menuCategoria = true }) {
                                                Icon(Icons.Default.ArrowDropDown, contentDescription = "Elegir categoría")
                                            }
                                        },
                                        shape = RoundedCornerShape(8.dp)
                                    )
                                    DropdownMenu(expanded = menuCategoria, onDismissRequest = { menuCategoria = false }) {
                                        DatosCatalogo.categorias.filter { it != "Todos" }.forEach { cat ->
                                            DropdownMenuItem(
                                                text = { Text(cat) },
                                                onClick = { formCategoria = cat; menuCategoria = false }
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Marca", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = formMarca,
                                    onValueChange = { formMarca = it },
                                    singleLine = true,
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Precio (S/)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(4.dp))
                                OutlinedTextField(
                                    value = formPrecio,
                                    onValueChange = { formPrecio = it.filter { c -> c.isDigit() || c == '.' } },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                    shape = RoundedCornerShape(8.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        Text("Stock (unidades)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        OutlinedTextField(
                            value = formStock,
                            onValueChange = { formStock = it.filter { c -> c.isDigit() } },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            placeholder = { Text("0", fontSize = 12.sp) },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp)
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Fotografía Principal", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (productoEditando != null) {
                                Box(modifier = Modifier.size(70.dp).background(ContenedorAlto, RoundedCornerShape(8.dp)), contentAlignment = Alignment.Center) {
                                    Image(painter = painterResource(id = productoEditando!!.imagenId), contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(8.dp)), contentScale = ContentScale.Crop)
                                }
                            }
                            Surface(color = BlancoTarjeta, border = androidx.compose.foundation.BorderStroke(1.dp, NaranjaPrincipal), shape = RoundedCornerShape(8.dp), modifier = Modifier.size(70.dp)) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                                    Icon(Icons.Default.Add, contentDescription = null, tint = NaranjaPrincipal)
                                    Text("Cambiar", fontSize = 10.sp, color = NaranjaPrincipal)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Info, contentDescription = null, tint = AzulSecundario)
                                Spacer(modifier = Modifier.width(8.dp))
                                Column {
                                    Text("Publicado en la App", fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text("Visible a clientes", fontSize = 11.sp, color = TextoSecundario)
                                }
                            }
                            Switch(checked = publicado, onCheckedChange = { publicado = it }, colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = NaranjaPrincipal))
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Botones Guardar/Cancelar
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedButton(
                                onClick = { mostrarFormulario = false },
                                modifier = Modifier.weight(1f).height(48.dp),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Text("Cancelar", color = TextoOscuro, fontWeight = FontWeight.Bold)
                            }
                            Button(
                                onClick = {
                                    val precio = formPrecio.toDoubleOrNull()
                                    val stock = formStock.ifBlank { "0" }.toIntOrNull()
                                    when {
                                        formNombre.isBlank() -> Toast.makeText(contexto, "Ingresa el nombre del producto", Toast.LENGTH_SHORT).show()
                                        formSku.isBlank() -> Toast.makeText(contexto, "Ingresa el código SKU", Toast.LENGTH_SHORT).show()
                                        precio == null || precio <= 0 -> Toast.makeText(contexto, "Ingresa un precio válido", Toast.LENGTH_SHORT).show()
                                        stock == null -> Toast.makeText(contexto, "Ingresa un stock válido", Toast.LENGTH_SHORT).show()
                                        else -> {
                                            val base = productoEditando
                                            val producto = base?.copy(
                                                nombre = formNombre.trim(), sku = formSku.trim(), categoria = formCategoria,
                                                marca = formMarca.trim(), precio = precio, stock = stock
                                            ) ?: Producto(
                                                id = 0, sku = formSku.trim(), nombre = formNombre.trim(), categoria = formCategoria,
                                                marca = formMarca.trim(), precio = precio, stock = stock,
                                                etiqueta = "Nuevo", detalleExtra = "Stock: $stock und",
                                                imagenId = R.drawable.ferreteriarosita
                                            )
                                            // POST /admin/productos (nuevo) o PUT /admin/productos/{sku} (editar)
                                            catalogoViewModel.guardarProducto(producto, esNuevo = base == null) {
                                                mostrarFormulario = false
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.weight(1f).height(48.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = NaranjaPrincipal),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Guardar", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // ====== LISTADO GENERAL ======
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.List, contentDescription = null, tint = TextoOscuro)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Resultados (${productosMostrar.size})", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Listado Dinámico
            if (productosMostrar.isEmpty()) {
                Text("No se encontraron productos.", fontSize = 14.sp, color = TextoSecundario, modifier = Modifier.padding(16.dp))
            } else {
                productosMostrar.forEach { producto ->
                    ItemListaStockAdmin(
                        producto = producto,
                        navController = navController,
                        alEditarClick = {
                            productoEditando = producto
                            mostrarFormulario = true
                        },
                        alEliminarClick = { productoAEliminar = producto }
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
fun TabFiltroAdmin(texto: String, cantidad: String, seleccionado: Boolean, alClick: () -> Unit) {
    Surface(
        color = if (seleccionado) NaranjaPrincipal else ContenedorAlto,
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier.clickable { alClick() }
    ) {
        Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(texto, color = if (seleccionado) Color.White else TextoSecundario, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(6.dp))
            Surface(color = if (seleccionado) NaranjaOscuro else BlancoTarjeta, shape = CircleShape) {
                Text(cantidad, color = if (seleccionado) Color.White else TextoOscuro, fontSize = 10.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
            }
        }
    }
}

@Composable
fun ItemListaStockAdmin(producto: Producto, navController: ControladorNavegacion, alEditarClick: () -> Unit, alEliminarClick: () -> Unit = {}) {
    val advertenciaStock = producto.stock < 30

    Surface(color = BlancoTarjeta, shape = RoundedCornerShape(12.dp), shadowElevation = 1.dp, modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp)) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(id = producto.imagenId),
                contentDescription = producto.nombre,
                modifier = Modifier.size(54.dp).background(ContenedorBajo, RoundedCornerShape(8.dp)).clip(RoundedCornerShape(8.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(producto.categoria, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = AzulSecundario)
                    Text("S/ ${producto.precio}0", fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                }
                Text(producto.nombre, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = TextoOscuro, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 4.dp)) {
                    Text("SKU: ${producto.sku} • ", fontSize = 10.sp, color = TextoSecundario)
                    Surface(color = if (advertenciaStock) DuraznoClaro else ContenedorAlto, shape = RoundedCornerShape(4.dp)) {
                        Text("Stock: ${producto.stock}", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if(advertenciaStock) Color(0xFFD32F2F) else TextoOscuro, modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp))
                    }
                }
            }

            // Iconos de Acción Directos
            Spacer(modifier = Modifier.width(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                IconButton(onClick = alEditarClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Edit, contentDescription = "Editar", tint = AzulSecundario, modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = { navController.irAAdminInventario() }, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Build, contentDescription = "Ajustar Stock", tint = Color(0xFFD32F2F), modifier = Modifier.size(18.dp))
                }
                IconButton(onClick = alEliminarClick, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = TextoSecundario, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ItemBarraInferiorAdmin(titulo: String, icono: ImageVector, activo: Boolean, alClick: () -> Unit) {
    val colorItem = if (activo) NaranjaPrincipal else TextoSecundario
    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { alClick() }.padding(horizontal = 8.dp, vertical = 4.dp)) {
        Icon(icono, contentDescription = titulo, tint = colorItem, modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.height(2.dp))
        Text(titulo, fontSize = 11.sp, fontWeight = if (activo) FontWeight.Bold else FontWeight.Medium, color = colorItem)
    }
}
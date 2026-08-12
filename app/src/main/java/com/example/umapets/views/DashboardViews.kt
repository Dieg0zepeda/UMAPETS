package com.example.umapets.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.umapets.models.Especie
import com.example.umapets.models.Expediente

// --- COLORES ---
val VerdeAzulado = Color(0xFF2A9D8F) // El color principal (Azul/Verdoso)
val AzulOscuroTexto = Color(0xFF1E293B)
val BlancoFondo = Color(0xFFFFFFFF)

// Colores extra adaptados al Verde Azulado
val FondoApp = Color(0xFFFAFAFA)
val FondoVerdeClaro = Color(0xFFE9F5F4) // Fondo suave para las tarjetas
val FondoIconos = Color(0xFFF1F8F7)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(navController: NavController) {
    val listaPacientes = com.example.umapets.controllers.VeterinariaController.listaExpedientes
    var textoBusqueda by remember { mutableStateOf("") }

    val pacientesFiltrados = listaPacientes.toList().filter {
        it.nombreAnimal.contains(textoBusqueda, ignoreCase = true)
    }

    Scaffold(
        bottomBar = { BarraNavegacionInferiorImagen() },
        containerColor = FondoApp
    ) { paddingValues ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 16.dp)
        ) {
            // 1. ENCABEZADO (Enfocado en Recepción)
            item {
                Text(text = "Panel de Recepción", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuroTexto)
                Text(text = "¡Buen turno!", fontSize = 24.sp, color = AzulOscuroTexto)
                Spacer(modifier = Modifier.height(20.dp))
            }

            // 2. BANNER PRINCIPAL (Color VerdeAzulado)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth().height(140.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = VerdeAzulado),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(text = "Gestión de Admisión", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(text = "Clínica Veterinaria", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)

                            Spacer(modifier = Modifier.height(12.dp))

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                                modifier = Modifier.clickable { navController.navigate("nuevo_expediente") }
                            ) {
                                Text(
                                    text = "Nuevo Paciente",
                                    color = VerdeAzulado,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 3. CATEGORÍAS (Acciones rápidas de recepción)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Acciones Rápidas", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuroTexto)
                }
                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    BotonCategoria(icono = Icons.Default.Add, titulo = "Registro", color = VerdeAzulado) {
                        navController.navigate("nuevo_expediente")
                    }
                    BotonCategoria(icono = Icons.Default.DateRange, titulo = "Agenda", color = VerdeAzulado) {
                        navController.navigate("nueva_cita")
                    }
                    BotonCategoria(icono = Icons.Default.Search, titulo = "Consultas", color = Color.Gray) {
                        // Acción futura
                    }
                    BotonCategoria(icono = Icons.Default.Person, titulo = "Directorio", color = Color.Gray) {
                        // Acción futura
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 4. BARRA DE BÚSQUEDA
            item {
                OutlinedTextField(
                    value = textoBusqueda,
                    onValueChange = { textoBusqueda = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar expediente o dueño...", color = Color.Gray) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Buscar", tint = Color.Gray) },
                    shape = RoundedCornerShape(16.dp),
                    singleLine = true,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        focusedIndicatorColor = VerdeAzulado,
                        unfocusedIndicatorColor = Color.Transparent
                    )
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // 5. TÍTULO DE LISTA DE MASCOTAS
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(text = "Pacientes Recientes", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuroTexto)
                    Text(text = "Ver historial", fontSize = 14.sp, color = Color.Gray)
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 6. LISTA DE MASCOTAS
            if (pacientesFiltrados.isEmpty()) {
                item {
                    Text(
                        text = if (listaPacientes.isEmpty()) "Aún no hay expedientes registrados." else "No se encontraron registros.",
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            } else {
                items(pacientesFiltrados) { paciente ->
                    TarjetaMascotaEstilo(
                        expediente = paciente,
                        onClick = { navController.navigate("detalle_expediente/${paciente.idExpediente}") }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }
}

@Composable
fun BotonCategoria(icono: androidx.compose.ui.graphics.vector.ImageVector, titulo: String, color: Color, onClick: () -> Unit) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Card(
            onClick = onClick,
            modifier = Modifier.size(70.dp),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = if (color == VerdeAzulado) FondoVerdeClaro else Color.White
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
        ) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Icon(imageVector = icono, contentDescription = titulo, tint = color, modifier = Modifier.size(32.dp))
            }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Text(text = titulo, fontSize = 12.sp, color = Color.Gray, fontWeight = FontWeight.Medium)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetaMascotaEstilo(expediente: Expediente, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = FondoVerdeClaro),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(VerdeAzulado.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                if (expediente.fotoUri != null) {
                    AsyncImage(
                        model = expediente.fotoUri,
                        contentDescription = "Foto",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    val emoji = when (expediente.especie) {
                        Especie.PERRO -> "🐶"
                        Especie.GATO -> "🐱"
                        Especie.CONEJO -> "🐰"
                    }
                    Text(text = emoji, fontSize = 32.sp)
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(text = expediente.nombreAnimal, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = AzulOscuroTexto)
                Text(text = "Raza: ${expediente.raza}", fontSize = 12.sp, color = Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Person, contentDescription = null, modifier = Modifier.size(12.dp), tint = Color.Gray)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(text = expediente.nombreDueno, fontSize = 12.sp, color = Color.Gray)
                }
            }

            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(VerdeAzulado),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Ver detalles", tint = Color.White)
            }
        }
    }
}

@Composable
fun BarraNavegacionInferiorImagen() {
    NavigationBar(
        containerColor = Color.White,
        tonalElevation = 8.dp,
        modifier = Modifier.height(64.dp)
    ) {
        NavigationBarItem(
            icon = { Icon(Icons.Default.Home, contentDescription = "Inicio") },
            selected = true,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(selectedIconColor = VerdeAzulado, indicatorColor = Color.Transparent)
        )
        NavigationBarItem(
            icon = { Icon(Icons.Outlined.Email, contentDescription = "Mensajes") },
            selected = false,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.LightGray)
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Inventario") },
            selected = false,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.LightGray)
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Notifications, contentDescription = "Notificaciones") },
            selected = false,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.LightGray)
        )
        NavigationBarItem(
            icon = { Icon(Icons.Default.Person, contentDescription = "Perfil") },
            selected = false,
            onClick = { },
            colors = NavigationBarItemDefaults.colors(unselectedIconColor = Color.LightGray)
        )
    }
}
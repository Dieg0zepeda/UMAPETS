package com.example.umapets.views

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetalleExpedienteScreen(navController: NavController, idExpediente: String?) {
    // Buscamos al paciente y sus citas
    val paciente = com.example.umapets.controllers.VeterinariaController.listaExpedientes.find { it.idExpediente == idExpediente }
    val historialCitas = com.example.umapets.controllers.VeterinariaController.listaCitas.filter { it.idExpediente == idExpediente }
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalle del Paciente", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text("⬅", fontSize = 20.sp)
                    }
                }
            )
        }
    ) { paddingValues ->
        // AQUÍ EMPIEZA EL IF QUE TE ESTABA DANDO PROBLEMAS
        if (paciente != null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(paddingValues)
                    .padding(16.dp)
            ) {
                // 1. TARJETA PRINCIPAL DEL PACIENTE
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {

                        // FOTO CENTRADA (Si existe)
                        if (paciente.fotoUri != null) {
                            Box(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                AsyncImage(
                                    model = paciente.fotoUri,
                                    contentDescription = "Foto de ${paciente.nombreAnimal}",
                                    modifier = Modifier
                                        .size(150.dp)
                                        .clip(RoundedCornerShape(16.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                        }

                        // DATOS DE TEXTO
                        Text(text = "Nombre: ${paciente.nombreAnimal}", fontSize = 22.sp, fontWeight = FontWeight.Bold)
                        Text(text = "Especie: ${paciente.especie.name}", fontSize = 18.sp)
                        Text(text = "Raza: ${paciente.raza}", fontSize = 18.sp)
                        Divider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(text = "Dueño: ${paciente.nombreDueno}", fontSize = 18.sp, fontWeight = FontWeight.Medium)
                        Text(text = "Teléfono: ${paciente.telefono}", fontSize = 18.sp)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // 2. BOTÓN DE LLAMADA
                Button(
                    onClick = {
                        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${paciente.telefono}"))
                        context.startActivity(intent)
                    },
                    modifier = Modifier.fillMaxWidth().height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(" Llamar al Dueño", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. HISTORIAL DE CITAS
                Text("Historial de Citas", fontSize = 20.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.fillMaxSize()) {
                    if (historialCitas.isEmpty()) {
                        item {
                            Text("No hay citas registradas para este paciente.", color = Color.Gray)
                        }
                    } else {
                        items(historialCitas) { cita ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFF1F5F9))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text("Servicio: ${cita.servicio.name}", fontWeight = FontWeight.Bold)
                                    Text("Fecha: ${cita.fecha} a las ${cita.hora}")
                                }
                            }
                        }
                    }
                }
            } // Fin del Column principal del If
        } else { // AQUÍ ESTÁ EL ELSE CORRECTAMENTE CONECTADO
            Text("Error: Paciente no encontrado", modifier = Modifier.padding(paddingValues))
        }
    }
}
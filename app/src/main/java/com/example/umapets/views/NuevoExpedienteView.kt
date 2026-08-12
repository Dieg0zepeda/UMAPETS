package com.example.umapets.views

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.umapets.models.Especie
import com.example.umapets.models.Expediente
import kotlinx.coroutines.launch
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevoExpedienteScreen(navController: NavController) {
    // 1. Variables de estado del formulario
    var nombreMascota by remember { mutableStateOf("") }
    var raza by remember { mutableStateOf("") }
    var expandirMenuRaza by remember { mutableStateOf(false) }
    var nombreDueno by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var especieSeleccionada by remember { mutableStateOf(Especie.PERRO) }

    // --- NUEVAS VARIABLES PARA LA FOTO ---
    var fotoUri by remember { mutableStateOf<String?>(null) }
    val context = LocalContext.current

    // Este es el "lanzador" que abre la galería de tu teléfono
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            // Este permiso especial evita que la foto se borre al cerrar la app
            context.contentResolver.takePersistableUriPermission(it, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            fotoUri = it.toString()
        }
    }
    // --------------------------------------

    // Variables para el mensaje flotante (Snackbar)
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Nuevo Paciente", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text("⬅", fontSize = 20.sp)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {

            // --- BOTÓN PARA AGREGAR FOTO (AQUÍ ESTÁ UBICADO) ---
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray.copy(alpha = 0.5f))
                        .clickable { photoPickerLauncher.launch(arrayOf("image/*")) }, // Abre la galería al tocar
                    contentAlignment = Alignment.Center
                ) {
                    if (fotoUri != null) {
                        AsyncImage(
                            model = fotoUri,
                            contentDescription = "Foto de la mascota",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text("📷", fontSize = 40.sp)
                    }
                }
            }
            // ----------------------------------------------------

            // SELECTOR DE ESPECIE
            Text("Especie", fontWeight = FontWeight.Bold)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Especie.entries.forEach { especie ->
                    FilterChip(
                        selected = especieSeleccionada == especie,
                        onClick = {
                            especieSeleccionada = especie
                            raza = ""
                        },
                        label = {
                            Text(
                                text = when (especie) {
                                    Especie.PERRO -> "🐶 Perro"
                                    Especie.GATO -> "🐱 Gato"
                                    Especie.CONEJO -> "🐰 Conejo"
                                }
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // NOMBRE MASCOTA
            OutlinedTextField(
                value = nombreMascota,
                onValueChange = { nombreMascota = it },
                label = { Text("Nombre de la mascota") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // MENÚ INTELIGENTE DE RAZAS
            val opcionesRaza = when (especieSeleccionada) {
                Especie.PERRO -> listOf("Mestizo", "Labrador", "Chihuahua", "Pug")
                Especie.GATO -> listOf("Mestizo", "Siamés", "Persa", "Angora")
                Especie.CONEJO -> listOf("Común", "Cabeza de León", "Rex", "Belier")
            }

            ExposedDropdownMenuBox(
                expanded = expandirMenuRaza,
                onExpandedChange = { expandirMenuRaza = it }
            ) {
                OutlinedTextField(
                    value = raza.ifEmpty { "Selecciona una raza..." },
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Raza") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirMenuRaza) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = expandirMenuRaza,
                    onDismissRequest = { expandirMenuRaza = false }
                ) {
                    opcionesRaza.forEach { opcion ->
                        DropdownMenuItem(
                            text = { Text(opcion) },
                            onClick = {
                                raza = opcion
                                expandirMenuRaza = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // NOMBRE DEL DUEÑO
            OutlinedTextField(
                value = nombreDueno,
                onValueChange = { nombreDueno = it },
                label = { Text("Nombre del dueño") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(8.dp))

            // TELÉFONO CON VALIDACIÓN DE 8 DÍGITOS
            OutlinedTextField(
                value = telefono,
                onValueChange = {
                    if (it.length <= 8 && it.all { char -> char.isDigit() }) {
                        telefono = it
                    }
                },
                label = { Text("Teléfono de contacto (8 dígitos)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )

            Spacer(modifier = Modifier.weight(1f))

            // BOTÓN DE GUARDAR
            Button(
                onClick = {
                    val camposVacios = nombreMascota.isBlank() || raza.isBlank() || nombreDueno.isBlank() || telefono.isBlank()
                    val telefonoInvalido = telefono.length < 8

                    if (camposVacios) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Error: No puedes dejar campos vacíos.")
                        }
                        return@Button
                    }

                    if (telefonoInvalido) {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Error: El teléfono debe tener exactamente 8 números.")
                        }
                        return@Button
                    }

                    val nuevoPaciente = Expediente(
                        idExpediente = UUID.randomUUID().toString(),
                        nombreAnimal = nombreMascota,
                        nombreDueno = nombreDueno,
                        raza = raza,
                        telefono = telefono,
                        especie = especieSeleccionada,
                        fotoUri = fotoUri // <--- LA FOTO SE GUARDA AQUÍ EN EL EXPEDIENTE
                    )

                    com.example.umapets.controllers.VeterinariaController.guardarExpediente(nuevoPaciente)

                    coroutineScope.launch {
                        snackbarHostState.showSnackbar("¡Expediente de $nombreMascota guardado con éxito!")
                        navController.popBackStack()
                    }
                },
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(" Guardar Expediente", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
package com.example.umapets.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.umapets.models.Especie
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
val CyanPrincipal = Color(0xFF2FA4C4)
val FondoGrisClaro = Color(0xFFF4F7FA)
val TextoOscuro = Color(0xFF2C3E50)
val TextoGris = Color(0xFF7F8C8D)


// --- ENUMS TEMPORALES (Si ya los tienes en Expediente.kt, borra estos de aquí) ---
enum class TipoServicio { CONSULTA, VACUNACION, BAÑO }
enum class OpcionBano { BASICO, CON_UÑAS, ESTETICO, MEDICADO }


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NuevaCitaScreen(navController: NavController) {
    val listaPacientes = com.example.umapets.controllers.VeterinariaController.listaExpedientes

    var pacienteSeleccionado by remember { mutableStateOf<com.example.umapets.models.Expediente?>(null) }
    var expandirDropdown by remember { mutableStateOf(false) }
    var fechaCita by remember { mutableStateOf("") }
    var horaCita by remember { mutableStateOf("") }

    var servicioSeleccionado by remember { mutableStateOf(TipoServicio.CONSULTA) }
    var banoSeleccionado by remember { mutableStateOf(OpcionBano.BASICO) }

    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    // --- NUEVAS VARIABLES PARA CALENDARIO Y RELOJ ---
    var mostrarDatePicker by remember { mutableStateOf(false) }
    var mostrarTimePicker by remember { mutableStateOf(false) }

    // Configuramos el calendario para que solo acepte fechas a partir de mañana
    val hoyMillis = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                return utcTimeMillis > hoyMillis // Solo fechas mayores a hoy
            }
        }
    )

    // Configuramos el reloj interactivo
    val timePickerState = rememberTimePickerState(
        initialHour = 8,
        initialMinute = 0,
        is24Hour = false
    )

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Agendar Nueva Cita", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Text("⬅", fontSize = 20.sp)
                    }
                }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Seleccionar Paciente", fontWeight = FontWeight.Bold, color = AzulOscuroTexto)
                ExposedDropdownMenuBox(
                    expanded = expandirDropdown,
                    onExpandedChange = { expandirDropdown = it }
                ) {
                    OutlinedTextField(
                        value = pacienteSeleccionado?.nombreAnimal ?: "Toca para elegir un paciente",
                        onValueChange = {},
                        readOnly = true,
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandirDropdown) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor()
                    )
                    ExposedDropdownMenu(
                        expanded = expandirDropdown,
                        onDismissRequest = { expandirDropdown = false }
                    ) {
                        if (listaPacientes.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No hay pacientes registrados") },
                                onClick = { expandirDropdown = false }
                            )
                        } else {
                            listaPacientes.forEach { paciente ->
                                DropdownMenuItem(
                                    text = { Text("${paciente.nombreAnimal} (${paciente.especie.name})") },
                                    onClick = {
                                        pacienteSeleccionado = paciente
                                        expandirDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }
            }

            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // CAMPO DE FECHA CON CALENDARIO
                    OutlinedTextField(
                        value = fechaCita.ifEmpty { "DD/MM/AAAA" },
                        onValueChange = {},
                        label = { Text("Fecha") },
                        readOnly = true,
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            IconButton(onClick = { mostrarDatePicker = true }) {
                                Text("")
                            }
                        }
                    )

                    // CAMPO DE HORA CON RELOJ
                    OutlinedTextField(
                        value = horaCita.ifEmpty { "00:00" },
                        onValueChange = {},
                        label = { Text("Hora") },
                        readOnly = true,
                        modifier = Modifier.weight(1f),
                        trailingIcon = {
                            IconButton(onClick = { mostrarTimePicker = true }) {
                                Text("")
                            }
                        }
                    )
                }
            }

            item {
                Text("Tipo de Servicio", fontWeight = FontWeight.Bold, color = AzulOscuroTexto)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TipoServicio.entries.forEach { servicio ->
                        FilterChip(
                            selected = servicioSeleccionado == servicio,
                            onClick = { servicioSeleccionado = servicio },
                            label = { Text(servicio.name) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = VerdeAzulado.copy(alpha = 0.2f),
                                selectedLabelColor = VerdeAzulado
                            )
                        )
                    }
                }
            }

            item {
                val mostrarOpcionesBano = pacienteSeleccionado?.especie == Especie.PERRO && servicioSeleccionado == TipoServicio.BAÑO

                AnimatedVisibility(
                    visible = mostrarOpcionesBano,
                    enter = expandVertically(animationSpec = tween(400)),
                    exit = shrinkVertically(animationSpec = tween(400))
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
                        Text("Opciones de Baño (Solo Perros)", fontWeight = FontWeight.Bold, color = VerdeAzulado)
                        Spacer(modifier = Modifier.height(8.dp))

                        OpcionBano.entries.forEach { opcion ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { banoSeleccionado = opcion }
                                    .padding(vertical = 8.dp)
                            ) {
                                RadioButton(
                                    selected = banoSeleccionado == opcion,
                                    onClick = { banoSeleccionado = opcion },
                                    colors = RadioButtonDefaults.colors(selectedColor = VerdeAzulado)
                                )
                                Text(
                                    text = opcion.name.replace("_", " "),
                                    modifier = Modifier.padding(start = 8.dp, top = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        if (pacienteSeleccionado == null || fechaCita.isBlank() || horaCita.isBlank()) {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Error: Selecciona un paciente, fecha y hora.")
                            }
                            return@Button
                        }
                        // --- ¡AQUÍ VA LO ÚLTIMO! (Guardamos la cita en el controlador) ---
                        val nuevaCita = com.example.umapets.controllers.Cita(
                            idExpediente = pacienteSeleccionado!!.idExpediente,
                            fecha = fechaCita,
                            hora = horaCita,
                            servicio = servicioSeleccionado
                        )
                        com.example.umapets.controllers.VeterinariaController.agendarCita(nuevaCita)
                        //

                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("¡Cita agendada con éxito para ${pacienteSeleccionado!!.nombreAnimal}!")
                            navController.popBackStack()
                        }
                    },
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = VerdeAzulado)
                ) {
                    Text(" Confirmar Cita", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = BlancoFondo)
                }
            }
        }
    }

    // --- DIÁLOGOS DE CALENDARIO Y RELOJ (Flotan por encima de la pantalla) ---

    if (mostrarDatePicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Ajustamos la zona horaria para que no ponga un día antes
                        val calendar = Calendar.getInstance()
                        calendar.timeInMillis = millis
                        calendar.add(Calendar.MILLISECOND, TimeZone.getDefault().getOffset(millis))

                        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
                        fechaCita = sdf.format(calendar.time)
                    }
                    mostrarDatePicker = false
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDatePicker = false }) { Text("Cancelar") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (mostrarTimePicker) {
        AlertDialog(
            onDismissRequest = { mostrarTimePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val hora = timePickerState.hour
                    val min = timePickerState.minute

                    // REGLA DE NEGOCIO: Solo de 8:00 AM a 5:00 PM (17:00)
                    if (hora in 8..16 || (hora == 17 && min == 0)) {
                        val isAm = hora < 12
                        val amPm = if (isAm) "AM" else "PM"
                        val hora12 = if (hora % 12 == 0) 12 else hora % 12
                        val minStr = min.toString().padStart(2, '0')

                        horaCita = "$hora12:$minStr $amPm"
                        mostrarTimePicker = false
                    } else {
                        coroutineScope.launch {
                            snackbarHostState.showSnackbar("Error: El horario es solo de 8:00 AM a 5:00 PM.")
                        }
                    }
                }) { Text("Aceptar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarTimePicker = false }) { Text("Cancelar") }
            },
            text = {
                // El componente visual del reloj
                TimePicker(state = timePickerState)
            }
        )
    }
}
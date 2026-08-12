package com.example.umapets.controllers

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.mutableStateListOf
import com.example.umapets.models.Expediente
import com.example.umapets.views.TipoServicio // Importamos el enum que creaste
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.UUID

// 1. CREAMOS EL MODELO DE LA CITA AQUÍ MISMO (o en tu carpeta models)
data class Cita(
    val idCita: String = UUID.randomUUID().toString(),
    val idExpediente: String, // Para saber de qué animalito es
    val fecha: String,
    val hora: String,
    val servicio: TipoServicio
)

object VeterinariaController {
    val listaExpedientes = mutableStateListOf<Expediente>()

    // 2. AGREGAMOS LA LISTA DE CITAS
    val listaCitas = mutableStateListOf<Cita>()

    private var prefs: SharedPreferences? = null
    private val gson = Gson()

    fun inicializar(context: Context) {
        prefs = context.getSharedPreferences("UmaPetsDB", Context.MODE_PRIVATE)
        cargarDatos()
    }

    fun guardarExpediente(paciente: Expediente) {
        listaExpedientes.add(paciente)
        val json = gson.toJson(listaExpedientes.toList())
        prefs?.edit()?.putString("expedientes_guardados", json)?.apply()
    }

    // 3. FUNCIÓN PARA AGENDAR LA CITA
    fun agendarCita(nuevaCita: Cita) {
        listaCitas.add(nuevaCita)
    }

    private fun cargarDatos() {
        val json = prefs?.getString("expedientes_guardados", null)
        if (!json.isNullOrEmpty()) {
            val tipoLista = object : TypeToken<List<Expediente>>() {}.type
            val guardados: List<Expediente> = gson.fromJson(json, tipoLista)
            listaExpedientes.clear()
            listaExpedientes.addAll(guardados)
        }
    }
}
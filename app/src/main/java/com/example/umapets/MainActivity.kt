package com.example.umapets // Asegúrate de que sea tu paquete

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import com.example.umapets.views.DashboardScreen // ¡Importante importar tu vista!
import com.example.umapets.views.NavegacionUmaPets

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // ESTA LÍNEA ES OBLIGATORIA PARA DESPERTAR LA MEMORIA
        com.example.umapets.controllers.VeterinariaController.inicializar(this)

        setContent {
            // Tu código de navegación...
            NavegacionUmaPets()
        }
    }
}
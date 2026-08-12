package com.example.umapets.views

import android.R.attr.type
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

@Composable
fun NavegacionUmaPets() {
    // Este es el "GPS" de tu aplicación
    val navController = rememberNavController()

    // Aquí definimos las rutas y cuál es la pantalla de inicio
    NavHost(navController = navController, startDestination = "dashboard") {

        composable("dashboard") {
            DashboardScreen(navController)
        }

        composable("nuevo_expediente") {
            NuevoExpedienteScreen(navController)
        }

        composable("nueva_cita") {
            NuevaCitaScreen(navController)
        }
        composable(
            route = "detalle_expediente/{id}",
            arguments = listOf(navArgument("id") { type = NavType.StringType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")
            DetalleExpedienteScreen(navController, idExpediente = id)
        }
    }
}
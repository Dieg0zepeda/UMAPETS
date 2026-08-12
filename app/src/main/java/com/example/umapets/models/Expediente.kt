package com.example.umapets.models

// --- ENUMS PARA CONTROLAR LAS OPCIONES CERRADAS ---
enum class Especie { PERRO, GATO, CONEJO }

enum class TipoServicio { CONSULTA, VACUNA, DESPARASITACION, BANO }

enum class OpcionBano { NO_APLICA, BASICO, CON_UNAS, ESTETICO, MEDICADO }

// --- 1. MODELO EXPEDIENTE ---
data class Expediente(
    val idExpediente: String, // Identificador único para buscarlo
    val nombreAnimal: String,
    val nombreDueno: String,
    val raza: String,
    val telefono: String,
    val especie: Especie,
    val fotoUri: String? = null
)

// --- 2. MODELO CITA ---
data class Cita(
    val idCita: String,
    val paciente: Expediente,
    val servicio: TipoServicio,
    // Regla de negocio del documento: Solo importa si es PERRO y BANO
    val tipoBano: OpcionBano = OpcionBano.NO_APLICA,
    val fechaHora: Long // Timestamp para el calendario
)

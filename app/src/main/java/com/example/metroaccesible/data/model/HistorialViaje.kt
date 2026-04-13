package com.example.metroaccesible.data.model

data class HistorialViaje(
    val id: String = "",
    val uid: String = "",
    val origen: String = "",
    val destino: String = "",
    val apoyos: String = "",
    val observaciones: String = "",
    val origenLat: Double = 0.0,
    val origenLng: Double = 0.0,
    val destinoLat: Double = 0.0,
    val destinoLng: Double = 0.0,
    val estado: String = "en_progreso",
    val fecha: Long = System.currentTimeMillis()
)
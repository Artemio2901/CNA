package com.example.cna.domain


data class Tarea(
    val id: Int? = null,
    val title: String = "",
    val content: String = "",
    val imageUris: List<String> = emptyList(),
    val AudioUris: List<String> = emptyList(),
    val videosUris: List<String> = emptyList(),
    val dateTimeMillis: Long? = null, // Mantener para compatibilidad
    val alarms: List<Alarm> = emptyList(), // Nueva lista de alarmas
    val isCompleted: Boolean = false
)
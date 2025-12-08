package com.example.cna.ui.Screen

import com.example.cna.domain.Alarm

data class TareaState (
    val id: Int? = null,
    val title: String = "",
    val content: String = "",
    val imageUris: List<String> = emptyList(),
    val AudioUris: List<String> = emptyList(),
    val videosUris: List<String> = emptyList(),
    val dateTimeMillis: Long? =  null,
    val alarms: List<Alarm> = emptyList(), // Nueva lista de alarmas
    val isCompleted: Boolean = false
)
package com.example.cna.datos

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.cna.domain.Alarm

@Entity(tableName = "tasks")
data class TareaEntity(
    @PrimaryKey(autoGenerate = true) val id: Int? = 0,
    val title: String,
    val content: String,
    val imageUris: List<String> = emptyList(),
    val AudioUris: List<String> = emptyList(),
    val videosUris: List<String> = emptyList(),
    val dateTimeMillis: Long?,
    val alarms: List<Alarm> = emptyList(), // Nueva lista de alarmas
    val isCompleted: Boolean = false
)


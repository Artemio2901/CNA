package com.example.cna.ui.Screen

import com.example.cna.domain.Alarm

sealed interface TareaEvent {
    data class TitleChange(val value: String): TareaEvent
    data class ContentChange(val value: String): TareaEvent
    data class AddImage(val uri: String) : TareaEvent
    data class AddAudio(val uri: String): TareaEvent
    data class AddVideo(val uri: String): TareaEvent
    data class RemoveImage(val uri: String) : TareaEvent
    data class RemoveAudio(val uri: String): TareaEvent
    data class RemoveVideo(val uri: String): TareaEvent
    data class DateChange(val dateTimeMillis: Long?) : TareaEvent // Evento para cambiar la fecha
    data class CompleteStatusChange(val isComplete: Boolean) : TareaEvent // Evento para cambiar el estado de completado
    data class AddAlarm(val alarm: Alarm) : TareaEvent // Evento para agregar alarma
    data class RemoveAlarm(val alarmId: String) : TareaEvent // Evento para eliminar alarma
    object Save : TareaEvent
    object NavigateBack : TareaEvent
    object DeleteTask : TareaEvent
    object SaveTaskAndNavigateBack : TareaEvent
}
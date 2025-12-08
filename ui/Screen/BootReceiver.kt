package com.example.cna.ui.Screen

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.room.Room
import com.example.cna.datos.di.NoteDatabase
import com.example.cna.datos.mapper.asExternalModel
import com.example.cna.util.AlarmSchedulerHelper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch


class BootReceiver : BroadcastReceiver() {
    
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == Intent.ACTION_BOOT_COMPLETED) {
            Log.d("BootReceiver", "Dispositivo reiniciado. Reprogramando alarmas...")
            
            // Usar PendingResult para operaciones asíncronas
            val pendingResult = goAsync()
            
            CoroutineScope(Dispatchers.IO).launch {
                try {
                    // Obtener la base de datos
                    val database = Room.databaseBuilder(
                        context.applicationContext,
                        NoteDatabase::class.java,
                        NoteDatabase.name
                    ).build()
                    
                    val tareaDao = database.taskDao
                    
                    // Obtener todas las tareas
                    val tareas = tareaDao.getAllTasksSync()
                    
                    Log.d("BootReceiver", "Encontradas ${tareas.size} tareas")
                    
                    // Reprogramar alarmas para cada tarea
                    tareas.forEach { tareaEntity ->
                        val tarea = tareaEntity.asExternalModel()
                        
                        if (tarea.alarms.isNotEmpty()) {
                            Log.d("BootReceiver", "Reprogramando ${tarea.alarms.size} alarmas para: ${tarea.title}")
                            
                            AlarmSchedulerHelper.scheduleAllAlarms(
                                context = context.applicationContext,
                                alarms = tarea.alarms,
                                taskTitle = tarea.title,
                                taskId = tarea.id ?: -1
                            )
                        }
                    }
                    
                    Log.d("BootReceiver", "Reprogramación de alarmas completada")
                    
                } catch (e: Exception) {
                    Log.e("BootReceiver", "Error al reprogramar alarmas", e)
                } finally {
                    // Finalizar el PendingResult
                    pendingResult.finish()
                }
            }
        }
    }
}

package com.example.cna.util

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.example.cna.domain.Alarm
import com.example.cna.ui.Screen.NotificationReceiver

object AlarmSchedulerHelper {
    

    fun scheduleAlarm(
        context: Context,
        alarm: Alarm,
        taskTitle: String,
        taskId: Int
    ) {
        try {
            Log.d("AlarmScheduler", "Programando alarma: ${alarm.title} para tarea: $taskTitle")
            
            val intent = Intent(context, NotificationReceiver::class.java).apply {
                putExtra("taskTitle", "$taskTitle - ${alarm.title}")
                putExtra("taskId", taskId)
            }

            val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            } else {
                PendingIntent.FLAG_UPDATE_CURRENT
            }

            // Usar un requestCode único basado en taskId y el hashCode del ID de la alarma
            val requestCode = (taskId * 10000 + alarm.id.hashCode())
            
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                pendingIntentFlags
            )

            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            
            // Solo programar si la alarma es en el futuro
            if (alarm.dateTimeMillis > System.currentTimeMillis()) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    if (alarmManager.canScheduleExactAlarms()) {
                        alarmManager.setExactAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            alarm.dateTimeMillis,
                            pendingIntent
                        )
                        Log.d("AlarmScheduler", "Alarma programada exitosamente con setExactAndAllowWhileIdle")
                    } else {
                        Log.e("AlarmScheduler", "No se puede programar alarmas exactas. Usando alarma inexacta.")
                        alarmManager.setAndAllowWhileIdle(
                            AlarmManager.RTC_WAKEUP,
                            alarm.dateTimeMillis,
                            pendingIntent
                        )
                    }
                } else {
                    alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        alarm.dateTimeMillis,
                        pendingIntent
                    )
                    Log.d("AlarmScheduler", "Alarma programada exitosamente (API < 31)")
                }
            } else {
                Log.d("AlarmScheduler", "Alarma en el pasado, no se programa: ${alarm.title}")
            }

        } catch (e: Exception) {
            Log.e("AlarmScheduler", "Error al programar alarma", e)
        }
    }
    
    /**
     * Programa todas las alarmas de una tarea
     * @param context Contexto de la aplicación
     * @param alarms Lista de alarmas
     * @param taskTitle Título de la tarea
     * @param taskId ID de la tarea
     */
    fun scheduleAllAlarms(
        context: Context,
        alarms: List<Alarm>,
        taskTitle: String,
        taskId: Int
    ) {
        Log.d("AlarmScheduler", "Programando ${alarms.size} alarmas para tarea: $taskTitle")
        alarms.forEach { alarm ->
            scheduleAlarm(context, alarm, taskTitle, taskId)
        }
    }
}

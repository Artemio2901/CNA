package com.example.cna.ui.Screen

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Intent
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import android.content.Context
import com.example.cna.MainActivity


class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        Log.d("NotificationReceiver", "onReceive llamado!")
        
        val taskTitle = intent.getStringExtra("taskTitle") ?: "Tarea pendiente"
        val taskId = intent.getIntExtra("taskId", -1)
        
        Log.d("NotificationReceiver", "TaskId: $taskId")
        Log.d("NotificationReceiver", "TaskTitle: $taskTitle")
        
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val channelId = "task_notification_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                "Notificaciones de Tareas",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Canal para notificaciones de tareas"
            }
            notificationManager.createNotificationChannel(channel)
            Log.d("NotificationReceiver", "Canal de notificación creado")
        }


        // Crear intent para abrir la MainActivity con la tarea específica
        val openTaskIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("taskId", taskId)
        }

        val pendingIntentFlags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            taskId, // Usar taskId como requestCode para que cada notificación sea única
            openTaskIntent,
            pendingIntentFlags
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Recordatorio de Tarea")
            .setContentText(taskTitle)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true) // La notificación se cierra al tocarla
            .build()

        notificationManager.notify(taskId, notification) // Usar taskId como notification ID
        Log.d("NotificationReceiver", "Notificación mostrada con ID: $taskId")
    }
}
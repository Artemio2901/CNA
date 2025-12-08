package com.example.cna.componentes

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.cna.domain.Alarm
import java.util.Calendar

@Composable
fun AlarmPicker(
    onAlarmSelected: (Alarm) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val calendar = Calendar.getInstance()
    
    var alarmTitle by remember { mutableStateOf("") }
    var selectedDateTime by remember { mutableStateOf<Long?>(null) }
    var dateTimeText by remember { mutableStateOf("") }
    
    Column(modifier = modifier) {
        OutlinedTextField(
            value = alarmTitle,
            onValueChange = { alarmTitle = it },
            label = { Text("Título de la alarma") },
            modifier = Modifier.fillMaxWidth()
        )
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
            onClick = {
                DatePickerDialog(
                    context,
                    { _, year, month, dayOfMonth ->
                        calendar.set(year, month, dayOfMonth)
                        
                        TimePickerDialog(
                            context,
                            { _, hourOfDay, minute ->
                                calendar.set(Calendar.HOUR_OF_DAY, hourOfDay)
                                calendar.set(Calendar.MINUTE, minute)
                                calendar.set(Calendar.SECOND, 0)
                                
                                selectedDateTime = calendar.timeInMillis
                                dateTimeText = "$dayOfMonth/${month + 1}/$year $hourOfDay:${String.format("%02d", minute)}"
                            },
                            calendar.get(Calendar.HOUR_OF_DAY),
                            calendar.get(Calendar.MINUTE),
                            true
                        ).show()
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Seleccionar Fecha y Hora")
        }
        
        if (dateTimeText.isNotEmpty()) {
            Text(text = "Fecha y hora: $dateTimeText")
        }
        
        Spacer(modifier = Modifier.height(8.dp))
        
        Button(
            onClick = {
                if (alarmTitle.isNotEmpty() && selectedDateTime != null) {
                    val alarm = Alarm(
                        title = alarmTitle,
                        dateTimeMillis = selectedDateTime!!,
                        isActive = true
                    )
                    onAlarmSelected(alarm)
                    // Limpiar campos
                    alarmTitle = ""
                    selectedDateTime = null
                    dateTimeText = ""
                }
            },
            enabled = alarmTitle.isNotEmpty() && selectedDateTime != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Agregar Alarma")
        }
    }
}

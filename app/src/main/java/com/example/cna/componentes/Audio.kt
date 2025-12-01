package com.example.cna.componentes

import android.Manifest
import android.content.pm.PackageManager
import android.media.MediaRecorder
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.File

@Composable
fun AudioRecorderButton(onAudiosCaptured: (List<Uri>) -> Unit) {
    val context = LocalContext.current
    val audioUris = remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isRecording by remember { mutableStateOf(false) }
    var hasPermission by remember { mutableStateOf(false) }
    var mediaRecorder: MediaRecorder? by remember { mutableStateOf(null) }
    var currentFile: File? by remember { mutableStateOf(null) }

    // Iniciar grabación
    fun startRecording() {
        try {
            val audioFile = File(
                context.externalCacheDir,
                "audio_${System.currentTimeMillis()}.3gp"
            )
            currentFile = audioFile

            mediaRecorder = MediaRecorder().apply {
                setAudioSource(MediaRecorder.AudioSource.MIC)
                setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
                setOutputFile(audioFile.absolutePath)
                setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
                prepare()
                start()
            }
            isRecording = true
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Error al iniciar grabación", e)
        }
    }

    // Detener grabación
    fun stopRecording() {
        try {
            mediaRecorder?.apply {
                stop()
                release()
            }
            mediaRecorder = null
            isRecording = false

            currentFile?.let { file ->
                val uri = Uri.fromFile(file)
                audioUris.value = audioUris.value + uri   // acumula varios audios
                onAudiosCaptured(audioUris.value)
            }
        } catch (e: Exception) {
            Log.e("AudioRecorder", "Error al detener grabación", e)
        }
    }

    // Permisos
    val requestPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasPermission = isGranted
        if (isGranted && !isRecording) {
            startRecording()
        } else if (!isGranted) {
            Toast.makeText(context, "Permiso para grabar audio denegado", Toast.LENGTH_LONG).show()
        }
    }

    // UI
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        IconButton(onClick = {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO)
                == PackageManager.PERMISSION_GRANTED
            ) {
                hasPermission = true
                if (isRecording) stopRecording() else startRecording()
            } else {
                requestPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
        }) {
            Icon(
                imageVector = if (isRecording) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = if (isRecording) "Detener grabación" else "Iniciar grabación",
                tint = if (isRecording) Color.Red else Color.Black
            )
        }

        DisposableEffect(Unit) {
            onDispose {
                mediaRecorder?.release()
            }
        }
    }
}

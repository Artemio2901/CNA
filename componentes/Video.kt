package com.example.cna.componentes

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import java.io.File

@Composable
fun VideoCaptureButton(onVideoCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    val allPermissionsGranted = listOf(Manifest.permission.CAMERA).all { permission ->
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    // Usar estado mutable para generar un nuevo URI cada vez
    var tempVideoUri by remember { mutableStateOf<Uri?>(null) }

    val openVideoRecorder = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        if (success && tempVideoUri != null) {
            onVideoCaptured(tempVideoUri!!)
        }
    }

    val requestPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsResult ->
        if (!permissionsResult.all { it.value }) {
            Toast.makeText(context, "Se necesitan permisos para grabar video", Toast.LENGTH_LONG).show()
        }
    }

    if (allPermissionsGranted) {
        Button(onClick = {
            // Generar un nuevo archivo único cada vez que se presiona el botón
            try {
                val videoFile = File.createTempFile(
                    "VID_${System.currentTimeMillis()}_",
                    ".mp4",
                    context.cacheDir
                )
                tempVideoUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    videoFile
                )
                tempVideoUri?.let { openVideoRecorder.launch(it) }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al crear archivo: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }) {
            Icon(Icons.Filled.Videocam, contentDescription = "Abrir cámara para video")
        }
    } else {
        Button(onClick = { requestPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA)) }) {
            Icon(Icons.Filled.Videocam, contentDescription = "Solicitar permisos para video")
        }
    }
}

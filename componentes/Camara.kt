package com.example.cna.componentes

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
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
fun CameraButton(onImagesCaptured: (Uri) -> Unit) {
    val context = LocalContext.current
    val allPermissionsGranted = listOf(Manifest.permission.CAMERA).all { permission ->
        ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED
    }

    // Usar estado mutable para generar un nuevo URI cada vez
    var tempFileUri by remember { mutableStateOf<Uri?>(null) }

    val openCamera = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempFileUri != null) {
            onImagesCaptured(tempFileUri!!)
        }
    }

    val requestPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissionsResult ->
        if (!permissionsResult.all { it.value }) {
            Toast.makeText(context, "Se necesitan permisos para usar la cámara", Toast.LENGTH_LONG).show()
        }
    }

    if (allPermissionsGranted) {
        Button(onClick = {
            // Generar un nuevo archivo único cada vez que se presiona el botón
            try {
                val imageFile = File.createTempFile(
                    "IMG_${System.currentTimeMillis()}_",
                    ".jpg",
                    context.cacheDir
                )
                tempFileUri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    imageFile
                )
                tempFileUri?.let { openCamera.launch(it) }
            } catch (e: Exception) {
                Toast.makeText(context, "Error al crear archivo: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }) {
            Icon(Icons.Filled.CameraAlt, contentDescription = "Abrir cámara")
        }
    } else {
        Button(onClick = { requestPermissionsLauncher.launch(arrayOf(Manifest.permission.CAMERA)) }) {
            Icon(Icons.Filled.CameraAlt, contentDescription = "Solicitar permisos")
        }
    }
}





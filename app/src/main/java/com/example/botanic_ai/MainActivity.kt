package com.example.botanic_ai

import android.content.Context
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.FileProvider
import com.example.botanic_ai.ui.theme.BotanicAITheme
import kotlinx.coroutines.launch
import java.io.File

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            BotanicAITheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    BotanicAiScreenContainer(
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
private fun BotanicAiScreenContainer(modifier: Modifier = Modifier) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val scope = rememberCoroutineScope()

    var pendingPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var capturedUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var isLoadingAi by remember { mutableStateOf(false) }
    var aiResponse by remember { mutableStateOf<PlantAiResponse?>(null) }

    fun analizarImagen(uri: Uri) {
        capturedUri = uri
        isLoadingAi = true
        aiResponse = null

        scope.launch {
            val result = PlantApiClient.analyzePlant(context, uri)
            isLoadingAi = false
            aiResponse = result.fold(
                onSuccess = { it },
                onFailure = { err ->
                    PlantAiResponse(
                        plantName = "Error al analizar",
                        scientificName = "",
                        characteristics = err.message ?: "No se pudo consultar el backend.",
                        benefits = "Revisa que Main esté corriendo en 8080 y que el emulador use 10.0.2.2."
                    )
                }
            )
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        val uri = pendingPhotoUri
        if (success && uri != null) {
            analizarImagen(uri)
        } else {
            isLoadingAi = false
            aiResponse = PlantAiResponse(
                plantName = "No se guardó la foto",
                scientificName = "",
                characteristics = "La cámara devolvió cancelado o no pudo escribir en el archivo.",
                benefits = "Intenta con el ícono de galería para probar el backend."
            )
        }
    }

    CameraCaptureScreen(
        onTakePhotoClick = {
            val uri = createTempImageUri(context)
            pendingPhotoUri = uri
            takePictureLauncher.launch(uri)
        },
        onGalleryImageSelected = { uri ->
            // Aquí llega la Uri cuando eliges una foto en el botón de galería
            analizarImagen(uri)
        },
        capturedOrSelectedUri = capturedUri,
        isLoadingAi = isLoadingAi,
        aiResponse = aiResponse,
        onResetConsulta = {
            pendingPhotoUri = null
            capturedUri = null
            isLoadingAi = false
            aiResponse = null
        },
        modifier = modifier
    )
}

private fun createTempImageUri(context: Context): Uri {
    val file = File.createTempFile("plant_", ".jpg", context.cacheDir)
    return FileProvider.getUriForFile(
        context,
        "${context.packageName}.fileprovider",
        file
    )
}
package com.example.botanic_ai

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL

object PlantApiClient {

    private const val ENDPOINT_URL = "https://botanic-ai-backend-j38l.onrender.com/api/plant/analyze"

    suspend fun analyzePlant(context: Context, imageUri: Uri): Result<PlantAiResponse> =
        withContext(Dispatchers.IO) {
            try {
                val resolver = context.contentResolver
                val mimeType = resolver.getType(imageUri) ?: "image/jpeg"
                val imageBytes = resolver.openInputStream(imageUri)?.use { it.readBytes() }
                    ?: return@withContext Result.failure(IllegalStateException("No se pudo leer la imagen"))

                val connection = (URL(ENDPOINT_URL).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    doOutput = true
                    connectTimeout = 15_000
                    readTimeout = 45_000
                    setRequestProperty("Content-Type", mimeType)
                }

                connection.outputStream.use { os: OutputStream ->
                    os.write(imageBytes)
                    os.flush()
                }

                val code = connection.responseCode
                val body = (if (code in 200..299) connection.inputStream else connection.errorStream)
                    ?.bufferedReader()
                    ?.use { it.readText() }
                    .orEmpty()

                connection.disconnect()

                if (code !in 200..299) {
                    return@withContext Result.failure(
                        IllegalStateException("Error del backend ($code): $body")
                    )
                }

                val json = JSONObject(body)
                val isPlant = json.optBoolean("plant", json.optBoolean("isPlant", true))
                val notes = json.optString("notes", "")

                val response = PlantAiResponse(
                    plantName = json.optString("plantName", "Planta no identificada"),
                    scientificName = json.optString("scientificName", "No disponible"),
                    characteristics = json.optString("characteristics", "Sin características."),
                    benefits = if (!isPlant && notes.isNotBlank()) {
                        notes
                    } else {
                        json.optString("benefits", "Sin beneficios registrados.")
                    }
                )

                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
}
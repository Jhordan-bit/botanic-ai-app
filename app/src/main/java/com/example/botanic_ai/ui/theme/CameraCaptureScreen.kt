package com.example.botanic_ai

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.botanic_ai.ui.theme.BotanicAITheme

private val LimeGreen = Color(0xFF32CD32)
private val PlantTitleGreen = Color(0xFF1F7A2E)
private val SoftLimeBg = Color(0xFFF3FBF3)
private val PreviewSurface = Color(0xFF181818)
private val CardHeadingColor = Color(0xFF111827)
private val CardBodyColor = Color(0xFF374151)
private val ScientificTextColor = Color(0xFF4B5563)

data class PlantAiResponse(
    val plantName: String,
    val scientificName: String,
    val characteristics: String,
    val benefits: String
)

@Composable
fun CameraCaptureScreen(
    onTakePhotoClick: () -> Unit,
    onGalleryImageSelected: (Uri) -> Unit,
    capturedOrSelectedUri: Uri? = null,
    isLoadingAi: Boolean = false,
    aiResponse: PlantAiResponse? = null,
    onResetConsulta: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val hasImage = capturedOrSelectedUri != null

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            onGalleryImageSelected(uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (hasImage) Arrangement.Top else Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .then(
                    if (hasImage) {
                        Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                    } else {
                        Modifier
                            .fillMaxWidth(0.88f)
                            .aspectRatio(3f / 4f)
                    }
                )
                .clip(RoundedCornerShape(20.dp))
                .background(PreviewSurface)
                .border(2.dp, LimeGreen, RoundedCornerShape(20.dp))
        ) {
            if (capturedOrSelectedUri != null) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(capturedOrSelectedUri)
                        .crossfade(true)
                        .build(),
                    contentDescription = "Foto de la planta",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = "Vista de cámara",
                    color = Color.LightGray,
                    fontSize = 15.sp,
                    fontFamily = FontFamily.SansSerif,
                    modifier = Modifier.align(Alignment.Center)
                )

                IconButton(
                    onClick = {
                        galleryLauncher.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                        )
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(14.dp)
                        .size(48.dp)
                        .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_gallery),
                        contentDescription = "Abrir galería",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        if (!hasImage) {
            Button(
                onClick = onTakePhotoClick,
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeGreen,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 28.dp, vertical = 14.dp)
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_camera),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "Tomar foto",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.SansSerif
                )
            }
        } else {
            AnimatedVisibility(
                visible = isLoadingAi || aiResponse != null,
                enter = fadeIn() + expandVertically()
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (isLoadingAi) {
                        Spacer(modifier = Modifier.height(12.dp))
                        CircularProgressIndicator(color = LimeGreen)
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = "Analizando planta con Botanic-AI...",
                            color = CardBodyColor,
                            fontSize = 14.sp,
                            fontFamily = FontFamily.SansSerif
                        )
                    } else if (aiResponse != null) {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = SoftLimeBg)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = aiResponse.plantName,
                                    color = PlantTitleGreen,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = FontFamily.SansSerif
                                )
                                Text(
                                    text = aiResponse.scientificName,
                                    color = ScientificTextColor,
                                    fontSize = 13.sp,
                                    fontFamily = FontFamily.SansSerif
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Text(
                                    text = "Características",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = CardHeadingColor
                                )
                                Text(
                                    text = aiResponse.characteristics,
                                    fontSize = 14.sp,
                                    color = CardBodyColor
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = "Beneficios",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = CardHeadingColor
                                )
                                Text(
                                    text = aiResponse.benefits,
                                    fontSize = 14.sp,
                                    color = CardBodyColor
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        OutlinedButton(
                            onClick = onResetConsulta,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "Nueva consulta",
                                color = PlantTitleGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun CameraCaptureWithResponsePreview() {
    BotanicAITheme {
        CameraCaptureScreen(
            onTakePhotoClick = {},
            onGalleryImageSelected = {},
            capturedOrSelectedUri = Uri.parse("content://media/external/images/media/1"),
            isLoadingAi = false,
            aiResponse = PlantAiResponse(
                plantName = "Sábila / Aloe Vera",
                scientificName = "Aloe barbadensis miller",
                characteristics = "Hojas carnosas con bordes ligeramente aserrados y gel transparente en su interior; prefiere luz indirecta brillante y riego moderado.",
                benefits = "Uso tradicional calmante para la piel, planta ornamental resistente y fácil de cuidar en interiores."
            ),
            onResetConsulta = {}
        )
    }
}
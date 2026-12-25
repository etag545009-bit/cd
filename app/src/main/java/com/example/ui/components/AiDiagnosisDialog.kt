package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ai.AiDiagnosisResult
import com.example.ui.theme.CropCardBorder
import com.example.ui.theme.CropGreenLight
import com.example.ui.theme.CropGreenPrimary
import com.example.ui.theme.CropSurface
import com.example.ui.theme.CropTextMuted
import com.example.ui.theme.CropTextPrimary
import com.example.ui.theme.CropTextSecondary

@Composable
fun AiDiagnosisDialog(
    isLoading: Boolean,
    diagnosisResult: AiDiagnosisResult?,
    errorMessage: String?,
    onApplyToForm: (AiDiagnosisResult) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CropSurface,
        shape = RoundedCornerShape(24.dp),
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.crop_doctor_official_logo),
                        contentDescription = "Crop Doctor",
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = "Crop Doctor AI",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = CropTextPrimary
                        )
                        Text(
                            text = "Gemini Plant Pathologist",
                            fontSize = 11.sp,
                            color = CropGreenPrimary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = CropTextMuted
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                if (isLoading) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator(
                            color = CropGreenPrimary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(48.dp)
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "Analyzing plant leaf pathology...",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CropTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Gemini AI is examining symptoms, color patterns, and lesions.",
                            fontSize = 12.sp,
                            color = CropTextSecondary
                        )
                    }
                } else if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color(0xFFFDE8E8),
                        border = BorderStroke(1.dp, Color(0xFFF87171)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(modifier = Modifier.padding(12.dp)) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = Color(0xFFDC2626)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = errorMessage,
                                fontSize = 13.sp,
                                color = Color(0xFF991B1B)
                            )
                        }
                    }
                } else if (diagnosisResult != null) {
                    val res = diagnosisResult

                    // Primary Assessment Card
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = CropGreenLight,
                        border = BorderStroke(1.dp, CropGreenPrimary.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = res.cropName,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = CropGreenPrimary
                                )

                                Surface(
                                    shape = CircleShape,
                                    color = Color.White
                                ) {
                                    Text(
                                        text = "${res.confidence} Confidence",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CropGreenPrimary,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = res.diseaseName,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color = CropTextPrimary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    // Symptoms
                    AiDetailBlock(
                        icon = Icons.Default.Warning,
                        title = "Observed Symptoms",
                        content = res.symptoms
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Treatment
                    AiDetailBlock(
                        icon = Icons.Default.Healing,
                        title = "Recommended Treatment",
                        content = res.treatment
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Experiment Notes
                    AiDetailBlock(
                        icon = Icons.Default.Science,
                        title = "Experiment Suggestion",
                        content = res.experimentNotes
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // Prevention
                    AiDetailBlock(
                        icon = Icons.Default.Shield,
                        title = "Prevention & Agronomy",
                        content = res.preventionTips
                    )
                }
            }
        },
        confirmButton = {
            if (diagnosisResult != null && !isLoading) {
                Button(
                    onClick = {
                        onApplyToForm(diagnosisResult)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("apply_diagnosis_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Apply to Form", fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = CropTextSecondary)
            }
        }
    )
}

@Composable
fun AiDetailBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    content: String
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = CropSurface,
        border = BorderStroke(1.dp, CropCardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CropGreenPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropTextPrimary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = content,
                fontSize = 13.sp,
                color = CropTextSecondary,
                lineHeight = 18.sp
            )
        }
    }
}

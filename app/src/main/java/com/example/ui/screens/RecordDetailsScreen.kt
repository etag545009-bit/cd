package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.entity.RecordEntity
import com.example.ui.CropDoctorViewModel
import com.example.ui.theme.CropBackground
import com.example.ui.theme.CropError
import com.example.ui.theme.CropGreenDark
import com.example.ui.theme.CropGreenLight
import com.example.ui.theme.CropGreenPrimary
import com.example.ui.theme.CropSurface
import com.example.ui.theme.CropTextMuted
import com.example.ui.theme.CropTextPrimary
import com.example.ui.theme.CropTextSecondary
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordDetailsScreen(
    recordId: String,
    viewModel: CropDoctorViewModel,
    onBack: () -> Unit,
    onEdit: (String) -> Unit
) {
    BackHandler(onBack = onBack)

    val recordFlow: Flow<RecordEntity?> = remember(recordId) { viewModel.observeRecord(recordId) }
    val record by recordFlow.collectAsState(initial = null)
    val context = LocalContext.current
    var showDeleteConfirmation by remember { mutableStateOf(false) }

    if (showDeleteConfirmation) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmation = false },
            containerColor = CropSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Delete Record?",
                    fontWeight = FontWeight.Bold,
                    color = CropTextPrimary
                )
            },
            text = {
                Text(
                    text = "Are you sure you want to delete this record? This will remove the record locally and sync the deletion with Firebase.",
                    color = CropTextSecondary,
                    fontSize = 14.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmation = false
                        viewModel.deleteRecord(recordId) { onBack() }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = CropError),
                    modifier = Modifier.testTag("confirm_delete_button")
                ) {
                    Text("Delete", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmation = false }) {
                    Text("Cancel", color = CropTextSecondary)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        containerColor = CropSurface
    ) { innerPadding ->
        if (record == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "Loading record...", color = CropTextSecondary)
            }
        } else {
            val r = record!!
            val allImages: List<String> = remember(r) {
                (r.localImagePaths + r.cloudImageUrls).distinct()
            }
            val primaryImage = allImages.firstOrNull()

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                ) {
                    // Top Hero Image with overlay Back & Edit buttons matching Screen 4 (image_a1061513.png)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .height(215.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(CropGreenLight)
                    ) {
                        if (!primaryImage.isNullOrBlank()) {
                            AsyncImage(
                                model = primaryImage,
                                contentDescription = r.title,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clickable { viewModel.fullScreenImageUri.value = primaryImage },
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = CropGreenPrimary,
                                modifier = Modifier
                                    .size(72.dp)
                                    .align(Alignment.Center)
                            )
                        }

                        // Overlay Top-Left Back Button
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.48f),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(12.dp)
                        ) {
                            IconButton(
                                onClick = onBack,
                                modifier = Modifier.testTag("details_back_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Back",
                                    tint = Color.White
                                )
                            }
                        }

                        // Overlay Top-Right Share & Edit Buttons
                        Row(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.48f)
                            ) {
                                IconButton(
                                    onClick = {
                                        val sendIntent = Intent().apply {
                                            action = Intent.ACTION_SEND
                                            putExtra(
                                                Intent.EXTRA_TEXT,
                                                "Crop Doctor Record: ${r.title}\nCrop: ${r.cropName}\nDisease: ${r.diseaseName}\nDescription: ${r.description}\nTreatment: ${r.treatment}\nResults: ${r.results}"
                                            )
                                            type = "text/plain"
                                        }
                                        context.startActivity(Intent.createChooser(sendIntent, null))
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Share,
                                        contentDescription = "Share",
                                        tint = Color.White
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = Color.Black.copy(alpha = 0.48f)
                            ) {
                                IconButton(
                                    onClick = { onEdit(r.id) },
                                    modifier = Modifier.testTag("details_edit_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit",
                                        tint = Color.White
                                    )
                                }
                            }
                        }
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                    ) {
                        Spacer(modifier = Modifier.height(14.dp))

                        // Bold Record Title
                        Text(
                            text = r.title,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.Bold,
                            color = CropTextPrimary
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        // Side-by-side Green Pill Chips matching Screen 4
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = CircleShape,
                                color = CropGreenLight
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Eco,
                                        contentDescription = null,
                                        tint = CropGreenPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = r.cropName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CropGreenDark
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = CropGreenLight
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Spa,
                                        contentDescription = null,
                                        tint = CropGreenPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = r.diseaseName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = CropGreenDark
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Observation Sections matching Screen 4 order
                        if (r.description.isNotBlank()) {
                            DetailSection(title = "Description", content = r.description)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (r.symptoms.isNotBlank()) {
                            DetailSection(title = "Symptoms", content = r.symptoms)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (r.experiment.isNotBlank()) {
                            DetailSection(title = "My Experiment", content = r.experiment)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (r.treatment.isNotBlank()) {
                            DetailSection(title = "Remedy / Treatment", content = r.treatment)
                            Spacer(modifier = Modifier.height(12.dp))
                        }

                        if (r.results.isNotBlank()) {
                            DetailSection(title = "Results", content = r.results)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Thumbnail + "View More" Wide Light-Green Button matching Screen 4
                        if (!primaryImage.isNullOrBlank()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = primaryImage,
                                    contentDescription = "Thumbnail Photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .width(126.dp)
                                        .height(66.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .clickable { viewModel.fullScreenImageUri.value = primaryImage }
                                )

                                Surface(
                                    onClick = { viewModel.fullScreenImageUri.value = primaryImage },
                                    shape = RoundedCornerShape(14.dp),
                                    color = CropGreenLight,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(66.dp)
                                        .testTag("details_view_more_photos")
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxSize(),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Image,
                                            contentDescription = null,
                                            tint = CropGreenPrimary,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Text(
                                            text = if (allImages.size > 1) "View More (${allImages.size})" else "View More",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = CropGreenDark
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // Gemini AI Analysis Card
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = CropGreenLight,
                            border = BorderStroke(1.dp, CropGreenPrimary.copy(alpha = 0.35f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    viewModel.diagnoseWithAi(
                                        imageUri = primaryImage,
                                        cropHint = r.cropName,
                                        symptomsHint = "${r.symptoms} ${r.description}"
                                    )
                                }
                                .testTag("details_ai_analysis_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Analysis",
                                    tint = CropGreenPrimary,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Crop Doctor AI Analysis",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = CropGreenPrimary
                                    )
                                    Text(
                                        text = "Analyze leaf photo & symptoms with Gemini AI",
                                        fontSize = 11.sp,
                                        color = CropTextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        val formattedDate = SimpleDateFormat("MMM d, yyyy • h:mm a", Locale.getDefault()).format(Date(r.createdAt))
                        Text(
                            text = "Logged on $formattedDate • ${r.syncStatus}",
                            fontSize = 12.sp,
                            color = CropTextMuted
                        )

                        Spacer(modifier = Modifier.height(20.dp))
                    }
                }

                // Bottom 3-Button Bar matching Screen 4: View (Green) | Edit (Light Green) | Delete (Red)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(CropSurface)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = {
                            if (!primaryImage.isNullOrBlank()) {
                                viewModel.fullScreenImageUri.value = primaryImage
                            } else {
                                viewModel.diagnoseWithAi(
                                    imageUri = null,
                                    cropHint = r.cropName,
                                    symptomsHint = "${r.symptoms} ${r.description}"
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("details_view_action")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("View", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { onEdit(r.id) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CropGreenLight,
                            contentColor = CropGreenDark
                        ),
                        shape = RoundedCornerShape(24.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("details_edit_action")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            tint = CropGreenDark,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit", color = CropGreenDark, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = { showDeleteConfirmation = true },
                        colors = ButtonDefaults.buttonColors(containerColor = CropError),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("details_delete_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Delete", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun DetailSection(title: String, content: String) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = title,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = CropTextPrimary
        )
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = content,
            fontSize = 14.sp,
            color = CropTextSecondary,
            lineHeight = 20.sp
        )
    }
}

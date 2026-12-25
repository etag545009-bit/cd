package com.example.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Title
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.CropDoctorViewModel
import com.example.ui.RecordFormState
import com.example.ui.theme.CropBackground
import com.example.ui.theme.CropCardBorder
import com.example.ui.theme.CropError
import com.example.ui.theme.CropGreenDark
import com.example.ui.theme.CropGreenLight
import com.example.ui.theme.CropGreenPrimary
import com.example.ui.theme.CropSurface
import com.example.ui.theme.CropTextMuted
import com.example.ui.theme.CropTextPrimary
import com.example.ui.theme.CropTextSecondary
import java.io.File

@Composable
fun AddEditRecordScreen(
    isEdit: Boolean,
    viewModel: CropDoctorViewModel,
    onBack: () -> Unit
) {
    BackHandler(onBack = onBack)

    val formState by viewModel.formState.collectAsState()
    val availableCrops by viewModel.distinctCrops.collectAsState()
    val availableDiseases by viewModel.distinctDiseases.collectAsState()
    val context = LocalContext.current

    var showPhotoSourceDialog by remember { mutableStateOf(false) }
    var showMoreFields by remember { mutableStateOf(isEdit && (formState.symptoms.isNotBlank() || formState.experiment.isNotBlank() || formState.treatment.isNotBlank())) }

    // Photo picker launcher (Gallery - zero permissions)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris: List<Uri> ->
        uris.forEach { uri ->
            viewModel.addImageUri(uri.toString())
        }
    }

    // Camera capture launcher with FileProvider
    var tempCameraUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success: Boolean ->
        if (success && tempCameraUri != null) {
            viewModel.addImageUri(tempCameraUri.toString())
        }
    }

    fun launchCamera() {
        try {
            val imagesDir = File(context.cacheDir, "images")
            imagesDir.mkdirs()
            val tempFile = File(imagesDir, "crop_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                tempFile
            )
            tempCameraUri = uri
            cameraLauncher.launch(uri)
        } catch (e: Exception) {
            Toast.makeText(context, "Cannot open camera: ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }

    fun launchGallery() {
        photoPickerLauncher.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val defaultCrops = remember(availableCrops) {
        (listOf("Tomato", "Wheat", "Cotton", "Potato", "Corn", "Rice") + availableCrops).distinct()
    }

    val defaultDiseases = remember(availableDiseases) {
        (listOf("Fungus", "Insect", "Virus", "Bacteria", "Leaf Blight", "Rust") + availableDiseases).distinct()
    }

    if (showPhotoSourceDialog) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceDialog = false },
            containerColor = CropSurface,
            shape = RoundedCornerShape(20.dp),
            title = {
                Text(
                    text = "Attach Crop Photograph",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropTextPrimary
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        onClick = {
                            showPhotoSourceDialog = false
                            launchCamera()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = CropGreenLight,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, tint = CropGreenPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Take Photo with Camera", fontWeight = FontWeight.SemiBold, color = CropTextPrimary)
                        }
                    }

                    Surface(
                        onClick = {
                            showPhotoSourceDialog = false
                            launchGallery()
                        },
                        shape = RoundedCornerShape(14.dp),
                        color = CropBackground,
                        border = BorderStroke(1.dp, CropCardBorder),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = CropGreenPrimary)
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Choose from Gallery", fontWeight = FontWeight.SemiBold, color = CropTextPrimary)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPhotoSourceDialog = false }) {
                    Text("Cancel", color = CropTextSecondary)
                }
            }
        )
    }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        containerColor = CropBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFEAF3FA),
                            CropBackground,
                            CropBackground
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            // Header Bar matching Screen 2 & Screen 5
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("add_record_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CropTextPrimary
                    )
                }

                Text(
                    text = if (isEdit) "Edit Record" else "Add Record",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropTextPrimary
                )

                if (isEdit) {
                    Spacer(modifier = Modifier.width(48.dp))
                } else {
                    IconButton(
                        onClick = { launchGallery() },
                        modifier = Modifier.testTag("add_record_gallery_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = "Select from gallery",
                            tint = CropGreenDark
                        )
                    }
                }
            }

            // Scrollable Form Content
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                if (!isEdit) {
                    // SCREEN 2: ADD RECORD EXACT LAYOUT (image_cabd01d3.png)
                    AddRecordContent(
                        formState = formState,
                        defaultCrops = defaultCrops,
                        defaultDiseases = defaultDiseases,
                        showMoreFields = showMoreFields,
                        onToggleMoreFields = { showMoreFields = !showMoreFields },
                        onOpenPhotoPicker = { showPhotoSourceDialog = true },
                        onRemoveImage = { viewModel.removeImageUri(it) },
                        onDiagnoseAi = { viewModel.diagnoseCurrentForm() },
                        onCropChange = { viewModel.updateCropName(it) },
                        onDiseaseChange = { viewModel.updateDiseaseName(it) },
                        onTitleChange = { viewModel.updateTitle(it) },
                        onDescriptionChange = { viewModel.updateDescription(it) },
                        onResultsChange = { viewModel.updateResults(it) },
                        onSymptomsChange = { viewModel.updateSymptoms(it) },
                        onTreatmentChange = { viewModel.updateTreatment(it) },
                        onExperimentChange = { viewModel.updateExperiment(it) }
                    )
                } else {
                    // SCREEN 5: EDIT RECORD EXACT LAYOUT (image_3a5d0312.png)
                    EditRecordContent(
                        formState = formState,
                        defaultCrops = defaultCrops,
                        defaultDiseases = defaultDiseases,
                        showMoreFields = showMoreFields,
                        onToggleMoreFields = { showMoreFields = !showMoreFields },
                        onOpenPhotoPicker = { showPhotoSourceDialog = true },
                        onRemoveImage = { viewModel.removeImageUri(it) },
                        onDiagnoseAi = { viewModel.diagnoseCurrentForm() },
                        onCropChange = { viewModel.updateCropName(it) },
                        onDiseaseChange = { viewModel.updateDiseaseName(it) },
                        onTitleChange = { viewModel.updateTitle(it) },
                        onDescriptionChange = { viewModel.updateDescription(it) },
                        onResultsChange = { viewModel.updateResults(it) },
                        onSymptomsChange = { viewModel.updateSymptoms(it) },
                        onTreatmentChange = { viewModel.updateTreatment(it) },
                        onExperimentChange = { viewModel.updateExperiment(it) }
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))
            }

            // Bottom Action Bar matching Screen 2 (single green Save Record pill) or Screen 5 (Cancel + Update)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CropBackground)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            ) {
                if (!isEdit) {
                    Button(
                        onClick = { viewModel.saveCurrentRecord { onBack() } },
                        enabled = !formState.isSaving,
                        colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
                        shape = RoundedCornerShape(28.dp),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .testTag("form_save_button")
                    ) {
                        if (formState.isSaving) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Save,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Save Record",
                                fontSize = 16.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Button(
                            onClick = onBack,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CropGreenLight,
                                contentColor = CropTextPrimary
                            ),
                            shape = RoundedCornerShape(26.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("form_cancel_button")
                        ) {
                            Text(
                                text = "Cancel",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = CropTextPrimary
                            )
                        }

                        Button(
                            onClick = { viewModel.saveCurrentRecord { onBack() } },
                            enabled = !formState.isSaving,
                            colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
                            shape = RoundedCornerShape(26.dp),
                            elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .testTag("form_save_button")
                        ) {
                            if (formState.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(18.dp),
                                    color = Color.White,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Update",
                                    fontSize = 15.sp,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AddRecordContent(
    formState: RecordFormState,
    defaultCrops: List<String>,
    defaultDiseases: List<String>,
    showMoreFields: Boolean,
    onToggleMoreFields: () -> Unit,
    onOpenPhotoPicker: () -> Unit,
    onRemoveImage: (String) -> Unit,
    onDiagnoseAi: () -> Unit,
    onCropChange: (String) -> Unit,
    onDiseaseChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onResultsChange: (String) -> Unit,
    onSymptomsChange: (String) -> Unit,
    onTreatmentChange: (String) -> Unit,
    onExperimentChange: (String) -> Unit
) {
    // 1. Rounded Leaf Photo Banner with centered Camera + "Add Photo" matching Screen 2
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(152.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable { onOpenPhotoPicker() }
            .testTag("add_photo_banner")
    ) {
        if (formState.images.isNotEmpty()) {
            AsyncImage(
                model = formState.images.first(),
                contentDescription = "Crop Photo",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.25f))
            )
        } else {
            Image(
                painter = painterResource(id = R.drawable.sample_tomato_blight),
                contentDescription = "Add Photo Backdrop",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF1A4314).copy(alpha = 0.42f))
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .clip(RoundedCornerShape(16.dp))
                .background(Color.Black.copy(alpha = 0.35f))
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.CameraAlt,
                contentDescription = "Add Photo",
                tint = Color.White,
                modifier = Modifier.size(30.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (formState.images.isNotEmpty()) "Change / Add Photo" else "Add Photo",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )
        }
    }

    // Selected Images Strip
    if (formState.images.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        AttachedImagesStrip(images = formState.images, onRemoveImage = onRemoveImage)
    }

    if (formState.errorMessage != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = formState.errorMessage,
            color = CropError,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    // Left-Icon + Right-Field Stack matching Screen 2 (image_cabd01d3.png)
    IconAlignedDropdownFieldRow(
        icon = Icons.Default.Eco,
        label = "Crop Name",
        value = formState.cropName,
        onValueChange = onCropChange,
        placeholder = "e.g. Tomato",
        suggestions = defaultCrops,
        testTag = "input_crop_name"
    )

    Spacer(modifier = Modifier.height(12.dp))

    IconAlignedDropdownFieldRow(
        icon = Icons.Default.BugReport,
        label = "Disease Name",
        value = formState.diseaseName,
        onValueChange = onDiseaseChange,
        placeholder = "e.g. Leaf Blight",
        suggestions = defaultDiseases,
        testTag = "input_disease_name"
    )

    Spacer(modifier = Modifier.height(12.dp))

    IconAlignedFieldRow(
        icon = Icons.Default.Title,
        label = "Title",
        isRequired = true,
        value = formState.title,
        onValueChange = onTitleChange,
        placeholder = "Enter title",
        testTag = "input_title"
    )

    Spacer(modifier = Modifier.height(12.dp))

    IconAlignedFieldRow(
        icon = Icons.Default.Description,
        label = "Description",
        value = formState.description,
        onValueChange = onDescriptionChange,
        placeholder = "Enter description...",
        singleLine = false,
        minLines = 3,
        iconCardHeight = 88.dp,
        testTag = "input_description"
    )

    Spacer(modifier = Modifier.height(12.dp))

    IconAlignedFieldRow(
        icon = Icons.Default.BarChart,
        label = "Results",
        value = formState.results,
        onValueChange = onResultsChange,
        placeholder = "Enter results...",
        testTag = "input_results"
    )

    Spacer(modifier = Modifier.height(14.dp))

    // Gemini AI Banner + Optional Deep Fields Toggle
    AiAndExtraDetailsSection(
        formState = formState,
        showMoreFields = showMoreFields,
        onToggleMoreFields = onToggleMoreFields,
        onDiagnoseAi = onDiagnoseAi,
        onSymptomsChange = onSymptomsChange,
        onTreatmentChange = onTreatmentChange,
        onExperimentChange = onExperimentChange
    )
}

@Composable
private fun EditRecordContent(
    formState: RecordFormState,
    defaultCrops: List<String>,
    defaultDiseases: List<String>,
    showMoreFields: Boolean,
    onToggleMoreFields: () -> Unit,
    onOpenPhotoPicker: () -> Unit,
    onRemoveImage: (String) -> Unit,
    onDiagnoseAi: () -> Unit,
    onCropChange: (String) -> Unit,
    onDiseaseChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onDescriptionChange: (String) -> Unit,
    onResultsChange: (String) -> Unit,
    onSymptomsChange: (String) -> Unit,
    onTreatmentChange: (String) -> Unit,
    onExperimentChange: (String) -> Unit
) {
    // Top Split Row matching Screen 5 (image_3a5d0312.png): Left square photo + Right Crop & Disease fields
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(134.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(CropGreenLight)
                .clickable { onOpenPhotoPicker() }
                .testTag("edit_photo_box")
        ) {
            val primary = formState.images.firstOrNull()
            if (!primary.isNullOrBlank()) {
                AsyncImage(
                    model = primary,
                    contentDescription = "Record Photo",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(
                    imageVector = Icons.Default.Eco,
                    contentDescription = "Add Photo",
                    tint = CropGreenPrimary,
                    modifier = Modifier
                        .size(44.dp)
                        .align(Alignment.Center)
                )
            }

            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CameraAlt,
                    contentDescription = "Change Photo",
                    tint = Color.White,
                    modifier = Modifier
                        .padding(6.dp)
                        .size(16.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            CleanLabeledField(
                label = "Crop Name",
                value = formState.cropName,
                onValueChange = onCropChange,
                placeholder = "e.g. Tomato",
                dropdownSuggestions = defaultCrops,
                testTag = "input_crop_name"
            )
            Spacer(modifier = Modifier.height(10.dp))
            CleanLabeledField(
                label = "Disease Name",
                value = formState.diseaseName,
                onValueChange = onDiseaseChange,
                placeholder = "e.g. Fungus",
                dropdownSuggestions = defaultDiseases,
                testTag = "input_disease_name"
            )
        }
    }

    if (formState.images.size > 1) {
        Spacer(modifier = Modifier.height(10.dp))
        AttachedImagesStrip(images = formState.images, onRemoveImage = onRemoveImage)
    }

    if (formState.errorMessage != null) {
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = formState.errorMessage,
            color = CropError,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }

    Spacer(modifier = Modifier.height(14.dp))

    CleanLabeledField(
        label = "Title",
        isRequired = true,
        value = formState.title,
        onValueChange = onTitleChange,
        placeholder = "Enter title",
        testTag = "input_title"
    )

    Spacer(modifier = Modifier.height(12.dp))

    CleanLabeledField(
        label = "Description",
        value = formState.description,
        onValueChange = onDescriptionChange,
        placeholder = "Enter description...",
        singleLine = false,
        minLines = 2,
        testTag = "input_description"
    )

    Spacer(modifier = Modifier.height(12.dp))

    CleanLabeledField(
        label = "Results",
        value = formState.results,
        onValueChange = onResultsChange,
        placeholder = "Enter results...",
        testTag = "input_results"
    )

    Spacer(modifier = Modifier.height(14.dp))

    AiAndExtraDetailsSection(
        formState = formState,
        showMoreFields = showMoreFields,
        onToggleMoreFields = onToggleMoreFields,
        onDiagnoseAi = onDiagnoseAi,
        onSymptomsChange = onSymptomsChange,
        onTreatmentChange = onTreatmentChange,
        onExperimentChange = onExperimentChange
    )
}

@Composable
private fun IconAlignedDropdownFieldRow(
    icon: ImageVector,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    suggestions: List<String>,
    testTag: String
) {
    var expanded by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CropSurface,
            border = BorderStroke(1.dp, CropCardBorder),
            shadowElevation = 1.dp,
            modifier = Modifier.size(50.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CropGreenPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Box(modifier = Modifier.weight(1f)) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = label,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropTextPrimary
                )
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    textStyle = TextStyle(color = CropTextPrimary, fontSize = 14.sp),
                    placeholder = { Text(placeholder, color = CropTextMuted, fontSize = 14.sp) },
                    trailingIcon = {
                        IconButton(onClick = { expanded = true }) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select $label",
                                tint = CropTextPrimary
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    colors = cropInputFieldColors(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag(testTag)
                )
            }

            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = CropSurface
            ) {
                suggestions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = CropTextPrimary) },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun IconAlignedFieldRow(
    icon: ImageVector,
    label: String,
    isRequired: Boolean = false,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    iconCardHeight: Dp = 50.dp,
    testTag: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = CropSurface,
            border = BorderStroke(1.dp, CropCardBorder),
            shadowElevation = 1.dp,
            modifier = Modifier
                .width(50.dp)
                .height(iconCardHeight)
        ) {
            Box(
                contentAlignment = if (iconCardHeight > 60.dp) Alignment.TopCenter else Alignment.Center,
                modifier = Modifier.padding(top = if (iconCardHeight > 60.dp) 14.dp else 0.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = CropGreenPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        CleanLabeledField(
            label = label,
            isRequired = isRequired,
            value = value,
            onValueChange = onValueChange,
            placeholder = placeholder,
            singleLine = singleLine,
            minLines = minLines,
            testTag = testTag,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CleanLabeledField(
    label: String,
    isRequired: Boolean = false,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    singleLine: Boolean = true,
    minLines: Int = 1,
    dropdownSuggestions: List<String>? = null,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = buildAnnotatedString {
                    append(label)
                    if (isRequired) {
                        append(" ")
                        withStyle(SpanStyle(color = CropError)) {
                            append("*")
                        }
                    }
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = CropTextPrimary
            )
            Spacer(modifier = Modifier.height(4.dp))
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                textStyle = TextStyle(color = CropTextPrimary, fontSize = 14.sp),
                placeholder = { Text(placeholder, color = CropTextMuted, fontSize = 14.sp) },
                trailingIcon = if (!dropdownSuggestions.isNullOrEmpty()) {
                    {
                        IconButton(onClick = { expanded = true }) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Select $label",
                                tint = CropTextPrimary
                            )
                        }
                    }
                } else null,
                singleLine = singleLine,
                minLines = minLines,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                colors = cropInputFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag(testTag)
            )
        }

        if (!dropdownSuggestions.isNullOrEmpty()) {
            DropdownMenu(
                expanded = expanded,
                onDismissRequest = { expanded = false },
                containerColor = CropSurface
            ) {
                dropdownSuggestions.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option, color = CropTextPrimary) },
                        onClick = {
                            onValueChange(option)
                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachedImagesStrip(
    images: List<String>,
    onRemoveImage: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        items(images) { imgUri ->
            Box(
                modifier = Modifier
                    .size(68.dp)
                    .clip(RoundedCornerShape(12.dp))
            ) {
                AsyncImage(
                    model = imgUri,
                    contentDescription = "Attached Photo",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.7f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .size(20.dp)
                        .clickable { onRemoveImage(imgUri) }
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Remove Photo",
                        tint = Color.White,
                        modifier = Modifier.padding(3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AiAndExtraDetailsSection(
    formState: RecordFormState,
    showMoreFields: Boolean,
    onToggleMoreFields: () -> Unit,
    onDiagnoseAi: () -> Unit,
    onSymptomsChange: (String) -> Unit,
    onTreatmentChange: (String) -> Unit,
    onExperimentChange: (String) -> Unit
) {
    // Gemini AI Diagnosis Action Banner
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CropGreenLight,
        border = BorderStroke(1.dp, CropGreenPrimary.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onDiagnoseAi() }
            .testTag("ai_diagnose_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "AI Diagnosis",
                tint = CropGreenPrimary,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Diagnose with Crop Doctor AI",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropGreenPrimary
                )
                Text(
                    text = "Auto-fill symptoms, treatment & experiment notes",
                    fontSize = 11.sp,
                    color = CropTextSecondary
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = CropGreenPrimary,
                modifier = Modifier.size(16.dp)
            )
        }
    }

    Spacer(modifier = Modifier.height(10.dp))

    // Expandable Detailed Agronomy Fields (Symptoms, Experiment, Remedy/Treatment)
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = CropSurface,
        border = BorderStroke(1.dp, CropCardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleMoreFields() }
            .testTag("toggle_extra_fields_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Symptoms, Experiment & Remedy Notes",
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                color = CropTextPrimary
            )
            Icon(
                imageVector = if (showMoreFields) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (showMoreFields) "Collapse" else "Expand",
                tint = CropGreenPrimary
            )
        }
    }

    AnimatedVisibility(visible = showMoreFields) {
        Column(modifier = Modifier.padding(top = 12.dp)) {
            IconAlignedFieldRow(
                icon = Icons.Default.Warning,
                label = "Symptoms",
                value = formState.symptoms,
                onValueChange = onSymptomsChange,
                placeholder = "e.g. Yellow spots, brown patches...",
                testTag = "input_symptoms"
            )
            Spacer(modifier = Modifier.height(12.dp))
            IconAlignedFieldRow(
                icon = Icons.Default.Science,
                label = "My Experiment",
                value = formState.experiment,
                onValueChange = onExperimentChange,
                placeholder = "e.g. Used organic treatment...",
                testTag = "input_experiment"
            )
            Spacer(modifier = Modifier.height(12.dp))
            IconAlignedFieldRow(
                icon = Icons.Default.Healing,
                label = "Remedy / Treatment",
                value = formState.treatment,
                onValueChange = onTreatmentChange,
                placeholder = "e.g. Neem Spray + Fungicide...",
                testTag = "input_treatment"
            )
        }
    }
}

@Composable
private fun cropInputFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedTextColor = CropTextPrimary,
    unfocusedTextColor = CropTextPrimary,
    disabledTextColor = CropTextSecondary,
    cursorColor = CropGreenPrimary,
    focusedContainerColor = CropSurface,
    unfocusedContainerColor = CropSurface,
    focusedBorderColor = CropGreenPrimary,
    unfocusedBorderColor = CropCardBorder,
    focusedPlaceholderColor = CropTextMuted,
    unfocusedPlaceholderColor = CropTextMuted
)

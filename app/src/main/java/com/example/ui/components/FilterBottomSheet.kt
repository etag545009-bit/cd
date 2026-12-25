package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.ui.DateFilter
import com.example.ui.StatusFilter
import com.example.ui.UiFilterState
import com.example.ui.theme.CropCardBorder
import com.example.ui.theme.CropGreenDark
import com.example.ui.theme.CropGreenLight
import com.example.ui.theme.CropGreenPrimary
import com.example.ui.theme.CropSurface
import com.example.ui.theme.CropTextPrimary
import com.example.ui.theme.CropTextSecondary

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun FilterBottomSheet(
    filterState: UiFilterState,
    availableCrops: List<String>,
    availableDiseases: List<String>,
    onApply: (UiFilterState) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var localFilter by remember { mutableStateOf(filterState) }
    var isDateDropdownExpanded by remember { mutableStateOf(false) }

    val allCrops = remember(availableCrops) {
        val base = listOf("All", "Tomato", "Wheat", "Cotton", "Potato")
        (base + availableCrops).distinct()
    }

    val allDiseases = remember(availableDiseases) {
        val base = listOf("All", "Fungus", "Insect", "Virus")
        (base + availableDiseases).distinct()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CropSurface,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
                .padding(horizontal = 20.dp, vertical = 14.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // Top Branding Strip matching Screen 6 (image_fcb1edb3.png)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = CropTextPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.crop_doctor_official_logo),
                        contentDescription = "Crop Doctor",
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Crop Doctor",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = CropTextPrimary
                    )
                }

                Spacer(modifier = Modifier.width(48.dp))
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Title Row: Centered "Filter Records" + Right X
            Box(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = "Filter Records",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    color = CropTextPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .testTag("filter_close_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = CropTextPrimary
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 1. Crop Section
            Text(
                text = "Crop",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CropTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allCrops.forEach { crop ->
                    val isSelected = (crop == "All" && localFilter.selectedCrop == null) ||
                            (localFilter.selectedCrop == crop)
                    FilterPillChip(
                        text = crop,
                        selected = isSelected,
                        onClick = {
                            localFilter = localFilter.copy(
                                selectedCrop = if (crop == "All") null else crop
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 2. Disease Section
            Text(
                text = "Disease",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CropTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                allDiseases.forEach { disease ->
                    val isSelected = (disease == "All" && localFilter.selectedDisease == null) ||
                            (localFilter.selectedDisease == disease)
                    FilterPillChip(
                        text = disease,
                        selected = isSelected,
                        onClick = {
                            localFilter = localFilter.copy(
                                selectedDisease = if (disease == "All") null else disease
                            )
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 3. Date Section: Left Circular Calendar Button + Right Dropdown Pill
            Text(
                text = "Date",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CropTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(1.dp, CropCardBorder),
                    color = CropSurface,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { isDateDropdownExpanded = true }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Date",
                            tint = CropTextPrimary,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        border = BorderStroke(1.dp, CropCardBorder),
                        color = CropSurface,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(RoundedCornerShape(24.dp))
                            .clickable { isDateDropdownExpanded = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = localFilter.dateFilter.label,
                                fontSize = 14.sp,
                                color = CropTextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Expand",
                                tint = CropTextPrimary
                            )
                        }
                    }

                    DropdownMenu(
                        expanded = isDateDropdownExpanded,
                        onDismissRequest = { isDateDropdownExpanded = false },
                        containerColor = CropSurface
                    ) {
                        DateFilter.entries.forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option.label, color = CropTextPrimary) },
                                onClick = {
                                    localFilter = localFilter.copy(dateFilter = option)
                                    isDateDropdownExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // 4. Status Section
            Text(
                text = "Status",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = CropTextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                StatusFilter.entries.forEach { status ->
                    val isSelected = localFilter.statusFilter == status
                    FilterPillChip(
                        text = status.label,
                        selected = isSelected,
                        onClick = {
                            localFilter = localFilter.copy(statusFilter = status)
                        }
                    )
                }
            }

            Spacer(modifier = Modifier.height(26.dp))

            // Action Buttons matching Screen 6: Light Green Reset | Solid Green Apply
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        localFilter = UiFilterState()
                        onReset()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = CropGreenLight,
                        contentColor = CropTextPrimary
                    ),
                    elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("filter_reset_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Reset",
                        tint = CropGreenDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Reset", color = CropTextPrimary, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onApply(localFilter) },
                    colors = ButtonDefaults.buttonColors(containerColor = CropGreenPrimary),
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("filter_apply_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Apply",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = "Apply", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun FilterPillChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = CircleShape,
        color = if (selected) CropGreenPrimary else CropSurface,
        border = BorderStroke(1.dp, if (selected) CropGreenPrimary else CropCardBorder),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(CircleShape)
            .clickable(onClick = onClick)
    ) {
        Text(
            text = text,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else CropTextPrimary,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
    }
}

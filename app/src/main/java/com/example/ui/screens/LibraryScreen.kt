package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Eco
import androidx.compose.material.icons.filled.FilterAlt
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.CropDoctorViewModel
import com.example.ui.components.RecordCard
import com.example.ui.theme.CropBackground
import com.example.ui.theme.CropCardBorder
import com.example.ui.theme.CropGreenLight
import com.example.ui.theme.CropGreenPrimary
import com.example.ui.theme.CropSurface
import com.example.ui.theme.CropTextMuted
import com.example.ui.theme.CropTextPrimary
import com.example.ui.theme.CropTextSecondary

@Composable
fun LibraryScreen(
    viewModel: CropDoctorViewModel,
    onBack: () -> Unit,
    onRecordClick: (String) -> Unit,
    onAddClick: () -> Unit,
    onOpenSettings: () -> Unit
) {
    BackHandler(onBack = onBack)

    val records by viewModel.filteredRecords.collectAsState()
    val totalCount by viewModel.totalRecordsCount.collectAsState()
    val searchQuery by viewModel.searchQuery.collectAsState()
    val isGrid by viewModel.isGridView.collectAsState()
    val filterState by viewModel.filterState.collectAsState()
    val focusManager = LocalFocusManager.current

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars),
        containerColor = CropBackground,
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = CropGreenPrimary,
                contentColor = Color.White,
                shape = CircleShape,
                elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                modifier = Modifier
                    .padding(bottom = 36.dp)
                    .size(56.dp)
                    .testTag("fab_add_record")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Add Record",
                    modifier = Modifier.size(28.dp)
                )
            }
        }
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
            // 1. Top Header matching Screen 3 (Back arrow, Logo + Crop Doctor, Settings)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("library_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back to Home",
                        tint = CropTextPrimary
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.crop_doctor_official_logo),
                        contentDescription = "Crop Doctor Logo",
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Crop Doctor",
                        fontSize = 21.sp,
                        fontWeight = FontWeight.Bold,
                        color = CropTextPrimary
                    )
                }

                IconButton(
                    onClick = onOpenSettings,
                    modifier = Modifier.testTag("settings_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Settings",
                        tint = CropTextSecondary
                    )
                }
            }

            // 2. Pill Search Bar with guaranteed visible dark text & cursor
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { viewModel.searchQuery.value = it },
                textStyle = TextStyle(
                    color = CropTextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Normal
                ),
                placeholder = {
                    Text(
                        text = "Search crop, disease...",
                        color = CropTextMuted,
                        fontSize = 14.sp
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Search",
                        tint = CropTextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                },
                trailingIcon = {
                    AnimatedVisibility(
                        visible = searchQuery.isNotEmpty(),
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        IconButton(onClick = { viewModel.searchQuery.value = "" }) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Clear search",
                                tint = CropTextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(26.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = CropTextPrimary,
                    unfocusedTextColor = CropTextPrimary,
                    cursorColor = CropGreenPrimary,
                    focusedContainerColor = CropSurface,
                    unfocusedContainerColor = CropSurface,
                    focusedBorderColor = CropGreenPrimary,
                    unfocusedBorderColor = CropCardBorder,
                    focusedPlaceholderColor = CropTextMuted,
                    unfocusedPlaceholderColor = CropTextMuted
                ),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 4.dp)
                    .testTag("search_bar")
            )

            // 3. Actions Row: Sort Pill, Filter Pill, Green List/Grid Pill
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Sort Pill Button
                Surface(
                    shape = CircleShape,
                    color = CropSurface,
                    border = BorderStroke(1.dp, CropCardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable { viewModel.isSortDialogVisible.value = true }
                        .testTag("sort_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.SwapVert,
                            contentDescription = "Sort",
                            tint = CropTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Sort",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = CropTextPrimary
                        )
                    }
                }

                // Filter Pill Button
                val isFilterActive = filterState.isActive
                Surface(
                    shape = CircleShape,
                    color = if (isFilterActive) CropGreenLight else CropSurface,
                    border = BorderStroke(1.dp, if (isFilterActive) CropGreenPrimary else CropCardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .clip(CircleShape)
                        .clickable { viewModel.isFilterSheetVisible.value = true }
                        .testTag("filter_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.FilterAlt,
                            contentDescription = "Filter",
                            tint = if (isFilterActive) CropGreenPrimary else CropTextPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isFilterActive) "Filtered" else "Filter",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isFilterActive) CropGreenPrimary else CropTextPrimary
                        )
                    }
                }

                // Grid / List Toggle Pill
                Surface(
                    shape = CircleShape,
                    color = CropSurface,
                    border = BorderStroke(1.dp, CropCardBorder),
                    shadowElevation = 1.dp,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .height(48.dp)
                        .width(60.dp)
                        .clip(CircleShape)
                        .clickable { viewModel.isGridView.value = !isGrid }
                        .testTag("toggle_layout_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isGrid) Icons.AutoMirrored.Filled.FormatListBulleted else Icons.Default.GridView,
                            contentDescription = "Toggle View",
                            tint = CropGreenPrimary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }

            // 4. Records List / Grid
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                if (records.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(CircleShape)
                                .background(CropGreenLight),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Eco,
                                contentDescription = null,
                                tint = CropGreenPrimary,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || filterState.isActive) "No matching records found" else "No crop records yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = CropTextPrimary
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = if (searchQuery.isNotEmpty() || filterState.isActive) "Try adjusting your search terms or filters." else "Tap the + button below to log your first crop observation.",
                            fontSize = 13.sp,
                            color = CropTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    if (isGrid) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 6.dp,
                                bottom = 84.dp
                            ),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(records, key = { it.id }) { record ->
                                RecordCard(
                                    record = record,
                                    onClick = { onRecordClick(record.id) }
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(
                                start = 20.dp,
                                end = 20.dp,
                                top = 6.dp,
                                bottom = 84.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(records, key = { it.id }) { record ->
                                RecordCard(
                                    record = record,
                                    onClick = { onRecordClick(record.id) }
                                )
                            }
                        }
                    }
                }
            }

            // 5. Centered Total Count Footer matching Screen 3
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(CropBackground)
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Total: $totalCount Records",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = CropTextPrimary
                )
            }
        }
    }
}

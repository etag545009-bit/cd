package com.example

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.lifecycleScope
import com.example.data.ai.CropDoctorAiEngine
import com.example.data.auth.AuthManager
import com.example.data.local.AppDatabase
import com.example.data.remote.FirestoreDataSource
import com.example.data.repository.RecordRepository
import com.example.data.sync.SyncManager
import com.example.ui.CropDoctorViewModel
import com.example.ui.CropDoctorViewModelFactory
import com.example.ui.Screen
import com.example.ui.components.AiDiagnosisDialog
import com.example.ui.components.FilterBottomSheet
import com.example.ui.components.FullScreenImageViewer
import com.example.ui.components.SettingsDialog
import com.example.ui.components.SortDialog
import com.example.ui.screens.AddEditRecordScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.RecordDetailsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.CropBackground
import com.example.ui.theme.CropDoctorTheme
import com.example.util.NetworkMonitor
import com.example.util.configureAppCheck
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val authManager by lazy { AuthManager(applicationContext) }
    private val networkMonitor by lazy { NetworkMonitor(applicationContext) }
    private val database by lazy { AppDatabase.getInstance(applicationContext) }
    private val firestoreDataSource by lazy { FirestoreDataSource(applicationContext) }
    private val syncManager by lazy {
        SyncManager(
            applicationContext,
            database.recordDao(),
            database.syncQueueDao(),
            firestoreDataSource,
            networkMonitor
        )
    }
    private val repository by lazy {
        RecordRepository(
            database.recordDao(),
            database.syncQueueDao(),
            syncManager
        )
    }

    private val aiEngine by lazy { CropDoctorAiEngine(applicationContext) }

    private val viewModel: CropDoctorViewModel by viewModels {
        CropDoctorViewModelFactory(repository, authManager, networkMonitor, aiEngine)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)
        enableEdgeToEdge()

        // Schedule periodic background synchronization
        SyncManager.schedulePeriodicSync(this)

        // Attempt silent background Google auto-sign-in on startup
        lifecycleScope.launch {
            authManager.attemptAutoSignIn(this@MainActivity)
        }

        setContent {
            CropDoctorTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = CropBackground
                ) {
                    CropDoctorApp(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun CropDoctorApp(viewModel: CropDoctorViewModel) {
    val currentScreen by viewModel.currentScreen.collectAsState()
    val isFilterSheetVisible by viewModel.isFilterSheetVisible.collectAsState()
    val isSortDialogVisible by viewModel.isSortDialogVisible.collectAsState()
    val isSettingsDialogVisible by viewModel.isSettingsDialogVisible.collectAsState()
    val fullScreenImageUri by viewModel.fullScreenImageUri.collectAsState()
    val userMessage by viewModel.userMessage.collectAsState()

    val filterState by viewModel.filterState.collectAsState()
    val availableCrops by viewModel.distinctCrops.collectAsState()
    val availableDiseases by viewModel.distinctDiseases.collectAsState()
    val sortOption by viewModel.sortOption.collectAsState()

    val currentUser by viewModel.currentUser.collectAsState()
    val isOnline by viewModel.isOnline.collectAsState()
    val pendingCount by viewModel.pendingSyncCount.collectAsState()
    val isSyncing by viewModel.isSyncing.collectAsState()
    val lastSyncedAt by viewModel.lastSyncedAt.collectAsState()

    val context = LocalContext.current

    LaunchedEffect(userMessage) {
        userMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearUserMessage()
        }
    }

    Crossfade(targetState = currentScreen, label = "ScreenTransition") { screen ->
        when (screen) {
            is Screen.Splash -> {
                SplashScreen(
                    onSplashFinished = {
                        viewModel.finishSplash()
                    }
                )
            }
            is Screen.Home -> {
                HomeScreen(
                    viewModel = viewModel,
                    onOpenLibrary = { viewModel.navigateTo(Screen.Library) },
                    onAddRecord = { viewModel.openAddRecord() },
                    onRecordClick = { recordId -> viewModel.navigateTo(Screen.RecordDetails(recordId)) },
                    onOpenSettings = { viewModel.isSettingsDialogVisible.value = true }
                )
            }
            is Screen.Library -> {
                LibraryScreen(
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() },
                    onRecordClick = { recordId -> viewModel.navigateTo(Screen.RecordDetails(recordId)) },
                    onAddClick = { viewModel.openAddRecord() },
                    onOpenSettings = { viewModel.isSettingsDialogVisible.value = true }
                )
            }
            is Screen.RecordDetails -> {
                RecordDetailsScreen(
                    recordId = screen.recordId,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() },
                    onEdit = { recordId -> viewModel.openEditRecord(recordId) }
                )
            }
            is Screen.AddRecord -> {
                AddEditRecordScreen(
                    isEdit = false,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
            }
            is Screen.EditRecord -> {
                AddEditRecordScreen(
                    isEdit = true,
                    viewModel = viewModel,
                    onBack = { viewModel.navigateBack() }
                )
            }
        }
    }

    // Filter Bottom Sheet (Screen 6)
    if (isFilterSheetVisible) {
        FilterBottomSheet(
            filterState = filterState,
            availableCrops = availableCrops,
            availableDiseases = availableDiseases,
            onApply = { newFilter ->
                viewModel.filterState.value = newFilter
                viewModel.isFilterSheetVisible.value = false
            },
            onReset = {
                viewModel.resetFilters()
            },
            onDismiss = {
                viewModel.isFilterSheetVisible.value = false
            }
        )
    }

    // Sort Dialog
    if (isSortDialogVisible) {
        SortDialog(
            selectedOption = sortOption,
            onOptionSelected = { option ->
                viewModel.sortOption.value = option
            },
            onDismiss = {
                viewModel.isSortDialogVisible.value = false
            }
        )
    }

    // Settings Dialog
    if (isSettingsDialogVisible) {
        SettingsDialog(
            currentUser = currentUser,
            isOnline = isOnline,
            pendingCount = pendingCount,
            isSyncing = isSyncing,
            lastSyncedAt = lastSyncedAt,
            onSyncNow = { viewModel.triggerSync() },
            onSignIn = { activity -> viewModel.signInWithGoogle(activity) },
            onSignOut = { viewModel.signOut() },
            onExportJson = { callback -> viewModel.exportToJson(context, callback) },
            onExportCsv = { callback -> viewModel.exportToCsv(callback) },
            onImportJson = { json -> viewModel.importFromJson(json) },
            onDismiss = { viewModel.isSettingsDialogVisible.value = false }
        )
    }

    // Full Screen Image Viewer
    fullScreenImageUri?.let { uri ->
        FullScreenImageViewer(
            imageUri = uri,
            onDismiss = { viewModel.fullScreenImageUri.value = null }
        )
    }

    // Gemini AI Plant Pathologist Dialog
    val isAiDiagnosisVisible by viewModel.isAiDiagnosisDialogVisible.collectAsState()
    val isAiDiagnosing by viewModel.isAiDiagnosing.collectAsState()
    val aiDiagnosisResult by viewModel.aiDiagnosisResult.collectAsState()
    val aiDiagnosisError by viewModel.aiDiagnosisError.collectAsState()

    if (isAiDiagnosisVisible) {
        AiDiagnosisDialog(
            isLoading = isAiDiagnosing,
            diagnosisResult = aiDiagnosisResult,
            errorMessage = aiDiagnosisError,
            onApplyToForm = { diagnosis -> viewModel.applyDiagnosisToForm(diagnosis) },
            onDismiss = { viewModel.isAiDiagnosisDialogVisible.value = false }
        )
    }
}

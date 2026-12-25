package com.example.ui

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.ai.AiDiagnosisResult
import com.example.data.ai.CropDoctorAiEngine
import com.example.data.auth.AuthManager
import com.example.data.local.entity.RecordEntity
import com.example.data.repository.RecordRepository
import com.example.util.NetworkMonitor
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

enum class SortOption {
    A_TO_Z,
    Z_TO_A,
    NEWEST_FIRST,
    OLDEST_FIRST
}

enum class DateFilter(val label: String) {
    ANY("Any Time"),
    PAST_DAY("Past 24 Hours"),
    PAST_WEEK("Past Week"),
    PAST_MONTH("Past Month")
}

enum class StatusFilter(val label: String) {
    ALL("All"),
    WITH_IMAGES("With Images"),
    EXPERIMENTS("My Experiments")
}

sealed class Screen {
    data object Splash : Screen()
    data object Home : Screen()
    data object Library : Screen()
    data class RecordDetails(val recordId: String) : Screen()
    data object AddRecord : Screen()
    data class EditRecord(val recordId: String) : Screen()
}

data class UiFilterState(
    val selectedCrop: String? = null,
    val selectedDisease: String? = null,
    val dateFilter: DateFilter = DateFilter.ANY,
    val statusFilter: StatusFilter = StatusFilter.ALL
) {
    val isActive: Boolean
        get() = (selectedCrop != null && selectedCrop != "All") ||
                (selectedDisease != null && selectedDisease != "All") ||
                dateFilter != DateFilter.ANY ||
                statusFilter != StatusFilter.ALL
}

data class RecordFormState(
    val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val cropName: String = "",
    val diseaseName: String = "",
    val description: String = "",
    val symptoms: String = "",
    val experiment: String = "",
    val treatment: String = "",
    val results: String = "",
    val images: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val isSaving: Boolean = false,
    val errorMessage: String? = null
)

class CropDoctorViewModel(
    private val repository: RecordRepository,
    private val authManager: AuthManager,
    private val networkMonitor: NetworkMonitor,
    private val aiEngine: CropDoctorAiEngine
) : ViewModel() {

    // Current Screen & Navigation Stack
    private val backStack = mutableListOf<Screen>()
    private val _currentScreen = MutableStateFlow<Screen>(Screen.Splash)
    val currentScreen: StateFlow<Screen> = _currentScreen.asStateFlow()

    // Search and Sort
    val searchQuery = MutableStateFlow("")
    val sortOption = MutableStateFlow(SortOption.NEWEST_FIRST)
    val isGridView = MutableStateFlow(false)

    // Filter & Modals
    val filterState = MutableStateFlow(UiFilterState())
    val isFilterSheetVisible = MutableStateFlow(false)
    val isSortDialogVisible = MutableStateFlow(false)
    val isSettingsDialogVisible = MutableStateFlow(false)
    val fullScreenImageUri = MutableStateFlow<String?>(null)

    // Gemini AI Plant Pathologist State
    val isAiDiagnosing = MutableStateFlow(false)
    val aiDiagnosisResult = MutableStateFlow<AiDiagnosisResult?>(null)
    val aiDiagnosisError = MutableStateFlow<String?>(null)
    val isAiDiagnosisDialogVisible = MutableStateFlow(false)

    // Form State
    val formState = MutableStateFlow(RecordFormState())

    // Network & Sync State
    val isOnline: StateFlow<Boolean> = networkMonitor.isOnline
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), networkMonitor.isCurrentlyOnline())

    val pendingSyncCount: StateFlow<Int> = repository.pendingSyncCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val currentUser: StateFlow<FirebaseUser?> = authManager.authState
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _lastSyncedAt = MutableStateFlow<Long?>(null)
    val lastSyncedAt: StateFlow<Long?> = _lastSyncedAt.asStateFlow()

    private val _userMessage = MutableStateFlow<String?>(null)
    val userMessage: StateFlow<String?> = _userMessage.asStateFlow()

    // Distinct suggestions
    val distinctCrops = repository.distinctCrops
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val distinctDiseases = repository.distinctDiseases
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Recent records for Home Screen
    val recentRecords: StateFlow<List<RecordEntity>> = repository.allRecords
        .map { records -> records.sortedByDescending { it.updatedAt }.take(3) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered & Sorted Records
    val filteredRecords: StateFlow<List<RecordEntity>> = combine(
        repository.allRecords,
        searchQuery,
        sortOption,
        filterState
    ) { records, query, sort, filter ->
        var list = records

        // 1. Text Search across Title, Crop Name, Disease Name, Description
        if (query.isNotBlank()) {
            val q = query.trim().lowercase()
            list = list.filter { record ->
                record.title.lowercase().contains(q) ||
                record.cropName.lowercase().contains(q) ||
                record.diseaseName.lowercase().contains(q) ||
                record.description.lowercase().contains(q)
            }
        }

        // 2. Crop filter
        if (filter.selectedCrop != null && filter.selectedCrop != "All") {
            list = list.filter { it.cropName.equals(filter.selectedCrop, ignoreCase = true) }
        }

        // 3. Disease filter
        if (filter.selectedDisease != null && filter.selectedDisease != "All") {
            list = list.filter { it.diseaseName.equals(filter.selectedDisease, ignoreCase = true) }
        }

        // 4. Date filter
        val now = System.currentTimeMillis()
        when (filter.dateFilter) {
            DateFilter.PAST_DAY -> list = list.filter { now - it.createdAt <= 86400000L }
            DateFilter.PAST_WEEK -> list = list.filter { now - it.createdAt <= 7L * 86400000L }
            DateFilter.PAST_MONTH -> list = list.filter { now - it.createdAt <= 30L * 86400000L }
            DateFilter.ANY -> Unit
        }

        // 5. Status filter
        when (filter.statusFilter) {
            StatusFilter.WITH_IMAGES -> list = list.filter { it.localImagePaths.isNotEmpty() || it.cloudImageUrls.isNotEmpty() }
            StatusFilter.EXPERIMENTS -> list = list.filter { it.experiment.isNotBlank() || it.results.isNotBlank() }
            StatusFilter.ALL -> Unit
        }

        // 6. Sorting
        when (sort) {
            SortOption.A_TO_Z -> list.sortedBy { it.title.lowercase() }
            SortOption.Z_TO_A -> list.sortedByDescending { it.title.lowercase() }
            SortOption.NEWEST_FIRST -> list.sortedByDescending { it.createdAt }
            SortOption.OLDEST_FIRST -> list.sortedBy { it.createdAt }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Total Count
    val totalRecordsCount = repository.totalActiveCount
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    fun observeRecord(id: String): Flow<RecordEntity?> = repository.observeRecord(id)

    // Navigation methods
    fun finishSplash() {
        backStack.clear()
        _currentScreen.value = Screen.Home
    }

    fun navigateTo(screen: Screen) {
        val current = _currentScreen.value
        if (current != screen && current != Screen.Splash) {
            backStack.add(current)
        }
        _currentScreen.value = screen
    }

    fun navigateBack() {
        if (backStack.isNotEmpty()) {
            _currentScreen.value = backStack.removeAt(backStack.lastIndex)
        } else if (_currentScreen.value != Screen.Home) {
            _currentScreen.value = Screen.Home
        }
    }

    fun openAddRecord() {
        formState.value = RecordFormState()
        navigateTo(Screen.AddRecord)
    }

    fun openEditRecord(recordId: String) {
        viewModelScope.launch {
            val record = repository.getRecord(recordId)
            if (record != null) {
                formState.value = RecordFormState(
                    id = record.id,
                    title = record.title,
                    cropName = record.cropName,
                    diseaseName = record.diseaseName,
                    description = record.description,
                    symptoms = record.symptoms,
                    experiment = record.experiment,
                    treatment = record.treatment,
                    results = record.results,
                    images = record.localImagePaths.ifEmpty { record.cloudImageUrls },
                    createdAt = record.createdAt
                )
                navigateTo(Screen.EditRecord(recordId))
            }
        }
    }

    // Form field mutations
    fun updateTitle(value: String) { formState.value = formState.value.copy(title = value, errorMessage = null) }
    fun updateCropName(value: String) { formState.value = formState.value.copy(cropName = value, errorMessage = null) }
    fun updateDiseaseName(value: String) { formState.value = formState.value.copy(diseaseName = value, errorMessage = null) }
    fun updateDescription(value: String) { formState.value = formState.value.copy(description = value) }
    fun updateSymptoms(value: String) { formState.value = formState.value.copy(symptoms = value) }
    fun updateExperiment(value: String) { formState.value = formState.value.copy(experiment = value) }
    fun updateTreatment(value: String) { formState.value = formState.value.copy(treatment = value) }
    fun updateResults(value: String) { formState.value = formState.value.copy(results = value) }

    fun addImageUri(uriString: String) {
        val currentImages = formState.value.images.toMutableList()
        if (!currentImages.contains(uriString)) {
            currentImages.add(uriString)
            formState.value = formState.value.copy(images = currentImages)
        }
    }

    fun removeImageUri(uriString: String) {
        val currentImages = formState.value.images.toMutableList()
        currentImages.remove(uriString)
        formState.value = formState.value.copy(images = currentImages)
    }

    fun saveCurrentRecord(onSuccess: () -> Unit) {
        val state = formState.value
        if (state.title.isBlank()) {
            formState.value = state.copy(errorMessage = "Title is required")
            return
        }
        if (state.cropName.isBlank()) {
            formState.value = state.copy(errorMessage = "Crop name is required")
            return
        }
        if (state.diseaseName.isBlank()) {
            formState.value = state.copy(errorMessage = "Disease name is required")
            return
        }

        formState.value = state.copy(isSaving = true, errorMessage = null)
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val record = RecordEntity(
                id = state.id,
                userId = currentUser.value?.uid ?: "local_user",
                cropName = state.cropName.trim(),
                diseaseName = state.diseaseName.trim(),
                title = state.title.trim(),
                description = state.description.trim(),
                symptoms = state.symptoms.trim(),
                experiment = state.experiment.trim(),
                treatment = state.treatment.trim(),
                results = state.results.trim(),
                localImagePaths = state.images,
                cloudImageUrls = emptyList(),
                createdAt = state.createdAt,
                updatedAt = now,
                syncStatus = "PENDING_UPLOAD",
                isDeleted = false
            )

            val result = repository.saveRecord(record, currentUser.value?.uid)
            formState.value = formState.value.copy(isSaving = false)
            if (result.isSuccess) {
                _userMessage.value = "Record saved successfully"
                onSuccess()
            } else {
                formState.value = formState.value.copy(errorMessage = result.exceptionOrNull()?.message ?: "Failed to save")
            }
        }
    }

    fun deleteRecord(recordId: String, onDeleted: () -> Unit) {
        viewModelScope.launch {
            val result = repository.deleteRecord(recordId, currentUser.value?.uid)
            if (result.isSuccess) {
                _userMessage.value = "Record deleted"
                onDeleted()
            } else {
                _userMessage.value = "Error deleting record"
            }
        }
    }

    fun triggerSync() {
        viewModelScope.launch {
            _isSyncing.value = true
            val result = repository.syncNow(currentUser.value?.uid)
            _isSyncing.value = false
            if (result.isSuccess) {
                _lastSyncedAt.value = System.currentTimeMillis()
                _userMessage.value = "Sync complete (${result.syncedCount} items synced)"
            } else {
                _userMessage.value = result.errorMessage ?: "Sync failed"
            }
        }
    }

    fun signInWithGoogle(activity: Activity) {
        viewModelScope.launch {
            val result = authManager.signInWithGoogle(activity)
            if (result.isSuccess) {
                _userMessage.value = "Signed in as ${result.getOrNull()?.displayName ?: "User"}"
                triggerSync()
            } else {
                val error = result.exceptionOrNull()
                _userMessage.value = "Sign-in cancelled or failed: ${error?.message}"
            }
        }
    }

    fun signOut() {
        viewModelScope.launch {
            authManager.signOut()
            _userMessage.value = "Signed out"
        }
    }

    fun exportToJson(context: Context, onResult: (String) -> Unit) {
        viewModelScope.launch {
            val json = repository.exportToJson()
            onResult(json)
        }
    }

    fun exportToCsv(onResult: (String) -> Unit) {
        viewModelScope.launch {
            val csv = repository.exportToCsv()
            onResult(csv)
        }
    }

    fun importFromJson(json: String) {
        viewModelScope.launch {
            val result = repository.importFromJson(json, currentUser.value?.uid)
            if (result.isSuccess) {
                _userMessage.value = "Imported ${result.getOrNull()} records"
            } else {
                _userMessage.value = "Failed to import JSON: ${result.exceptionOrNull()?.message}"
            }
        }
    }

    fun clearUserMessage() {
        _userMessage.value = null
    }

    fun resetFilters() {
        filterState.value = UiFilterState()
    }

    // Gemini AI Plant Pathologist Actions
    fun diagnoseCurrentForm() {
        val imageUri = formState.value.images.firstOrNull()
        diagnoseWithAi(
            imageUri = imageUri,
            cropHint = formState.value.cropName,
            symptomsHint = formState.value.symptoms.ifBlank { formState.value.description }
        )
    }

    fun diagnoseWithAi(
        imageUri: String? = null,
        cropHint: String = "",
        symptomsHint: String = ""
    ) {
        viewModelScope.launch {
            isAiDiagnosisDialogVisible.value = true
            isAiDiagnosing.value = true
            aiDiagnosisError.value = null
            aiDiagnosisResult.value = null

            val result = aiEngine.diagnoseCrop(
                imageUriString = imageUri,
                cropHint = cropHint,
                symptomsHint = symptomsHint
            )

            isAiDiagnosing.value = false
            if (result.isSuccess) {
                aiDiagnosisResult.value = result.getOrNull()
            } else {
                aiDiagnosisError.value = result.exceptionOrNull()?.message ?: "AI diagnosis could not be completed."
            }
        }
    }

    fun applyDiagnosisToForm(diagnosis: AiDiagnosisResult) {
        val current = formState.value
        formState.value = current.copy(
            cropName = diagnosis.cropName,
            diseaseName = diagnosis.diseaseName,
            title = if (current.title.isBlank()) "${diagnosis.cropName} ${diagnosis.diseaseName}" else current.title,
            symptoms = if (current.symptoms.isBlank()) diagnosis.symptoms else current.symptoms,
            treatment = if (current.treatment.isBlank()) diagnosis.treatment else current.treatment,
            experiment = if (current.experiment.isBlank()) diagnosis.experimentNotes else current.experiment,
            description = if (current.description.isBlank()) "${diagnosis.symptoms}\n\nPrevention: ${diagnosis.preventionTips}" else current.description
        )
        _userMessage.value = "AI diagnosis applied to record form!"
    }
}

class CropDoctorViewModelFactory(
    private val repository: RecordRepository,
    private val authManager: AuthManager,
    private val networkMonitor: NetworkMonitor,
    private val aiEngine: CropDoctorAiEngine
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return CropDoctorViewModel(repository, authManager, networkMonitor, aiEngine) as T
    }
}

# Crop Doctor 🌿👨‍⚕️
### Native Android Agriculture Knowledge & Experiment Library with Gemini AI

**Grow Better, Harvest More.**

**Crop Doctor** is a production-ready, offline-first native Android application built using Kotlin and Jetpack Compose. It serves as a personal agriculture knowledge library for farmers, agronomists, and researchers to document crop diseases, personal observations, field experiments, symptoms, remedies, results, and high-resolution photographs.

---

## 🌟 Key Features

### 1. Unified Library Main Screen (iOS-Inspired Clean Design)
* **Instant Local Database Search:** Fast, indexed searching across Crop Name, Disease Name, and Title.
* **Flexible Sorting:** Sort A–Z, Z–A, Newest First, and Oldest First.
* **Multi-Criteria Filtering:** Combine Crop, Disease, Date Range, and Status filters simultaneously.
* **Layout Switching:** Toggle smoothly between vertical List and responsive Grid views.
* **Live Connection Status:** Real-time indicator for Online/Offline state and pending cloud sync count.

### 2. Plant Health Record Management
* **Comprehensive Disease Logging:** Track crop type, pathology name, symptoms, remedy/treatment applied, experimental notes, and observed results.
* **Rich Photo Attachments:** Capture field photos directly with the camera (`FileProvider`) or pick multiple images from the Android Photo Picker (zero storage permissions required).
* **Full-Screen Image Viewer:** High-definition inspection of plant lesions, fungal pustules, and leaf health.

### 3. Gemini Multimodal Plant Pathologist AI
* **Multimodal Vision Diagnosis:** Powered by Gemini AI (`gemini-4-hydrogen` with automatic failover to `gemini-3.5-flash-lite`).
* **Instant Symptom & Disease Recognition:** Analyzes leaf photographs and field hints to determine likely pathogens with confidence scoring.
* **One-Tap Form Auto-Fill:** Automatically transfers suggested diagnoses, remedies, and experiment tips into the record creation form.
* **Zero API Key Requirement:** Secured via Firebase App Check attestation and Firebase AI Logic SDK.

### 4. True Offline-First Architecture & Cloud Sync
* **Local Source of Truth (Room SQLite):** Full capability to add, edit, delete, search, sort, and filter records without any internet connectivity.
* **Persistent Sync Queue:** Enqueues CREATE, UPDATE, and DELETE operations with retry tracking.
* **Automatic Cloud Synchronization:** Seamlessly synchronizes pending operations with Cloud Firestore when network connectivity returns.
* **WorkManager Background Sync:** Background worker ensures queued operations are delivered even if the app is closed.
* **Google Sign-In:** Secure user isolation using Jetpack Credential Manager.

---

## 🛠️ Technology Stack

* **Language:** Kotlin 2.x
* **UI Framework:** Jetpack Compose + Material 3
* **Local Database:** Android Room (SQLite) with TypeConverters & Indexes
* **Cloud Database:** Google Cloud Firestore (custom database instance)
* **Authentication:** Firebase Authentication with Google Sign-In (`CredentialManager`)
* **Security & Attestation:** Firebase App Check (reCAPTCHA Enterprise & Debug Provider)
* **Artificial Intelligence:** Firebase AI Logic (`Firebase.ai`) + Gemini Multimodal Models
* **Background Tasks:** Android Jetpack WorkManager
* **Image Loading:** Coil Compose
* **Architecture:** MVVM (Model-View-ViewModel) + Clean Architecture

---

## 📂 Project Structure

```
app/src/main/java/com/example/
├── MainActivity.kt                # App entry point, App Check wiring, screen routing
├── data/
│   ├── ai/
│   │   └── CropDoctorAiEngine.kt  # Gemini AI diagnosis & streaming consultation
│   ├── auth/
│   │   └── AuthManager.kt         # Jetpack Credential Manager & Google Sign-In
│   ├── local/
│   │   ├── AppDatabase.kt         # Room database with initial sample seeding
│   │   ├── converters/            # Room JSON TypeConverters for image lists
│   │   ├── dao/                   # RecordDao and SyncQueueDao
│   │   └── entity/                # RecordEntity and SyncOperationEntity
│   ├── remote/
│   │   └── FirestoreDataSource.kt # Scoped Firestore operations
│   ├── repository/
│   │   └── RecordRepository.kt    # Unified data layer & JSON/CSV export
│   └── sync/
│       └── SyncManager.kt         # Conflict resolution & WorkManager SyncWorker
├── ui/
│   ├── CropDoctorViewModel.kt     # Library, search, filter, and form state
│   ├── components/                # RecordCard, FilterBottomSheet, SortDialog,
│   │                              # SettingsDialog, AiDiagnosisDialog, FullScreenImageViewer
│   ├── screens/                   # LibraryScreen, RecordDetailsScreen, AddEditRecordScreen
│   └── theme/                     # Agriculture green color tokens & typography
└── util/
    ├── AppCheckUtil.kt            # App Check helper for debug & release
    └── NetworkMonitor.kt          # Real-time connectivity monitor
```

---

## 🚀 Building & Running

1. Clone or open the project in Android Studio.
2. Build and run unit tests:
   ```bash
   ./gradlew testDebugUnitTest
   ```
3. Assemble the debug APK:
   ```bash
   ./gradlew assembleDebug
   ```

---

## 📄 License & Attribution

Crop Doctor is engineered for sustainable agriculture, farm research, and plant health preservation.

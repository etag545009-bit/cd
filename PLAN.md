# Crop Doctor — Project Architecture & Implementation Plan 📋

This document outlines the architectural plan, milestone delivery record, and future product roadmap for **Crop Doctor**.

---

## 1. Project Objectives

1. Build a personal, production-grade native Android agriculture knowledge library.
2. Ensure flawless offline-first operation: records must be created, edited, searched, sorted, and viewed without internet.
3. Automatically synchronize records with Cloud Firestore when network connectivity is available.
4. Integrate Google Sign-In with Firebase Authentication for secure multi-device access and user isolation.
5. Implement Gemini AI plant pathology diagnosis to assist farmers and agronomists with multimodal visual leaf analysis.
6. Strictly adhere to the modern iOS-inspired minimalist aesthetic.

---

## 2. Completed Milestones & Delivery Record

| Milestone | Deliverables | Status |
| :--- | :--- | :--- |
| **Phase 1: Foundations & Architecture** | Gradle setup, unique Application ID, Material 3 theming, Room Database schema & TypeConverters | ✅ Completed |
| **Phase 2: Offline Persistence Engine** | `RecordEntity`, `SyncOperationEntity`, `RecordDao`, `SyncQueueDao`, pre-populated seed data | ✅ Completed |
| **Phase 3: Firebase Cloud Backend** | Backend provisioning, zero-trust `firestore.rules`, App Check attestation, Google Sign-In via `CredentialManager` | ✅ Completed |
| **Phase 4: Synchronization Engine** | `SyncManager` bidirectional sync, conflict resolution via `updatedAt` timestamps, WorkManager `SyncWorker` | ✅ Completed |
| **Phase 5: High-Fidelity UI Screens** | Unified Library screen, Record Details screen, Add/Edit Record screen, Filter Sheet, Sort Dialog, Settings Dialog | ✅ Completed |
| **Phase 6: Gemini Multimodal AI** | `CropDoctorAiEngine` (`gemini-4-hydrogen` with `gemini-3.5-flash-lite` fallback), structured diagnosis JSON, auto-fill form helper | ✅ Completed |
| **Phase 7: Custom Brand Assets** | Custom adaptive launcher icons generated across all mipmap densities from the official character logo | ✅ Completed |
| **Phase 8: Verification & Testing** | JVM Robolectric test suite (`CropDoctorDatabaseTest`), edge-to-edge validation, production build verification | ✅ Completed |

---

## 3. Architecture & Design Decisions

### 1. Offline-First Source of Truth
* **Decision:** Room SQLite database is the primary source of truth for all UI components.
* **Rationale:** Farm fields and rural research plots frequently experience weak or zero cellular signal. Farmers must never be blocked from logging a pest sighting or disease observation.
* **Implementation:** All UI views collect `Flow` streams directly from Room. Network calls never block the main thread or user actions.

### 2. Dual-Layer Synchronization Queue
* **Decision:** Decoupled persistence queue tracking operations (`CREATE`, `UPDATE`, `DELETE`) with retry counters.
* **Rationale:** Guarantees no data loss. Even if the device battery dies or the process is killed mid-upload, the queue persists in SQLite and resumes when network is restored.

### 3. Gemini AI via Firebase AI Logic (No API Keys)
* **Decision:** Utilize `Firebase.ai` backed by Firebase App Check instead of embedding a client-side `GEMINI_API_KEY`.
* **Rationale:** Hardcoding API keys in Android APKs introduces security vulnerabilities and risks quota abuse. App Check verifies application authenticity cryptographically.

### 4. Split-Timeout Failover Pattern
* **Decision:** 25-second primary timeout on `gemini-4-hydrogen` (with `ThinkingLevel.LOW`), falling back immediately to `gemini-3.5-flash-lite` (with `ThinkingLevel.MINIMAL`).
* **Rationale:** Ensures high-intelligence analysis under normal conditions, with a fast fallback to maintain interactive UI responsiveness on slow mobile connections.

---

## 4. Future Product Roadmap

### Milestone 9: On-Device Edge ML Offline Fallback
* Integrate on-device TensorFlow Lite / ML Kit model for basic offline leaf detection when completely isolated from network.

### Milestone 10: Agronomic Weather & Disease Forecasting
* Correlate logged fungal outbreaks with local humidity and rainfall data to provide preventative spraying alerts.

### Milestone 11: Export to PDF Field Reports
* Generate printable PDF crop health inspection reports with embedded photos for farm managers and regulatory compliance.

### Milestone 12: Community Knowledge Sharing
* Allow agronomists to publish anonymized disease case studies to a shared regional disease bulletin.

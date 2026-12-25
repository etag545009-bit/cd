# Crop Doctor — Security & Data Protection Specification 🔒

This document describes the security posture, data protection mechanisms, and privacy architecture implemented in **Crop Doctor**.

---

## 1. Zero-Trust Cloud Data Isolation

### User-Scoped Collection Hierarchy
All user records are strictly sandboxed within private Firestore subcollections:
```
/users/{userId}/records/{recordId}
```

### Firestore Security Rules (`firestore.rules`)
Security rules enforce zero-trust access control directly on the Google Cloud backend:
```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    function isAuthenticated() {
      return request.auth != null;
    }
    function isOwner(userId) {
      return isAuthenticated() && request.auth.uid == userId;
    }

    match /users/{userId}/records/{recordId} {
      allow read, delete: if isOwner(userId);
      allow create, update: if isOwner(userId)
        && request.resource.data.userId == userId
        && request.resource.data.title is string
        && request.resource.data.title.size() > 0
        && request.resource.data.cropName is string
        && request.resource.data.diseaseName is string;
    }
  }
}
```
* **No Unauthenticated Access:** Anonymous access is completely disallowed.
* **No Cross-User Leaks:** A user cannot read, query, write, or delete another user's records.
* **Payload Validation:** Enforces non-empty strings and valid schema structure.

---

## 2. Authentication Architecture

* **Standard Provider:** Google Sign-In via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`).
* **Cryptographic Token Verification:** Authentication tokens are issued directly by Google Identity Services and verified by Firebase Authentication.
* **No Hardcoded Passwords or Fallbacks:** Application code never stores passwords, client secrets, or fallback credentials.
* **Graceful Sign-Out:** Clean session teardown using `NonCancellable` coroutines ensuring local authentication state is purged.

---

## 3. Firebase App Check Attestation

Crop Doctor protects the Gemini AI API backend from unauthorized API abuse, scraped quotas, and man-in-the-middle attacks using **Firebase App Check**:

1. **Attestation Provider:**
   * **Release Builds:** reCAPTCHA Enterprise verified via Google Play Integrity.
   * **Debug / Test Builds:** Secure debug token passed through Intent extras (`FIREBASE_APPCHECK_DEBUG_TOKEN`) and committed synchronously via `AppCheckUtil.kt`.
2. **Zero Client API Keys:** Calls to Gemini utilize the authenticated `Firebase.ai` interface. No `GEMINI_API_KEY` is embedded in the APK or stored in client code.

---

## 4. Android Permission & Storage Model

* **Zero Storage Permissions Required:** Crop Doctor complies with Google Play policy by never requesting legacy storage permissions (`READ_EXTERNAL_STORAGE` or `WRITE_EXTERNAL_STORAGE`).
* **Photo Picker Integration:** Media selection is performed through the zero-permission Android Photo Picker (`ActivityResultContracts.PickVisualMedia`).
* **Secure FileProvider for Camera Capture:**
  Camera photo captures utilize an internal `FileProvider` (`${applicationId}.fileprovider`) with private cache and file directories:
  ```xml
  <paths xmlns:android="http://schemas.android.com/apk/res/android">
      <cache-path name="camera_images" path="images/" />
      <files-path name="records_images" path="images/" />
  </paths>
  ```
  Temporary file URIs are granted transient read/write permissions only to the active camera intent.

---

## 5. Local Database Security & Data Integrity

* **SQL Injection Immunity:** All Room database interactions utilize compile-time verified, parameterized SQLite statements.
* **Soft Deletions:** Records marked for deletion are safely preserved in a soft-deleted state (`isDeleted = true`) until the cloud synchronization engine confirms the deletion on Firestore, preventing desynchronization.
* **Local Sandboxing:** Database files (`crop_doctor.db`) reside exclusively in the application's private sandbox directory (`/data/data/com.aistudio.cropdoctor.qvkp/databases/`), protected by Linux user-id isolation.

---

## 6. Network Security & Transport Encryption

* **Mandatory TLS/HTTPS:** All network communication with Firebase Firestore, Firebase Authentication, and Firebase AI Logic occurs over TLS 1.3 encrypted sockets.
* **Network Capability Inspection:** Active network state is monitored via `ConnectivityManager` callbacks before initiating sync operations to prevent unencrypted transmissions or battery exhaustion.

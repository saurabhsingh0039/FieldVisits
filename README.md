# FieldVisits

An offline-first Android application built in Kotlin + Jetpack Compose for field agents to log shop visits throughout the day without relying on continuous internet connectivity.

---

## Getting Started

### Prerequisites
- Android SDK (minSdk 26, targetSdk 35)
- JDK 17 / 21

### Running the App
To install the debug APK on a connected device/emulator:
```bash
./gradlew installDebug
```

### Running Tests
To run all JVM unit tests (including Robolectric Room & WorkManager tests):
```bash
./gradlew test
```

## Features & Optional Stretches Implemented

1. **Two Screens:** Today's visits list & Log-visit form.
2. **Offline-First Persistence:** Room database with Flow observation and app-restart survivability.
3. **Background Sync & Retry:** WorkManager `CoroutineWorker` with exponential backoff and startup reset for stuck `SYNCING` states.
4. **Idempotency:** Client-generated UUID primary keys and deduplicating fake API stub (`FakeVisitApi`).
5. **Shop-Front Photo Capture (Optional Stretch):** Integrated `ActivityResultContracts.TakePicture()` with `FileProvider` and Coil image thumbnail rendering on both the form and list cards.

---

## Offline Demo Walkthrough

1. **Simulate Offline:** Toggle the "Offline" switch in the top bar (or put device in Airplane mode).
2. **Log Visits & Take Photo:** Tap the floating action button (`+`), enter shop name, select outcome, tap **"Take Shop Front Photo"** to capture a photo, and save.
3. **Verify Pending State:** Notice visits appear in Today's Visits list with the **Pending** (or **Failed / Retrying**) status chip and thumbnail preview.
4. **App Restart Resilience:** Kill the app and reopen it. The visits and photos persist on device via Room.
5. **Go Online & Sync:** Turn off the offline toggle and tap the **Sync Now** refresh button. Once successfully uploaded, status updates to **Synced**.

---

## Architectural & Design Decisions

- **Room as Single Source of Truth:** All UI components observe visit data exclusively via Coroutines `Flow` emitted by Room DAO. Saving never blocks on network operations.
- **Outbox Pattern:** When a visit is saved, it is immediately inserted into local Room storage with `syncStatus = PENDING`, and a WorkManager sync job is enqueued.
- **Robust Background Sync via WorkManager:** Uses a unique `CoroutineWorker` (`ExistingWorkPolicy.KEEP`) with a `NetworkType.CONNECTED` constraint and exponential backoff retry policy.
- **Client-Generated UUID Idempotency:** Each visit receives a client-generated UUID primary key. The fake API (`FakeVisitApi`) stores uploads in memory keyed by `id`, ensuring idempotent retries never create duplicates.
- **Manual Dependency Injection:** Uses a lightweight `AppContainer` initialized in the custom `Application` class (`FieldVisitsApplication`), avoiding heavyweight DI frameworks while remaining fully testable.
- **Declarative UI (Jetpack Compose & Material 3):** Fully responsive, modern M3 UI with Coil image loading and Navigation Compose.

---

## Design Trade-Offs

- **Manual DI vs. Hilt:** Manual DI keeps the codebase lightweight and transparent for a small app, though Hilt would scale better for massive modularized codebases.
- **In-Memory Fake API vs. MockWebServer:** `FakeVisitApi` provides instant, deterministic control over network failure rates and offline simulation without network overhead.

---

## Where I Stopped & What I'd Do Next

### Where I Stopped
- Core offline-first architecture, Room database, WorkManager sync worker, Form & List screens, navigation, photo capture, screen recording, and comprehensive unit tests are fully implemented and verified.

### What I'd Do Next
1. **Real Backend Integration:** Replace `FakeVisitApi` with an actual Ktor or Retrofit implementation pointing to a production REST/GraphQL server.
2. **Batch Syncing:** Optimize network requests by batching multiple pending visits into a single bulk upload payload.
3. **Conflict Resolution:** Implement server-wins or client-wins timestamp-based conflict resolution strategies for concurrent edits.
4. **Instrumented UI Tests:** Add Compose UI tests (`androidx.compose.ui.test.junit4`) to test end-to-end user interaction flows.

---

## One Thing I'd Change

If building this for production scale, I would introduce a dedicated domain layer (UseCases/Interactors) between ViewModels and `VisitRepository` to encapsulate complex business logic (such as geo-validation, sync policies, and audit logging) away from UI and data fetching logic.

---

## Working with Codex

During the development process, the implementation plan was successfully executed and verified across the following steps:
1. **Dependency & Build Setup:** Configured Gradle version catalog, Kotlin 2.0.21, KSP, Compose BOM, Room, WorkManager, Robolectric 4.16.1, Coil, and Material Icons Extended.
2. **Data Layer & Idempotency:** Implemented `VisitEntity`, `VisitDao`, TypeConverters, and `FakeVisitApi` with thread-safe deduplication.
3. **Outbox & WorkManager Sync:** Designed `SyncWorker` with exponential backoff and startup reset logic for stuck `SYNCING` states.
4. **UI, Navigation & Photo Capture:** Built `TodayVisitsScreen`, `LogVisitScreen` with `ActivityResultContracts.TakePicture()`, `FileProvider`, and Coil thumbnails.
5. **Screen Recording:** Recorded and linked app demo video (`full_demo.mp4`) in README.
6. **Testing & Verification:** Implemented Robolectric-backed unit tests for repository persistence and WorkManager retry/idempotency behavior (`./gradlew test` passes 100% green).

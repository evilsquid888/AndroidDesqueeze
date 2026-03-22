# CLAUDE.md — Android Desqueeze

## Project Overview

Android application for processing anamorphic photos and videos. It detects squeeze ratios from EXIF metadata and "desqueezes" media (stretches the horizontal axis) to produce correctly proportioned output. Supports JPEG, PNG, WebP, HEIF, DNG images and MP4, MOV, AVI, MKV videos. Video processing uses FFmpeg; image processing uses Android Bitmap APIs.

**Package:** `com.desqueeze`
**Min SDK:** 24 (Android 7.0) | **Target/Compile SDK:** 34 (Android 14)

## Build & Run

Requires JDK 17 and Android SDK with API 34.

```bash
# Debug APK
./gradlew assembleDebug
# Output: app/build/outputs/apk/debug/app-debug.apk

# Release APK (unsigned unless keystore.properties is configured)
./gradlew assembleRelease

# Build script shortcut
./build.sh build    # builds debug + release APKs
./build.sh all      # runs tests then builds
```

Set `ANDROID_HOME` or create `local.properties` with `sdk.dir=/path/to/sdk`.

## Tests

```bash
# Unit tests
./gradlew test

# Instrumented tests (requires running emulator or device)
./gradlew connectedAndroidTest

# Run a specific test class
./gradlew test --tests "*.SqueezeRatioTest"

# Build script shortcut
./build.sh test
```

- Unit test reports: `app/build/reports/tests/testDebugUnitTest/index.html`
- Unit tests use JUnit 4, Mockito/MockK, Turbine (for Flow testing), and Google Truth assertions.
- Instrumented tests use Compose UI testing (`ui-test-junit4`) and Hilt testing.

## Architecture

MVVM with Jetpack Compose UI. Three layers:

- **UI layer** (`ui/`) — Compose screens, components, navigation, and ViewModels. Uses Material 3.
  - `screens/home/` — Gallery view, media selection, multi-select for batch.
  - `screens/processing/` — Single-file processing with before/after comparison slider.
  - `screens/batch/` — Batch queue management and progress.
  - `screens/settings/` — User preferences.
  - `components/` — Reusable composables (`SqueezeRatioSelector`, `ComparisonSlider`).
  - `navigation/` — NavHost definitions.
  - `theme/` — Material 3 theming and typography.
- **Domain layer** (`domain/`) — Business logic.
  - `model/` — Data classes: `Media`, `SqueezeRatio`, `ProcessingResult`, `BatchJob`.
  - `processor/` — `ImageProcessor` (Bitmap-based) and `VideoProcessor` (FFmpeg-based).
  - `batch/` — `BatchProcessor` orchestration and `BatchProcessingWorker` (WorkManager).
- **Utils** (`utils/`) — `MediaAnalyzer` for EXIF/metadata inspection and lens detection.
- **App entry** — `DesqueezeApplication` (Hilt `@HiltAndroidApp`), `MainActivity`.

## Key Dependencies

| Library | Purpose |
|---------|---------|
| Jetpack Compose + Material 3 | UI framework |
| Hilt (Dagger) 2.48 | Dependency injection |
| Navigation Compose | Screen navigation |
| Coil | Image loading |
| mobile-ffmpeg-full 4.4.LTS | Video processing |
| ExifInterface + metadata-extractor | EXIF/lens metadata |
| WorkManager | Background batch processing |
| DataStore Preferences | User settings persistence |
| Accompanist Permissions | Runtime permission handling |

## Coding Conventions

- **Language:** Kotlin (1.9.20), official code style (`kotlin.code.style=official`).
- **UI:** All UI is Jetpack Compose; no XML layouts. Use `@Composable` functions.
- **DI:** Hilt for dependency injection; annotate ViewModels with `@HiltViewModel`.
- **Async:** Kotlin Coroutines and Flow for async work.
- **Build:** Gradle Kotlin DSL (`.gradle.kts` files). kapt for annotation processing.
- **Java target:** 17.
- **Testing:** JUnit 4 + MockK/Mockito for unit tests; Compose test rules for UI tests.

## File Structure

```
app/
  src/
    main/
      java/com/desqueeze/
        MainActivity.kt
        DesqueezeApplication.kt
        ui/
          theme/
          navigation/
          screens/{home,processing,batch,settings}/
          components/
        domain/
          model/
          processor/
          batch/
        utils/
      res/
    test/       # Unit tests
    androidTest/ # Instrumented/UI tests
```

## Signing

For release builds, copy `keystore.properties.example` to `keystore.properties` and fill in keystore path, passwords, and alias. Signing config is in `app/signing.gradle.kts`.

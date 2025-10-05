# Android Desqueeze App Development Plan

## Overview
Android application for processing anamorphic photos and videos, automatically detecting squeeze ratios and converting media to proper aspect ratios.

## Phase 1: Project Setup & Core Architecture

### Technology Stack
- **Language:** Kotlin
- **Min SDK:** API 24 (Android 7.0)
- **Target SDK:** API 34 (Android 14)
- **Build System:** Gradle with Kotlin DSL
- **Architecture:** MVVM with Repository pattern
- **UI Framework:** Jetpack Compose
- **DI Framework:** Hilt

### Project Structure
```
app/
├── src/main/java/com/desqueeze/
│   ├── ui/
│   │   ├── screens/
│   │   │   ├── home/
│   │   │   ├── processing/
│   │   │   └── settings/
│   │   ├── components/
│   │   └── theme/
│   ├── data/
│   │   ├── repository/
│   │   └── local/
│   ├── domain/
│   │   ├── model/
│   │   ├── usecase/
│   │   └── processor/
│   └── utils/
├── src/main/res/
└── build.gradle.kts
```

### Core Dependencies
```kotlin
// Image Processing
implementation("androidx.exifinterface:exifinterface:1.3.6")
implementation("com.drewnoakes:metadata-extractor:2.18.0")

// Video Processing
implementation("com.arthenica:mobile-ffmpeg-full:4.4.LTS")

// UI & Architecture
implementation("androidx.compose.ui:ui:1.5.4")
implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
implementation("com.google.dagger:hilt-android:2.48")

// Coroutines
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// Storage Access
implementation("androidx.documentfile:documentfile:1.0.1")
```

## Phase 2: Core Processing Implementation

### Image Processing Module
- **ImageProcessor.kt**
  - Bitmap scaling with Matrix transformations
  - Support for JPEG, PNG, WebP
  - Memory-efficient processing for large images
  - EXIF data preservation

- **RawImageProcessor.kt**
  - DNG/RAW file handling
  - Metadata modification for DefaultScale
  - Integration with Camera2 API for RAW capture

### Video Processing Module
- **VideoProcessor.kt**
  - MediaCodec-based hardware acceleration
  - FFmpeg fallback for unsupported formats
  - Progress callbacks and cancellation
  - Output quality settings (bitrate, CRF)

### Squeeze Ratio Detection
- **ExifAnalyzer.kt**
  - Lens model detection from EXIF
  - Known anamorphic lens database
  - Manual ratio override capability

- **SqueezeRatio enum**
  - 1.33x (4:3 to 16:9)
  - 1.5x (3:2 to 2.39:1)
  - 1.8x (16:9 to 2.8:1)
  - 2.0x (1:1 to 2:1)
  - Custom ratio support

## Phase 3: User Interface

### Screens

#### Home Screen
- Media gallery grid view
- Filter by photos/videos
- Bulk selection mode
- Quick actions toolbar

#### Processing Screen
- Before/after preview
- Adjustable squeeze ratio slider
- Rotation and crop tools
- Apply to batch option

#### Settings Screen
- Default squeeze ratio
- Output quality settings
- File naming pattern
- Storage location
- Auto-detect preferences

### Key UI Components
- **MediaThumbnail**: Efficient image loading with Coil
- **SqueezePreview**: Real-time preview with gesture controls
- **ProcessingQueue**: Visual queue management
- **ComparisonSlider**: Before/after comparison view

## Phase 4: Advanced Features

### Batch Processing
- **BatchProcessor.kt**
  - Queue management with WorkManager
  - Background processing service
  - Notification progress updates
  - Error recovery and retry

### File Management
- **StorageManager.kt**
  - Scoped storage compliance
  - External SD card support
  - Original file preservation
  - Custom naming patterns

### Export & Sharing
- **ExportManager.kt**
  - Direct share to apps
  - Multiple format export
  - Resolution presets
  - Metadata stripping options

## Phase 5: Performance & Polish

### Optimizations
- Thumbnail caching with DiskLruCache
- GPU acceleration via RenderScript/Vulkan
- Lazy loading for large galleries
- Memory pressure handling

### User Experience
- Onboarding tutorial
- Gesture shortcuts
- Dark/light theme support
- Accessibility features

## Implementation Timeline

### Week 1-2: Project Setup
- Initialize Android project
- Set up build configurations
- Implement basic navigation
- Create UI scaffolding

### Week 3-4: Image Processing
- Implement bitmap scaling
- Add EXIF handling
- Create preview system
- Test with sample images

### Week 5-6: Video Processing
- Integrate FFmpeg
- Implement MediaCodec processing
- Add progress tracking
- Test with various codecs

### Week 7-8: UI Implementation
- Complete all screens
- Add gesture controls
- Implement comparison views
- Polish animations

### Week 9-10: Advanced Features
- Batch processing
- Export functionality
- Settings management
- Performance optimization

### Week 11-12: Testing & Polish
- Device compatibility testing
- Performance profiling
- Bug fixes
- UI polish

## Testing Strategy

### Unit Tests
- Processing algorithms
- EXIF detection logic
- File management operations

### Integration Tests
- Media processing pipeline
- Storage operations
- Export functionality

### UI Tests
- Navigation flows
- Gesture interactions
- State management

### Manual Testing
- Various Android versions (7.0+)
- Different screen sizes
- Performance on low-end devices
- Memory leak detection

## Known Challenges & Solutions

### Challenge: Large video files
**Solution:** Chunked processing with streaming API

### Challenge: RAW file support
**Solution:** Limited to DNG format initially, expand later

### Challenge: Real-time preview performance
**Solution:** Downsampled preview with final quality on export

### Challenge: Storage permissions
**Solution:** Scoped storage with SAF fallback

## Future Enhancements (Post-MVP)
- Cloud processing for heavy operations
- Social media optimization presets
- Advanced color grading tools
- Lens profile corrections
- HDR video support
- ProRes/DNxHD export
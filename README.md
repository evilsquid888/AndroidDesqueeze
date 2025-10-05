# Desqueeze for Android

Android application for processing anamorphic photos and videos with automatic squeeze ratio detection.

## Features

- **Automatic Lens Detection**: Detects anamorphic lenses from EXIF metadata
- **Photo Processing**: Desqueeze JPEG, PNG, and RAW (DNG) images
- **Video Processing**: Hardware-accelerated video desqueezing with FFmpeg
- **Multiple Squeeze Ratios**: Support for 1.33x, 1.5x, 1.8x, 2.0x, and custom ratios
- **Before/After Comparison**: Interactive slider to compare original and processed media
- **Batch Processing**: Process multiple files at once
- **Share & Export**: Direct sharing to social media and other apps

## Building the App

### Prerequisites

1. Android Studio (Arctic Fox or later)
2. Android SDK 34
3. Kotlin 1.9.20 or later
4. Java 17

### Build Instructions

1. Clone the repository
2. Open the `android-desqueeze` folder in Android Studio
3. Update `local.properties` with your Android SDK path
4. Sync the project with Gradle files
5. Build and run on device or emulator (API 24+)

### Dependencies

Key libraries used:
- Jetpack Compose for UI
- Hilt for dependency injection
- FFmpeg Mobile for video processing
- ExifInterface for metadata handling
- Coil for image loading
- WorkManager for background processing

## Usage

1. **Grant Permissions**: Allow storage access when prompted
2. **Select Media**: Tap the + button or choose from gallery
3. **Auto-Detection**: The app will detect anamorphic lens from EXIF
4. **Manual Selection**: Choose squeeze ratio if auto-detection fails
5. **Process**: Tap "Process" to desqueeze the media
6. **Compare**: Use the comparison slider to see before/after
7. **Export**: Share or save the processed file

## Supported Formats

### Images
- JPEG (.jpg, .jpeg)
- PNG (.png)
- WebP (.webp)
- DNG (.dng) - RAW format

### Videos
- MP4 (.mp4)
- MOV (.mov)
- AVI (.avi)
- MKV (.mkv)

## Known Anamorphic Lenses

The app automatically detects:
- Sirui 24mm, 35mm, 50mm, 75mm (1.33x)
- Moondog Labs 1.33x, 1.55x
- Moment Anamorphic (1.33x)
- SLR Magic 1.33x, 2x
- Generic anamorphic lenses with ratio in name

## Architecture

The app follows MVVM architecture with:
- **Domain Layer**: Business logic and processors
- **Data Layer**: Repository pattern for data access
- **UI Layer**: Compose-based reactive UI
- **Dependency Injection**: Hilt for IoC

## Performance

- Hardware acceleration via MediaCodec API
- Efficient bitmap processing with sampling
- Background processing with WorkManager
- Memory-optimized for large media files

## Future Enhancements

- Live camera preview with desqueeze
- Cloud processing for heavy operations
- Advanced color grading tools
- ProRes/DNxHD export support
- Lens profile corrections

## License

This project is part of the Desqueeze media processing suite.

## Contributing

Contributions are welcome! Please ensure:
1. Code follows Kotlin conventions
2. UI components use Compose
3. Add tests for new features
4. Update documentation
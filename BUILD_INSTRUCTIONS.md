# Build Instructions - Android Desqueeze App

## Prerequisites

1. **Java Development Kit (JDK) 17**
   ```bash
   java -version  # Should show version 17.x
   ```

2. **Android SDK**
   - Install via Android Studio or command line tools
   - Required SDK versions: API 24-34
   - Build tools version: 34.0.0

3. **Set Environment Variables**
   ```bash
   export ANDROID_HOME=/path/to/Android/Sdk
   export PATH=$PATH:$ANDROID_HOME/tools:$ANDROID_HOME/platform-tools
   ```

## Quick Build

### Using Build Script
```bash
# Run tests only
./build.sh test

# Build APKs only
./build.sh build

# Run tests and build APKs
./build.sh all
```

### Manual Build Commands

#### 1. Run Unit Tests
```bash
./gradlew test
```
Test reports: `app/build/reports/tests/testDebugUnitTest/index.html`

#### 2. Run Instrumented Tests (requires device/emulator)
```bash
# Start emulator first
emulator -avd Your_AVD_Name

# Run tests
./gradlew connectedAndroidTest
```

#### 3. Build Debug APK
```bash
./gradlew assembleDebug
```
Output: `app/build/outputs/apk/debug/app-debug.apk`

#### 4. Build Release APK (Unsigned)
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release-unsigned.apk`

## Signed Release Build

### 1. Generate Keystore (first time only)
```bash
keytool -genkey -v -keystore desqueeze-release.keystore \
  -alias desqueeze -keyalg RSA -keysize 2048 -validity 10000
```

### 2. Create keystore.properties
```bash
cp keystore.properties.example keystore.properties
# Edit keystore.properties with your keystore details
```

### 3. Build Signed APK
```bash
./gradlew assembleRelease
```
Output: `app/build/outputs/apk/release/app-release.apk`

## Build Variants

### Debug Build
- Debuggable
- No ProGuard/R8
- Test keys signing
- Ideal for development

### Release Build
- ProGuard/R8 enabled (when configured)
- Optimized
- Requires signing
- Ready for distribution

## APK Installation

### Via ADB
```bash
# Debug APK
adb install app/build/outputs/apk/debug/app-debug.apk

# Release APK
adb install app/build/outputs/apk/release/app-release.apk
```

### Direct Transfer
1. Copy APK to device
2. Enable "Install from Unknown Sources"
3. Open APK file on device
4. Follow installation prompts

## Bundle Generation (AAB)

For Google Play Store distribution:
```bash
./gradlew bundleRelease
```
Output: `app/build/outputs/bundle/release/app-release.aab`

## Troubleshooting

### Build Failures

1. **Gradle sync issues**
   ```bash
   ./gradlew clean
   ./gradlew --refresh-dependencies
   ```

2. **SDK not found**
   - Update `local.properties` with correct SDK path
   - Or set ANDROID_HOME environment variable

3. **Out of memory**
   - Increase heap in `gradle.properties`:
   ```
   org.gradle.jvmargs=-Xmx4096m
   ```

4. **Test failures**
   - Check test reports in `app/build/reports/`
   - Run specific test: `./gradlew test --tests "*.SqueezeRatioTest"`

### Version Requirements

- **Minimum SDK:** API 24 (Android 7.0)
- **Target SDK:** API 34 (Android 14)
- **Compile SDK:** API 34
- **Java Version:** 17
- **Gradle Version:** 8.2
- **Kotlin Version:** 1.9.20

## CI/CD Integration

### GitHub Actions Example
```yaml
name: Android CI

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
    - uses: actions/checkout@v2
    - name: Set up JDK 17
      uses: actions/setup-java@v2
      with:
        java-version: '17'
        distribution: 'adopt'
    - name: Grant execute permission for gradlew
      run: chmod +x gradlew
    - name: Run tests
      run: ./gradlew test
    - name: Build APK
      run: ./gradlew assembleDebug
    - name: Upload APK
      uses: actions/upload-artifact@v2
      with:
        name: app-debug
        path: app/build/outputs/apk/debug/app-debug.apk
```

## Performance Profiling

### Build with profiling
```bash
./gradlew assembleDebug --profile
```
Report: `build/reports/profile/`

### Analyze APK size
```bash
./gradlew app:analyzeDebugApkSize
```

## Release Checklist

- [ ] Update version in `app/build.gradle.kts`
- [ ] Run all tests: `./gradlew test`
- [ ] Test on multiple devices/emulators
- [ ] Update README and documentation
- [ ] Generate signed APK/AAB
- [ ] Test signed build
- [ ] Create git tag for release
- [ ] Upload to distribution platform

## Support

For build issues, check:
1. Gradle documentation: https://gradle.org/docs/
2. Android Developer guides: https://developer.android.com/
3. Project README for app-specific details
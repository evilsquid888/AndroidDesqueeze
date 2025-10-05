#!/bin/bash

# Android Desqueeze Build Script
set -e

echo "======================================"
echo "Android Desqueeze Build Script"
echo "======================================"

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Check for Java
if ! command -v java &> /dev/null; then
    echo -e "${RED}Error: Java is not installed${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Java found${NC}"

# Function to run tests
run_tests() {
    echo ""
    echo -e "${YELLOW}Running Unit Tests...${NC}"
    ./gradlew test --console=plain || {
        echo -e "${RED}✗ Unit tests failed${NC}"
        return 1
    }
    echo -e "${GREEN}✓ Unit tests passed${NC}"

    echo ""
    echo -e "${YELLOW}Running Instrumented Tests (requires emulator/device)...${NC}"
    echo "Skipping instrumented tests (requires Android device/emulator)"
    # Uncomment to run instrumented tests:
    # ./gradlew connectedAndroidTest --console=plain || {
    #     echo -e "${RED}✗ Instrumented tests failed${NC}"
    #     return 1
    # }
    # echo -e "${GREEN}✓ Instrumented tests passed${NC}"

    return 0
}

# Function to build APK
build_apk() {
    echo ""
    echo -e "${YELLOW}Building APK...${NC}"

    # Clean previous builds
    ./gradlew clean --console=plain

    # Build debug APK
    echo "Building debug APK..."
    ./gradlew assembleDebug --console=plain || {
        echo -e "${RED}✗ Debug APK build failed${NC}"
        return 1
    }
    echo -e "${GREEN}✓ Debug APK built successfully${NC}"

    # Build release APK
    echo "Building release APK..."
    ./gradlew assembleRelease --console=plain || {
        echo -e "${RED}✗ Release APK build failed${NC}"
        return 1
    }
    echo -e "${GREEN}✓ Release APK built successfully${NC}"

    return 0
}

# Main script
case "$1" in
    test)
        run_tests
        ;;
    build)
        build_apk
        ;;
    all)
        run_tests && build_apk
        ;;
    *)
        echo "Usage: $0 {test|build|all}"
        echo "  test  - Run unit and instrumented tests"
        echo "  build - Build debug and release APKs"
        echo "  all   - Run tests and build APKs"
        exit 1
        ;;
esac

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}======================================"
    echo "Build completed successfully!"
    echo "======================================${NC}"
    echo ""
    echo "APK locations:"
    echo "  Debug:   app/build/outputs/apk/debug/app-debug.apk"
    echo "  Release: app/build/outputs/apk/release/app-release-unsigned.apk"
else
    echo ""
    echo -e "${RED}======================================"
    echo "Build failed!"
    echo "======================================${NC}"
    exit 1
fi
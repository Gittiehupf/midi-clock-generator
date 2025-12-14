#!/bin/bash

# MIDI Clock Generator - Build Script
# This script builds the APK for the MIDI Clock Generator Android app

set -e  # Exit on any error

echo "=== MIDI Clock Generator - APK Build Script ==="
echo ""

# Check if we're in the right directory
if [ ! -f "build.gradle" ]; then
    echo "Error: Please run this script from the MidiClockGenerator project directory"
    exit 1
fi

# Check for Android SDK
if [ -z "$ANDROID_HOME" ]; then
    echo "Warning: ANDROID_HOME not set. Please ensure Android SDK is installed and ANDROID_HOME is configured."
    echo "You can download Android Studio from: https://developer.android.com/studio"
    echo ""
fi

# Make gradlew executable
chmod +x gradlew

echo "Building MIDI Clock Generator APK..."
echo ""

# Clean previous builds
echo "Cleaning previous builds..."
./gradlew clean

# Build debug APK
echo "Building debug APK..."
./gradlew assembleDebug

if [ -f "app/build/outputs/apk/debug/app-debug.apk" ]; then
    echo ""
    echo "✅ Debug APK built successfully!"
    echo "📁 Location: app/build/outputs/apk/debug/app-debug.apk"
    echo "📱 Install command: adb install app/build/outputs/apk/debug/app-debug.apk"
else
    echo "❌ Debug APK build failed"
    exit 1
fi

# Build release APK (unsigned)
echo ""
echo "Building release APK (unsigned)..."
./gradlew assembleRelease

if [ -f "app/build/outputs/apk/release/app-release-unsigned.apk" ]; then
    echo ""
    echo "✅ Release APK built successfully!"
    echo "📁 Location: app/build/outputs/apk/release/app-release-unsigned.apk"
    echo ""
    echo "⚠️  Note: This APK is unsigned and cannot be installed on devices without enabling 'Install from unknown sources'"
    echo "🔧 To create a signed APK for distribution, you need to:"
    echo "   1. Create a keystore file"
    echo "   2. Configure signing in app/build.gradle"
    echo "   3. Run: ./gradlew assembleRelease"
    echo ""
    echo "📖 See README.md for detailed signing instructions"
elif [ -f "app/build/outputs/apk/release/app-release.apk" ]; then
    echo ""
    echo "✅ Release APK built successfully!"
    echo "📁 Location: app/build/outputs/apk/release/app-release.apk"
    echo ""
    echo "🎉 Your APK is ready for installation!"
else
    echo "❌ Release APK build failed"
    echo "This is normal if you haven't configured signing yet."
fi

echo ""
echo "=== Build Complete ==="
echo ""
echo "Next steps:"
echo "1. Install the APK on your Android device: adb install app/build/outputs/apk/debug/app-debug.apk"
echo "2. Connect your MIDI synthesizer via USB OTG"
echo "3. Open the app and start sending MIDI clock signals!"
echo ""
echo "For detailed usage instructions, see README.md"
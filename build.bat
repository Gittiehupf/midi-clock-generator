@echo off
REM MIDI Clock Generator - Build Script for Windows
REM This script builds the APK for the MIDI Clock Generator Android app

echo === MIDI Clock Generator - APK Build Script ===
echo.

REM Check if we're in the right directory
if not exist "build.gradle" (
    echo Error: Please run this script from the MidiClockGenerator project directory
    pause
    exit /b 1
)

REM Check for Android SDK
if "%ANDROID_HOME%"=="" (
    echo Warning: ANDROID_HOME not set. Please ensure Android SDK is installed and ANDROID_HOME is configured.
    echo You can download Android Studio from: https://developer.android.com/studio
    echo.
)

echo Building MIDI Clock Generator APK...
echo.

REM Clean previous builds
echo Cleaning previous builds...
call gradlew.bat clean

REM Build debug APK
echo Building debug APK...
call gradlew.bat assembleDebug

if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo.
    echo ✅ Debug APK built successfully!
    echo 📁 Location: app\build\outputs\apk\debug\app-debug.apk
    echo 📱 Install command: adb install app\build\outputs\apk\debug\app-debug.apk
) else (
    echo ❌ Debug APK build failed
    pause
    exit /b 1
)

REM Build release APK (unsigned)
echo.
echo Building release APK (unsigned)...
call gradlew.bat assembleRelease

if exist "app\build\outputs\apk\release\app-release-unsigned.apk" (
    echo.
    echo ✅ Release APK built successfully!
    echo 📁 Location: app\build\outputs\apk\release\app-release-unsigned.apk
    echo.
    echo ⚠️  Note: This APK is unsigned and cannot be installed on devices without enabling 'Install from unknown sources'
    echo 🔧 To create a signed APK for distribution, you need to:
    echo    1. Create a keystore file
    echo    2. Configure signing in app\build.gradle
    echo    3. Run: gradlew.bat assembleRelease
    echo.
    echo 📖 See README.md for detailed signing instructions
) else if exist "app\build\outputs\apk\release\app-release.apk" (
    echo.
    echo ✅ Release APK built successfully!
    echo 📁 Location: app\build\outputs\apk\release\app-release.apk
    echo.
    echo 🎉 Your APK is ready for installation!
) else (
    echo ❌ Release APK build failed
    echo This is normal if you haven't configured signing yet.
)

echo.
echo === Build Complete ===
echo.
echo Next steps:
echo 1. Install the APK on your Android device: adb install app\build\outputs\apk\debug\app-debug.apk
echo 2. Connect your MIDI synthesizer via USB OTG
echo 3. Open the app and start sending MIDI clock signals!
echo.
echo For detailed usage instructions, see README.md

pause
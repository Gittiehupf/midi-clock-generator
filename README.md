# MIDI Clock Generator for Android

A professional Android app that sends MIDI clock signals to synchronize your synthesizers via USB-MIDI connection. Perfect for keeping all your synths perfectly in sync!

## Features

- **Precise MIDI Clock**: Sends 24 MIDI clock pulses per quarter note (MIDI standard)
- **BPM Control**: Adjustable tempo from 30-300 BPM
- **USB-MIDI Support**: Connects to any USB-MIDI compatible synthesizer
- **Real-time Display**: Shows current BPM and clock pulse count
- **Professional Interface**: Clean, intuitive design for live performance

## What is MIDI Clock?

MIDI Clock is a synchronization signal used to keep multiple musical devices in perfect time. The clock sends 24 pulses per quarter note, allowing connected devices to maintain exact synchronization regardless of their internal timing differences.

## Hardware Requirements

- Android device with USB OTG (On-The-Go) support
- USB OTG cable/adapter
- MIDI synthesizer with USB-MIDI input
- Android 5.0 (API 21) or higher

## Installation

### Option 1: Build from Source (Recommended)

1. **Install Android Studio**:
   - Download from https://developer.android.com/studio
   - Install Android SDK and build tools

2. **Clone/Extract the project**:
   ```bash
   # If you have the source code in a git repository
   git clone <repository-url>
   cd MidiClockGenerator
   
   # Or if you have the source files, navigate to the project directory
   cd MidiClockGenerator
   ```

3. **Build the APK**:
   ```bash
   # Using Gradle wrapper (recommended)
   ./gradlew assembleRelease
   
   # Or using Android Studio:
   # 1. Open Android Studio
   # 2. File -> Open -> Select the MidiClockGenerator folder
   # 3. Build -> Generate Signed APK
   ```

4. **Install on device**:
   ```bash
   # Install the generated APK
   adb install app/build/outputs/apk/release/app-release.apk
   ```

### Option 2: Pre-built APK

If you have a pre-built APK file:
1. Enable "Install from unknown sources" in Android settings
2. Transfer the APK to your device
3. Tap the APK file to install

## Usage Instructions

### Step 1: Hardware Setup
1. Connect your Android device to your MIDI synthesizer using a USB OTG cable
2. Your synthesizer should appear as a USB-MIDI device

### Step 2: App Configuration
1. Open the MIDI Clock Generator app
2. Tap "Connect to Device" to find available MIDI devices
3. Select your synthesizer from the device list

### Step 3: Start Clock
1. Adjust BPM using the seek bar (30-300 BPM range)
2. Tap "Start Clock" to begin sending MIDI clock signals
3. Your synthesizer should now be synchronized to the app's tempo

### Step 4: Live Performance
- Use the BPM slider to adjust tempo in real-time
- Monitor the pulse counter to verify clock transmission
- Stop the clock when done

## Technical Specifications

### MIDI Implementation
- **Protocol**: MIDI 1.0 System Real-Time Messages
- **Clock Signal**: 0xF8 (248 decimal)
- **Pulse Rate**: 24 PPQ (Pulses Per Quarter Note)
- **BPM Range**: 30-300 BPM
- **Timing Accuracy**: ±1ms using Android's high-precision timers

### Supported Devices
- Any MIDI device that accepts USB-MIDI input
- Classic DIN MIDI devices (via USB-MIDI interface)
- Virtual MIDI devices
- Software synthesizers with USB-MIDI support

### Android Compatibility
- **Minimum API**: Android 5.0 (API 21)
- **Recommended**: Android 8.0+ for best performance
- **Architecture**: ARM64, ARM, x86, x86_64

## Troubleshooting

### Device Not Detected
- Ensure USB OTG is enabled on your device
- Try a different USB cable (some cables are charge-only)
- Check if your synthesizer requires specific drivers

### No MIDI Signal
- Verify USB permission is granted to the app
- Ensure your synthesizer is in MIDI receive mode
- Check synthesizer's MIDI channel settings

### Timing Issues
- Close other apps that might interfere with timing
- Use a device with sufficient processing power
- Consider using a dedicated tablet for critical timing applications

### Performance Issues
- Keep the app in the foreground during use
- Disable battery optimization for the app
- Use a device with adequate RAM and CPU

## Development

### Project Structure
```
MidiClockGenerator/
├── app/
│   ├── src/main/
│   │   ├── java/com/midimax/midiclocksync/
│   │   │   └── MainActivity.java
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   ├── values/
│   │   │   └── mipmap-*/
│   │   └── AndroidManifest.xml
│   ├── build.gradle
│   └── proguard-rules.pro
├── build.gradle
├── settings.gradle
├── gradle.properties
└── gradlew / gradlew.bat
```

### Key Components

- **MainActivity.java**: Main application logic, MIDI handling, UI management
- **MIDI Clock Generation**: Real-time pulse generation with precise timing
- **USB-MIDI Interface**: Low-level USB communication for MIDI devices
- **BPM Calculator**: Dynamic pulse interval calculation based on tempo

### Building from Source

The project uses Gradle for building. Key build commands:

```bash
# Build debug APK
./gradlew assembleDebug

# Build release APK (signed)
./gradlew assembleRelease

# Run tests
./gradlew test

# Build for specific ABI
./gradlew assembleArm64Release
```

### Customization

- **BPM Range**: Modify `MIN_BPM` and `MAX_BPM` constants in MainActivity.java
- **UI Theme**: Edit themes.xml and colors.xml
- **App Icon**: Replace icons in res/mipmap-*/ directories

## License

This project is open source. Feel free to modify and distribute according to your needs.

## Support

For technical issues or feature requests:
1. Check the troubleshooting section above
2. Verify your hardware compatibility
3. Test with different MIDI devices to isolate issues

## Contributing

Contributions are welcome! Areas for improvement:
- Additional MIDI message types (MTC, Song Position Pointer)
- MIDI file playback synchronization
- Advanced device management features
- UI/UX enhancements
- Performance optimizations

---

**MIDI Clock Generator** - Professional synchronization for your synthesizer setup!
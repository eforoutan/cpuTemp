# CPU Temperature Monitor Android App

A visually stunning Android application built with Jetpack Compose that displays real-time CPU temperature with beautiful animations and modern UI design.

## Features

- **Real-time Monitoring**: Automatically updates CPU temperature every second
- **Beautiful UI**: Modern, gradient-based design with smooth animations
- **Color-coded Display**: Temperature colors change based on CPU heat level:
  - Cool (Blue): < 30°C
  - Normal (Green): 30-40°C
  - Warm (Yellow): 40-50°C
  - Hot (Orange): 50-60°C
  - Very Hot (Deep Orange): 60-70°C
  - Critical (Red): > 70°C
- **Animated Indicators**: 
  - Smooth temperature transitions
  - Pulsing animation for high temperatures
  - Gradient circular display
  - Progress bar showing temperature range
- **Status Information**: Shows current temperature status and descriptions
- **Manual Refresh**: Tap refresh button to manually update temperature

## Setup Instructions

### Build and Run

1. Open the project in Android Studio
2. Sync Gradle files
3. Run the app on an emulator or physical device

**Note**: CPU temperature reading requires access to system thermal files. Some devices may restrict access, and temperature may not be available on all Android devices or emulators.

## Requirements

- Android Studio (latest version)
- Minimum SDK: 24 (Android 7.0)
- Target SDK: 36
- Kotlin
- Physical device recommended (emulators may not provide accurate CPU temperature)

## Technologies Used

- **Jetpack Compose**: Modern Android UI toolkit
- **Material Design 3**: Material You design system
- **Coroutines**: Asynchronous programming for real-time updates
- **ViewModel**: Architecture component for state management
- **System File Reading**: Reads from `/sys/class/thermal/` for temperature data

## Project Structure

```
app/src/main/java/com/example/weathertracker/
├── data/
│   └── CpuTemperatureReader.kt  # CPU temperature reading logic
├── ui/
│   ├── screens/
│   │   └── CpuTemperatureScreen.kt # Main UI screen
│   ├── viewmodel/
│   │   └── CpuTemperatureViewModel.kt  # State management
│   └── theme/                   # App theming
└── MainActivity.kt               # Main activity
```

## How It Works

The app reads CPU temperature from Android system thermal zone files:
- `/sys/class/thermal/thermal_zone*/temp`
- `/sys/devices/virtual/thermal/thermal_zone*/temp`
- `/sys/class/hwmon/hwmon*/temp*_input`

The app displays the maximum temperature found across all thermal zones, representing the hottest CPU core.

## UI Features

- **Dark Theme**: Beautiful dark gradient background
- **Circular Display**: Large, animated circular temperature indicator
- **Gradient Colors**: Dynamic gradients that change with temperature
- **Smooth Animations**: Spring animations for temperature changes
- **Pulse Effect**: Pulsing animation when temperature is high
- **Progress Bar**: Visual indicator showing temperature on 0-100°C scale
- **Status Cards**: Informative cards showing temperature status

## Limitations

- Temperature reading availability depends on device manufacturer and Android version
- Some devices may not expose thermal zone files
- Emulators typically don't provide real CPU temperature data
- Root access is not required, but some devices may restrict file access

## License

This project is open source and available for educational purposes.

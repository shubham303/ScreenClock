# ScreenClock

A privacy-first Android app that shows your total phone screen-on time for the day. Unlike existing digital wellbeing tools, ScreenClock respects your privacy by measuring only aggregate screen-on duration - no app tracking, no browsing data, no invasive permissions.

## Features

- **Floating Timer Overlay**: A small, always-visible timer that appears when you unlock your phone
- **Privacy-First**: No app-level tracking, no internet permission, data never leaves your device
- **Auto Screen Detection**: Automatically tracks when your screen is on/off
- **Daily Statistics**: View your screen time trends with weekly and monthly charts
- **Customizable Overlay**: Adjust size, opacity, theme, and position
- **Session History**: See detailed breakdown of each screen session
- **Data Export**: Export your data as CSV for personal analysis

## Screenshots

*Coming soon*

## Requirements

- Android 8.0 (API 26) or higher
- "Display over other apps" permission for floating timer

## Building the App

### Prerequisites

- Android Studio Hedgehog (2023.1.1) or newer
- JDK 17 (minimum JDK 11 required by Android Gradle Plugin 8.x)
- Android SDK with API 35

**Note**: Ensure your `JAVA_HOME` is set to JDK 17. You can verify with `java -version`.

### Build Steps

1. **Clone the repository**
   ```bash
   git clone https://github.com/yourusername/ScreenClock.git
   cd ScreenClock
   ```

2. **Open in Android Studio**
   - Open Android Studio
   - Select "Open an existing project"
   - Navigate to the ScreenClock directory

3. **Sync Gradle**
   - Android Studio will automatically sync Gradle dependencies
   - If not, click "Sync Project with Gradle Files" in the toolbar

4. **Build the project**
   ```bash
   ./gradlew build
   ```

5. **Run on device/emulator**
   ```bash
   ./gradlew installDebug
   ```

### Build Variants

- **debug**: Development build with debugging enabled
- **release**: Optimized build with ProGuard minification

## Project Structure

```
ScreenClock/
├── app/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/com/screenclock/
│   │   │   │   ├── data/
│   │   │   │   │   ├── database/      # Room database, DAOs
│   │   │   │   │   ├── repository/    # Data repositories
│   │   │   │   │   └── model/         # Data models
│   │   │   │   ├── service/           # Foreground timer service
│   │   │   │   ├── receiver/          # Broadcast receivers
│   │   │   │   ├── ui/
│   │   │   │   │   ├── screens/       # Compose screens
│   │   │   │   │   ├── components/    # Reusable UI components
│   │   │   │   │   ├── overlay/       # Floating timer overlay
│   │   │   │   │   └── theme/         # Material 3 theme
│   │   │   │   ├── viewmodel/         # ViewModels
│   │   │   │   └── util/              # Utility functions
│   │   │   └── res/                   # Resources
│   │   ├── test/                      # Unit tests
│   │   └── androidTest/               # Instrumentation tests
│   └── build.gradle.kts
├── build.gradle.kts
├── settings.gradle.kts
└── gradle.properties
```

## Architecture

ScreenClock follows the **MVVM (Model-View-ViewModel)** architecture pattern with a clean separation of concerns:

- **Model**: Room database entities and repositories
- **View**: Jetpack Compose UI and XML overlay
- **ViewModel**: State management and business logic

### Key Components

| Component | Description |
|-----------|-------------|
| `TimerService` | Foreground service that tracks screen time |
| `ScreenStateReceiver` | Listens for screen on/off events |
| `OverlayManager` | Manages the floating timer overlay |
| `SessionRepository` | Handles session data persistence |
| `DashboardViewModel` | Provides data for the main dashboard |

## Permissions

ScreenClock requests only the minimum permissions necessary:

| Permission | Purpose |
|------------|---------|
| `SYSTEM_ALERT_WINDOW` | Display floating timer overlay |
| `FOREGROUND_SERVICE` | Keep timer running in background |
| `RECEIVE_BOOT_COMPLETED` | Restart service after reboot |
| `POST_NOTIFICATIONS` | Show service notification (Android 13+) |

**NOT requested**: Internet, Usage Stats, Accessibility Service, Location, Contacts, or any other sensitive permissions.

## Technology Stack

- **Language**: Kotlin
- **UI Framework**: Jetpack Compose + XML (overlay)
- **Database**: Room (SQLite)
- **Architecture**: MVVM with Repository pattern
- **Charts**: Vico
- **Preferences**: DataStore
- **Async**: Kotlin Coroutines & Flow

## Running Tests

### Unit Tests
```bash
./gradlew test
```

### Instrumentation Tests
```bash
./gradlew connectedAndroidTest
```

### Test Coverage
```bash
./gradlew jacocoTestReport
```

## Contributing

1. Fork the repository
2. Create a feature branch (`git checkout -b feature/amazing-feature`)
3. Commit your changes (`git commit -m 'Add amazing feature'`)
4. Push to the branch (`git push origin feature/amazing-feature`)
5. Open a Pull Request

## Privacy Policy

ScreenClock is designed with privacy as a core principle:

- **No Internet Permission**: Your data physically cannot leave your device
- **No App Tracking**: We only know if your screen is on or off, not what you're doing
- **No Analytics**: No Firebase, no crash reporting, no tracking SDKs
- **Local Storage Only**: All data stored in local SQLite database
- **Export Anytime**: Export your data as CSV whenever you want
- **Delete Anytime**: Clear all data from settings

## License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## Acknowledgments

- Material Design 3 for the design system
- Vico for beautiful charts
- The Android Jetpack team for Compose and Room

## Version History

- **1.0** - Initial release
  - Floating timer overlay
  - Daily/weekly/monthly statistics
  - Session history
  - Customizable appearance

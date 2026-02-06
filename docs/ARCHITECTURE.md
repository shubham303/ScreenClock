# ScreenClock Architecture

This document describes the technical architecture of ScreenClock.

## Overview

ScreenClock is built using modern Android development practices with a focus on:
- Clean architecture with clear separation of concerns
- Reactive data flow using Kotlin Coroutines and Flow
- Testability through dependency injection patterns
- Battery efficiency through careful service design

## Architecture Diagram

```
┌─────────────────────────────────────────────────────────────────┐
│                           UI Layer                               │
│  ┌──────────────────┐  ┌──────────────────┐  ┌───────────────┐  │
│  │  Compose Screens │  │   XML Overlay    │  │  Navigation   │  │
│  │  (Dashboard,     │  │  (Timer Badge)   │  │   (NavHost)   │  │
│  │   Statistics)    │  │                  │  │               │  │
│  └────────┬─────────┘  └────────┬─────────┘  └───────────────┘  │
│           │                     │                                │
│           ▼                     ▼                                │
│  ┌──────────────────────────────────────────────────────────┐   │
│  │                      ViewModels                           │   │
│  │  DashboardViewModel │ DayDetailViewModel │ SettingsVM    │   │
│  └────────────────────────────┬─────────────────────────────┘   │
└───────────────────────────────┼─────────────────────────────────┘
                                │
┌───────────────────────────────┼─────────────────────────────────┐
│                        Domain Layer                              │
│                               │                                  │
│  ┌────────────────────────────▼─────────────────────────────┐   │
│  │                     Repositories                          │   │
│  │     SessionRepository    │    PreferencesRepository      │   │
│  └────────────────────────────┬─────────────────────────────┘   │
└───────────────────────────────┼─────────────────────────────────┘
                                │
┌───────────────────────────────┼─────────────────────────────────┐
│                         Data Layer                               │
│                               │                                  │
│  ┌────────────────────────────▼─────────────────────────────┐   │
│  │   Room Database    │    DataStore    │    Service        │   │
│  │   (Sessions,       │   (Preferences) │   (TimerService)  │   │
│  │    Summaries)      │                 │                   │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
                                │
┌───────────────────────────────┼─────────────────────────────────┐
│                        System Layer                              │
│                               │                                  │
│  ┌────────────────────────────▼─────────────────────────────┐   │
│  │  BroadcastReceivers  │  WindowManager  │  Notifications  │   │
│  │  (Screen Events,     │  (Overlay)      │  (Foreground    │   │
│  │   Boot Completed)    │                 │   Service)      │   │
│  └──────────────────────────────────────────────────────────┘   │
└─────────────────────────────────────────────────────────────────┘
```

## Component Details

### 1. UI Layer

#### Jetpack Compose Screens
- **DashboardScreen**: Main screen showing today's summary and weekly chart
- **DayDetailScreen**: Detailed view of a specific day with hourly breakdown
- **StatisticsScreen**: Long-term trends and averages
- **SettingsScreen**: App configuration

#### Floating Overlay (XML)
The overlay uses traditional XML View instead of Compose because:
- WindowManager overlays have better stability with XML
- Lower memory footprint for always-visible element
- Simpler touch handling for drag gestures

### 2. ViewModel Layer

ViewModels manage UI state using StateFlow and handle:
- Data transformation from repositories
- Timer state management
- User interaction responses

```kotlin
class DashboardViewModel : ViewModel() {
    val todaySummary: StateFlow<DailySummary>
    val weeklyData: StateFlow<List<DailySummary>>
    val currentSessionDuration: StateFlow<Long>
}
```

### 3. Repository Layer

Repositories abstract data sources and provide a clean API:

```kotlin
class SessionRepository(
    private val sessionDao: SessionDao,
    private val summaryDao: DailySummaryDao
) {
    suspend fun startSession(): Session
    suspend fun endSession(): Session?
    fun getTodaySummary(): Flow<DailySummary>
}
```

### 4. Data Layer

#### Room Database
- **Session**: Individual screen-on periods
- **DailySummary**: Aggregated daily statistics

#### DataStore
- User preferences (overlay settings, goals, etc.)

### 5. Service Layer

#### TimerService (Foreground Service)
The core of ScreenClock's functionality:

```kotlin
class TimerService : Service() {
    // Lifecycle
    onCreate()      // Initialize resources
    onStartCommand() // Handle start intents
    onDestroy()     // Cleanup

    // Timer operations
    startTimer()    // Begin new session
    pauseTimer()    // Screen off, pause

    // Overlay management
    showOverlay()   // Display floating timer
    updateOverlay() // Refresh time display
}
```

**Key Design Decisions:**
- Uses `START_STICKY` to restart if killed
- Updates overlay using `Handler.postDelayed()` (no wake lock)
- Minimal work when screen is off (paused state)

### 6. Broadcast Receivers

#### ScreenStateReceiver
```kotlin
// Registered intents
ACTION_SCREEN_ON   → Start session if user present
ACTION_SCREEN_OFF  → End session
ACTION_USER_PRESENT → Confirm device unlocked
```

#### BootCompletedReceiver
```kotlin
// Registered intent
BOOT_COMPLETED → Restart TimerService
```

## Data Flow

### Screen On Event
```
System Broadcast (SCREEN_ON)
    │
    ▼
ScreenStateReceiver
    │
    ▼
TimerService.startTimer()
    │
    ├──▶ SessionRepository.startSession()
    │         │
    │         ▼
    │    Room: INSERT session
    │
    └──▶ OverlayManager.show()
              │
              ▼
         WindowManager.addView()
```

### Screen Off Event
```
System Broadcast (SCREEN_OFF)
    │
    ▼
ScreenStateReceiver
    │
    ▼
TimerService.pauseTimer()
    │
    ├──▶ SessionRepository.endSession()
    │         │
    │         ├──▶ Room: UPDATE session
    │         │
    │         └──▶ Room: UPDATE daily_summary
    │
    └──▶ OverlayManager.hide()
```

## Database Schema

### Sessions Table
```sql
CREATE TABLE sessions (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    start_time INTEGER NOT NULL,
    end_time INTEGER,
    duration_ms INTEGER DEFAULT 0,
    date TEXT NOT NULL
);
CREATE INDEX idx_sessions_date ON sessions(date);
```

### Daily Summaries Table
```sql
CREATE TABLE daily_summaries (
    date TEXT PRIMARY KEY,
    total_duration_ms INTEGER DEFAULT 0,
    session_count INTEGER DEFAULT 0,
    longest_session_ms INTEGER DEFAULT 0,
    first_session_start INTEGER,
    last_session_end INTEGER
);
```

## Battery Optimization

ScreenClock is designed to have minimal battery impact:

1. **No Wake Locks**: Timer updates use `Handler.postDelayed()`, not wake locks
2. **Idle When Off**: Service does almost nothing when screen is off
3. **No Network**: Zero network calls = zero radio usage
4. **Efficient Overlay**: UI updates limited to once per second
5. **Lazy Loading**: Data loaded on-demand in ViewModels

## Testing Strategy

### Unit Tests
- Repository logic
- ViewModel state management
- Time formatting utilities

### Integration Tests
- Database operations
- Repository + Database integration

### UI Tests
- Compose screen navigation
- User interactions

## Security Considerations

1. **No Internet Permission**: Data cannot be exfiltrated
2. **Local Storage Only**: SQLite database in app's private directory
3. **No External Dependencies**: No analytics or crash reporting SDKs
4. **Minimal Permissions**: Only what's strictly necessary

package com.screenclock.data.model

/**
 * User preferences for the app.
 */
data class UserPreferences(
    val overlayEnabled: Boolean = true,
    val overlaySize: OverlaySize = OverlaySize.MEDIUM,
    val overlayOpacity: Float = 0.75f,
    val overlayTheme: OverlayTheme = OverlayTheme.DARK,
    val dailyGoalMs: Long? = null, // null means no goal set
    val dayResetHour: Int = 0, // 0 = midnight
    val notificationStyle: NotificationStyle = NotificationStyle.MINIMAL,
    val sessionRetentionDays: Int = 90,
    val hasCompletedOnboarding: Boolean = false,
    val overlayX: Int = 0,
    val overlayY: Int = 100
)

enum class OverlaySize(val scaleFactor: Float) {
    SMALL(0.75f),
    MEDIUM(1.0f),
    LARGE(1.25f)
}

enum class OverlayTheme {
    DARK,
    LIGHT,
    AUTO
}

enum class NotificationStyle {
    MINIMAL,
    DETAILED
}

package com.screenclock.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.screenclock.data.model.NotificationStyle
import com.screenclock.data.model.OverlaySize
import com.screenclock.data.model.OverlayTheme
import com.screenclock.data.model.UserPreferences
import com.screenclock.data.repository.PreferencesRepository
import com.screenclock.data.repository.SessionRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val preferencesRepository: PreferencesRepository,
    private val sessionRepository: SessionRepository
) : ViewModel() {

    val preferences: StateFlow<UserPreferences> = preferencesRepository.preferences
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = UserPreferences()
        )

    fun updateOverlayEnabled(enabled: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateOverlayEnabled(enabled)
        }
    }

    fun updateOverlaySize(size: OverlaySize) {
        viewModelScope.launch {
            preferencesRepository.updateOverlaySize(size)
        }
    }

    fun updateOverlayOpacity(opacity: Float) {
        viewModelScope.launch {
            preferencesRepository.updateOverlayOpacity(opacity)
        }
    }

    fun updateOverlayTheme(theme: OverlayTheme) {
        viewModelScope.launch {
            preferencesRepository.updateOverlayTheme(theme)
        }
    }

    fun updateDailyGoal(goalMs: Long?) {
        viewModelScope.launch {
            preferencesRepository.updateDailyGoal(goalMs)
        }
    }

    fun updateDayResetTime(hour: Int) {
        viewModelScope.launch {
            preferencesRepository.updateDayResetHour(hour)
        }
    }

    fun updateNotificationStyle(style: NotificationStyle) {
        viewModelScope.launch {
            preferencesRepository.updateNotificationStyle(style)
        }
    }

    fun updateSessionRetention(days: Int) {
        viewModelScope.launch {
            preferencesRepository.updateSessionRetentionDays(days)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            sessionRepository.clearAllData()
        }
    }

    class Factory(
        private val preferencesRepository: PreferencesRepository,
        private val sessionRepository: SessionRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(SettingsViewModel::class.java)) {
                return SettingsViewModel(preferencesRepository, sessionRepository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class")
        }
    }
}

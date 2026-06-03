package com.codeway.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val isDarkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val appVersion: String = "1.0.0",
    val userName: String = "Usuario Demo",
    val userEmail: String = "demo@codeway.com",
    val selectedLanguage: AppLanguage = AppLanguage.SYSTEM,
    val isDevMode: Boolean = false,
    val devModeClickCount: Int = 0
)

enum class AppLanguage(val code: String?, val displayName: String) {
    SYSTEM(null, "Sistema"),
    SPANISH("es", "Español"),
    ENGLISH("en", "English")
}

sealed interface SettingsEvent {
    data class ToggleDarkMode(val enabled: Boolean) : SettingsEvent
    data class ToggleNotifications(val enabled: Boolean) : SettingsEvent
    data class LanguageSelected(val language: AppLanguage) : SettingsEvent
    data object LogoutClicked : SettingsEvent
    data object ClearCacheClicked : SettingsEvent
    data object VersionClicked : SettingsEvent
    data object NavigateToDevTools : SettingsEvent
}

@HiltViewModel
class SettingsViewModel @Inject constructor() : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    private val _logoutEvent = MutableStateFlow(false)
    val logoutEvent: StateFlow<Boolean> = _logoutEvent.asStateFlow()

    private val _navigateToDevTools = MutableStateFlow(false)
    val navigateToDevTools: StateFlow<Boolean> = _navigateToDevTools.asStateFlow()

    companion object {
        private const val DEV_MODE_TAP_COUNT = 7
    }

    fun onEvent(event: SettingsEvent) {
        when (event) {
            is SettingsEvent.ToggleDarkMode -> {
                _uiState.update { it.copy(isDarkMode = event.enabled) }
                // TODO: Save to DataStore
            }
            is SettingsEvent.ToggleNotifications -> {
                _uiState.update { it.copy(notificationsEnabled = event.enabled) }
                // TODO: Save to DataStore
            }
            is SettingsEvent.LanguageSelected -> {
                _uiState.update { it.copy(selectedLanguage = event.language) }
                // TODO: Apply locale change via AppCompatDelegate or custom mechanism
            }
            is SettingsEvent.LogoutClicked -> logout()
            is SettingsEvent.ClearCacheClicked -> clearCache()
            is SettingsEvent.VersionClicked -> handleVersionClick()
            is SettingsEvent.NavigateToDevTools -> {
                _navigateToDevTools.value = true
            }
        }
    }

    fun onDevToolsNavigated() {
        _navigateToDevTools.value = false
    }

    private fun handleVersionClick() {
        val newCount = _uiState.value.devModeClickCount + 1
        if (newCount >= DEV_MODE_TAP_COUNT) {
            _uiState.update { it.copy(isDevMode = true, devModeClickCount = 0) }
        } else {
            _uiState.update { it.copy(devModeClickCount = newCount) }
        }
    }

    private fun logout() {
        viewModelScope.launch {
            // TODO: Clear session, Firebase signOut, etc.
            _logoutEvent.value = true
        }
    }

    private fun clearCache() {
        viewModelScope.launch {
            // TODO: Clear database and cache
        }
    }
}

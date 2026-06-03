package com.codeway.feature.devtools

import android.os.Build
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.codeway.core.logging.AppLogger
import com.codeway.core.logging.model.LogCategory
import com.codeway.core.logging.model.LogEntry
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DevToolsUiState(
    val apiLogs: List<LogEntry> = emptyList(),
    val notificationLogs: List<LogEntry> = emptyList(),
    val crashLogs: List<LogEntry> = emptyList(),
    val generalLogs: List<LogEntry> = emptyList(),
    val selectedTab: DevToolsTab = DevToolsTab.API,
    val environment: String = "",
    val baseUrl: String = "",
    val appVersion: String = "",
    val deviceInfo: String = "",
    val exportedLogs: String? = null
)

enum class DevToolsTab {
    API, NOTIFICATIONS, CRASHES, GENERAL
}

sealed interface DevToolsEvent {
    data class TabSelected(val tab: DevToolsTab) : DevToolsEvent
    data object ClearCurrentLogs : DevToolsEvent
    data object ClearAllLogs : DevToolsEvent
    data object ExportLogs : DevToolsEvent
    data object DismissExport : DevToolsEvent
}

@HiltViewModel
class DevToolsViewModel @Inject constructor(
    private val appLogger: AppLogger
) : ViewModel() {

    private val _uiState = MutableStateFlow(DevToolsUiState())
    val uiState: StateFlow<DevToolsUiState> = _uiState.asStateFlow()

    init {
        loadDeviceInfo()
        observeLogs()
    }

    fun onEvent(event: DevToolsEvent) {
        when (event) {
            is DevToolsEvent.TabSelected -> {
                _uiState.update { it.copy(selectedTab = event.tab) }
            }
            is DevToolsEvent.ClearCurrentLogs -> clearCurrentTab()
            is DevToolsEvent.ClearAllLogs -> {
                appLogger.clearLogs()
            }
            is DevToolsEvent.ExportLogs -> {
                val exported = appLogger.exportLogs()
                _uiState.update { it.copy(exportedLogs = exported) }
            }
            is DevToolsEvent.DismissExport -> {
                _uiState.update { it.copy(exportedLogs = null) }
            }
        }
    }

    private fun observeLogs() {
        viewModelScope.launch {
            appLogger.logs.collect { allLogs ->
                _uiState.update { state ->
                    state.copy(
                        apiLogs = allLogs.filter { it.category == LogCategory.API },
                        notificationLogs = allLogs.filter { it.category == LogCategory.NOTIFICATION },
                        crashLogs = allLogs.filter { it.category == LogCategory.CRASH },
                        generalLogs = allLogs.filter {
                            it.category == LogCategory.GENERAL ||
                                    it.category == LogCategory.DATABASE ||
                                    it.category == LogCategory.AUTH ||
                                    it.category == LogCategory.NAVIGATION
                        }
                    )
                }
            }
        }
    }

    private fun loadDeviceInfo() {
        val deviceInfo = buildString {
            appendLine("Device: ${Build.MANUFACTURER} ${Build.MODEL}")
            appendLine("Android: ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})")
            appendLine("ABI: ${Build.SUPPORTED_ABIS.joinToString()}")
        }

        _uiState.update {
            it.copy(
                deviceInfo = deviceInfo,
                // These will be set from BuildConfig in the actual app
                environment = "DEV", // TODO: Inject from BuildConfig
                baseUrl = "https://api-dev.example.com/v1/",
                appVersion = "1.0.0-dev"
            )
        }
    }

    private fun clearCurrentTab() {
        val category = when (_uiState.value.selectedTab) {
            DevToolsTab.API -> LogCategory.API
            DevToolsTab.NOTIFICATIONS -> LogCategory.NOTIFICATION
            DevToolsTab.CRASHES -> LogCategory.CRASH
            DevToolsTab.GENERAL -> LogCategory.GENERAL
        }
        appLogger.clearLogsByCategory(category)
    }
}

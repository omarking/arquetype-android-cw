package com.codeway.core.logging

import com.codeway.core.logging.model.LogCategory
import com.codeway.core.logging.model.LogEntry
import com.codeway.core.logging.model.LogLevel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Centralized application logger that:
 * 1. Logs to Timber (standard Android logging)
 * 2. Stores entries in-memory for DevTools visualization
 *
 * Automatically integrates with all core modules.
 * Max entries are capped to prevent memory issues.
 */
@Singleton
class AppLogger @Inject constructor() {

    private val _logs = MutableStateFlow<List<LogEntry>>(emptyList())
    val logs: Flow<List<LogEntry>> = _logs.asStateFlow()

    companion object {
        private const val MAX_LOG_ENTRIES = 500
    }

    // ──── Public API ────

    fun api(tag: String, message: String, details: String? = null) {
        log(LogCategory.API, LogLevel.INFO, tag, message, details)
    }

    fun apiError(tag: String, message: String, details: String? = null) {
        log(LogCategory.API, LogLevel.ERROR, tag, message, details)
    }

    fun notification(tag: String, message: String, details: String? = null) {
        log(LogCategory.NOTIFICATION, LogLevel.INFO, tag, message, details)
    }

    fun crash(tag: String, message: String, throwable: Throwable? = null) {
        log(LogCategory.CRASH, LogLevel.ERROR, tag, message, throwable?.stackTraceToString())
    }

    fun database(tag: String, message: String, details: String? = null) {
        log(LogCategory.DATABASE, LogLevel.DEBUG, tag, message, details)
    }

    fun auth(tag: String, message: String, details: String? = null) {
        log(LogCategory.AUTH, LogLevel.INFO, tag, message, details)
    }

    fun navigation(tag: String, message: String) {
        log(LogCategory.NAVIGATION, LogLevel.DEBUG, tag, message, null)
    }

    fun d(tag: String, message: String, details: String? = null) {
        log(LogCategory.GENERAL, LogLevel.DEBUG, tag, message, details)
    }

    fun i(tag: String, message: String, details: String? = null) {
        log(LogCategory.GENERAL, LogLevel.INFO, tag, message, details)
    }

    fun w(tag: String, message: String, details: String? = null) {
        log(LogCategory.GENERAL, LogLevel.WARNING, tag, message, details)
    }

    fun e(tag: String, message: String, throwable: Throwable? = null) {
        log(LogCategory.GENERAL, LogLevel.ERROR, tag, message, throwable?.stackTraceToString())
    }

    // ──── Query Methods ────

    fun getLogsByCategory(category: LogCategory): Flow<List<LogEntry>> =
        _logs.map { entries -> entries.filter { it.category == category } }

    fun getApiLogs(): Flow<List<LogEntry>> = getLogsByCategory(LogCategory.API)
    fun getNotificationLogs(): Flow<List<LogEntry>> = getLogsByCategory(LogCategory.NOTIFICATION)
    fun getCrashLogs(): Flow<List<LogEntry>> = getLogsByCategory(LogCategory.CRASH)

    fun clearLogs() {
        _logs.value = emptyList()
    }

    fun clearLogsByCategory(category: LogCategory) {
        _logs.value = _logs.value.filter { it.category != category }
    }

    fun exportLogs(): String {
        return _logs.value.joinToString("\n") { entry ->
            "[${formatTimestamp(entry.timestamp)}] [${entry.level}] [${entry.category}] ${entry.tag}: ${entry.message}" +
                    (entry.details?.let { "\n  → $it" } ?: "")
        }
    }

    // ──── Internal ────

    private fun log(
        category: LogCategory,
        level: LogLevel,
        tag: String,
        message: String,
        details: String?
    ) {
        // Log to Timber
        when (level) {
            LogLevel.DEBUG -> Timber.tag(tag).d(message)
            LogLevel.INFO -> Timber.tag(tag).i(message)
            LogLevel.WARNING -> Timber.tag(tag).w(message)
            LogLevel.ERROR -> Timber.tag(tag).e(message)
        }

        // Store in-memory
        val entry = LogEntry(
            category = category,
            level = level,
            tag = tag,
            message = message,
            details = details
        )

        _logs.value = (_logs.value + entry).takeLast(MAX_LOG_ENTRIES)
    }

    private fun formatTimestamp(timestamp: Long): String {
        val sdf = java.text.SimpleDateFormat("HH:mm:ss.SSS", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(timestamp))
    }
}

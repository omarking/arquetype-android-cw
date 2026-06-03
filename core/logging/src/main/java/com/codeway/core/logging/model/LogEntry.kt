package com.codeway.core.logging.model

/**
 * Represents a single log entry stored in-memory for DevTools inspection.
 */
data class LogEntry(
    val id: Long = System.currentTimeMillis(),
    val timestamp: Long = System.currentTimeMillis(),
    val category: LogCategory,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val details: String? = null
)

enum class LogCategory {
    API,
    NOTIFICATION,
    CRASH,
    GENERAL,
    DATABASE,
    AUTH,
    NAVIGATION
}

enum class LogLevel {
    DEBUG,
    INFO,
    WARNING,
    ERROR
}

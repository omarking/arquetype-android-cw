package com.codeway.feature.devtools

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Api
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.codeway.core.logging.model.LogEntry
import com.codeway.core.logging.model.LogLevel
import com.codeway.core.ui.R
import com.codeway.core.ui.components.CodewayTopBar
import com.codeway.core.ui.components.EmptyState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DevToolsScreen(
    onBack: () -> Unit,
    viewModel: DevToolsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            CodewayTopBar(
                title = stringResource(R.string.devtools_title),
                onBack = onBack,
                actions = {
                    IconButton(onClick = { viewModel.onEvent(DevToolsEvent.ExportLogs) }) {
                        Icon(Icons.Default.Share, contentDescription = stringResource(R.string.devtools_export_logs))
                    }
                    IconButton(onClick = { viewModel.onEvent(DevToolsEvent.ClearCurrentLogs) }) {
                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.devtools_clear_logs))
                    }
                }
            )
        }
    ) { padding ->
        DevToolsContent(
            uiState = uiState,
            onEvent = viewModel::onEvent,
            modifier = Modifier.padding(padding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DevToolsContent(
    uiState: DevToolsUiState,
    onEvent: (DevToolsEvent) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxSize()) {
        // Environment Info Card
        EnvironmentInfoCard(
            environment = uiState.environment,
            baseUrl = uiState.baseUrl,
            appVersion = uiState.appVersion,
            deviceInfo = uiState.deviceInfo
        )

        // Tabs
        PrimaryTabRow(
            selectedTabIndex = uiState.selectedTab.ordinal
        ) {
            DevToolsTab.entries.forEach { tab ->
                Tab(
                    selected = uiState.selectedTab == tab,
                    onClick = { onEvent(DevToolsEvent.TabSelected(tab)) },
                    text = { Text(tab.toLabel(), maxLines = 1, overflow = TextOverflow.Ellipsis) },
                    icon = {
                        Icon(
                            imageVector = when (tab) {
                                DevToolsTab.API -> Icons.Default.Api
                                DevToolsTab.NOTIFICATIONS -> Icons.Default.Notifications
                                DevToolsTab.CRASHES -> Icons.Default.BugReport
                                DevToolsTab.GENERAL -> Icons.Default.Info
                            },
                            contentDescription = null
                        )
                    }
                )
            }
        }

        // Log List
        val currentLogs = when (uiState.selectedTab) {
            DevToolsTab.API -> uiState.apiLogs
            DevToolsTab.NOTIFICATIONS -> uiState.notificationLogs
            DevToolsTab.CRASHES -> uiState.crashLogs
            DevToolsTab.GENERAL -> uiState.generalLogs
        }

        if (currentLogs.isEmpty()) {
            EmptyState(
                title = stringResource(R.string.devtools_no_logs),
                icon = Icons.Default.Info
            )
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(8.dp)
            ) {
                items(
                    items = currentLogs.reversed(),
                    key = { it.id }
                ) { entry ->
                    LogEntryCard(entry = entry)
                }
            }
        }
    }
}

@Composable
private fun EnvironmentInfoCard(
    environment: String,
    baseUrl: String,
    appVersion: String,
    deviceInfo: String
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f)
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Info,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "$environment • v$appVersion",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = baseUrl,
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}

@Composable
private fun LogEntryCard(
    entry: LogEntry,
    modifier: Modifier = Modifier
) {
    val levelColor = when (entry.level) {
        LogLevel.DEBUG -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
        LogLevel.INFO -> MaterialTheme.colorScheme.primary
        LogLevel.WARNING -> MaterialTheme.colorScheme.tertiary
        LogLevel.ERROR -> MaterialTheme.colorScheme.error
    }

    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier.padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "[${entry.level.name}]",
                    style = MaterialTheme.typography.labelSmall,
                    fontFamily = FontFamily.Monospace,
                    color = levelColor
                )
                Text(
                    text = formatTime(entry.timestamp),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                )
            }

            Spacer(modifier = Modifier.height(2.dp))

            Text(
                text = "${entry.tag}: ${entry.message}",
                style = MaterialTheme.typography.bodySmall,
                fontFamily = FontFamily.Monospace,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )

            entry.details?.let { details ->
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = details,
                    style = MaterialTheme.typography.bodySmall,
                    fontFamily = FontFamily.Monospace,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                    maxLines = 5,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

private fun DevToolsTab.toLabel(): String = when (this) {
    DevToolsTab.API -> "API"
    DevToolsTab.NOTIFICATIONS -> "Notif."
    DevToolsTab.CRASHES -> "Crashes"
    DevToolsTab.GENERAL -> "General"
}

private fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}

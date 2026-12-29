package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AlertEventUi
import com.example.data.model.AlertSeverity
import com.example.data.model.AppLanguage
import com.example.data.model.Formatters
import com.example.data.model.UsagePeriod
import com.example.ui.components.AppBreakdownBars
import com.example.ui.components.ConsumptionLineChart
import com.example.ui.components.DeviceTypeDonutChart
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlowCard
import com.example.ui.components.PeriodSegmentedControl
import com.example.ui.components.RelativeTimeText
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun AnalyticsScreen(
    uiState: NetShieldUiState,
    countdownNowMs: StateFlow<Long>,
    onSelectPeriod: (UsagePeriod) -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenDevice: (String) -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.analyticsTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = strings.analyticsSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val isDark = NetShieldThemeExt.tokens.isDark
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("analytics_theme_toggle"),
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = strings.toggleThemeCd,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        item {
            PeriodSegmentedControl(
                selected = uiState.selectedPeriod,
                onSelect = onSelectPeriod,
            )
        }

        // Consumption trend line chart
        item {
            GlowCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${strings.analyticsTimeline} (${uiState.selectedPeriod.label(lang)})",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = Formatters.formatData(uiState.totalUsageMb),
                        style = NetShieldThemeExt.tokens.metricMediumStyle,
                        color = if (NetShieldThemeExt.tokens.isWireframe) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                ConsumptionLineChart(points = uiState.history)
            }
        }

        // App breakdown across whole network
        item {
            GlowCard {
                Text(
                    text = strings.analyticsTopApps,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (uiState.networkAppBreakdown.isEmpty()) {
                    Text(
                        text = strings.chartNoAppData,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    AppBreakdownBars(items = uiState.networkAppBreakdown)
                }
            }
        }

        // Breakdown by device type
        item {
            GlowCard {
                Text(
                    text = strings.analyticsByDeviceType,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Spacer(modifier = Modifier.height(14.dp))
                if (uiState.deviceTypeBreakdown.isEmpty()) {
                    Text(
                        text = strings.analyticsNoQuotaData,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                } else {
                    DeviceTypeDonutChart(items = uiState.deviceTypeBreakdown)
                }
            }
        }

        // Alert Events Log
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = strings.analyticsAlertsLog,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (uiState.unreadAlertsCount > 0) {
                    TextButton(onClick = onMarkAllRead) {
                        Icon(Icons.Rounded.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.size(4.dp))
                        Text(strings.analyticsMarkAllRead)
                    }
                }
            }
        }

        if (uiState.alerts.isEmpty()) {
            item {
                EmptyStateView(
                    title = strings.analyticsNoAlerts,
                    subtitle = if (isAr) "ستظهر هنا تنبيهات 80% وأحداث الفصل التلقائي عند 100%." else "80% quota warnings and 100% auto-lock events appear here.",
                    icon = Icons.Rounded.CheckCircle,
                )
            }
        } else {
            items(uiState.alerts, key = { "alert_${it.id}" }, contentType = { "alert_row" }) { alert ->
                AlertEventRow(
                    alert = alert,
                    countdownNowMs = countdownNowMs,
                    onClick = { onOpenDevice(alert.deviceMac) },
                )
            }
        }
    }
}

@Composable
private fun AlertEventRow(
    alert: AlertEventUi,
    countdownNowMs: StateFlow<Long>,
    onClick: () -> Unit,
) {
    val statusColors = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val (color, container, icon) = when (alert.severity) {
        AlertSeverity.CRITICAL -> Triple(statusColors.danger, statusColors.dangerContainer, Icons.Rounded.Lock)
        AlertSeverity.WARNING -> Triple(statusColors.warning, statusColors.warningContainer, Icons.Rounded.WarningAmber)
        AlertSeverity.INFO -> Triple(
            if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
            statusColors.cyanContainer,
            Icons.Rounded.Info,
        )
    }

    GlowCard(
        onClick = onClick,
        borderColor = if (!alert.isRead && !tokens.isWireframe) color.copy(alpha = 0.55f)
        else if (!alert.isRead && alert.severity == AlertSeverity.CRITICAL) color.copy(alpha = 0.45f)
        else MaterialTheme.colorScheme.outline,
        cornerRadius = if (tokens.isWireframe) tokens.cardCornerRadius else 16.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(if (tokens.isWireframe) tokens.iconTileCornerRadius else 10.dp))
                    .background(if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer else container)
                    .border(
                        1.dp,
                        if (tokens.isWireframe) MaterialTheme.colorScheme.outline else color.copy(alpha = 0.4f),
                        RoundedCornerShape(if (tokens.isWireframe) tokens.iconTileCornerRadius else 10.dp),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(20.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = alert.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    if (!alert.isRead) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(color),
                        )
                    }
                }
                Text(
                    text = alert.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                RelativeTimeText(
                    timestampEpochMs = alert.timestampEpochMs,
                    nowFlow = countdownNowMs,
                )
            }
        }
    }
}

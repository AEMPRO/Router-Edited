package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SignalWifi4Bar
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccessStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.DeviceUiModel
import com.example.data.model.Formatters
import com.example.data.model.UsagePeriod
import com.example.ui.components.AlertBanner
import com.example.ui.components.BlockOptionsBottomSheet
import com.example.ui.components.CountdownTimerText
import com.example.ui.components.DeviceTypeBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlowCard
import com.example.ui.components.PeriodSegmentedControl
import com.example.ui.components.QuotaProgressBar
import com.example.ui.components.StatusPill
import com.example.ui.components.deviceStatusColor
import com.example.ui.components.deviceStatusContainer
import com.example.ui.components.deviceStatusIcon
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.DeviceFilter
import com.example.ui.viewmodel.NetShieldUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun DevicesScreen(
    uiState: NetShieldUiState,
    countdownNowMs: StateFlow<Long>,
    onSelectPeriod: (UsagePeriod) -> Unit,
    onSelectFilter: (DeviceFilter) -> Unit,
    onSearchChange: (String) -> Unit,
    onOpenDevice: (String) -> Unit,
    onBlockPermanent: (String) -> Unit,
    onBlockTimed: (String, Int) -> Unit,
    onBlockPeriod: (String, Long, Long) -> Unit,
    onRestoreDevice: (String) -> Unit,
    onRefresh: () -> Unit,
    onOpenSettings: () -> Unit,
    onToggleTheme: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var sheetTarget by remember { mutableStateOf<DeviceUiModel?>(null) }
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC

    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.devicesTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Text(
                        text = if (isAr) {
                            "${uiState.onlineCount} متصل الآن من أصل ${uiState.devices.size} جهاز"
                        } else {
                            "${uiState.onlineCount} online of ${uiState.devices.size} ${strings.devicesConnectedSubtitle}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                val isDark = NetShieldThemeExt.tokens.isDark
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("devices_refresh_button"),
                    ) {
                        if (uiState.isRefreshing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.secondary,
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = strings.refresh,
                                tint = MaterialTheme.colorScheme.secondary,
                            )
                        }
                    }
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("devices_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = strings.toggleThemeCd,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                }
            }

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("devices_search_input"),
                placeholder = { Text(strings.devicesSearchPlaceholder) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(if (NetShieldThemeExt.tokens.isWireframe) NetShieldThemeExt.tokens.controlCornerRadius else 16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (NetShieldThemeExt.tokens.isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                ),
            )

            PeriodSegmentedControl(
                selected = uiState.selectedPeriod,
                onSelect = onSelectPeriod,
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                DeviceFilter.entries.forEach { filter ->
                    val selected = filter == uiState.deviceFilter
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectFilter(filter) },
                        label = {
                            Text(
                                text = filter.label(lang),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            )
                        },
                        modifier = Modifier.testTag("device_filter_${filter.name.lowercase()}"),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = if (NetShieldThemeExt.tokens.isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = if (NetShieldThemeExt.tokens.isWireframe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.secondary,
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = MaterialTheme.colorScheme.outline,
                            selectedBorderColor = if (NetShieldThemeExt.tokens.isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                        ),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (uiState.settings.mode == AppMode.LIVE && !uiState.isRefreshing) {
                if (!uiState.connectionStatus.isWifiConnected) {
                    item(key = "devices_wifi_offline") {
                        AlertBanner(
                            title = if (isAr) "غير متصل بشبكة Wi-Fi" else "Not connected to Wi-Fi",
                            subtitle = uiState.connectionStatus.message,
                            isCritical = true,
                            actionLabel = if (isAr) "إعادة الفحص" else "Rescan",
                            onAction = onRefresh,
                        )
                    }
                } else if (uiState.connectionStatus.requiresRouterPassword) {
                    item(key = "devices_router_auth") {
                        AlertBanner(
                            title = if (isAr) {
                                "الراوتر: ${uiState.connectionStatus.gatewayIp}"
                            } else {
                                "Router: ${uiState.connectionStatus.gatewayIp}"
                            },
                            subtitle = if (isAr) {
                                "أدخل كلمة مرور الراوتر من الإعدادات لتتمكن من فصل وحظر الأجهزة فعلياً."
                            } else {
                                "Enter router password in Settings to actively block or pause devices."
                            },
                            isCritical = false,
                            actionLabel = strings.navSettings,
                            onAction = onOpenSettings,
                        )
                    }
                }
            }

            if (uiState.filteredDevices.isEmpty()) {
                item {
                    EmptyStateView(
                        title = when {
                            uiState.isRefreshing -> if (isAr) "جاري فحص شبكة الواي فاي..." else "Scanning Wi-Fi network..."
                            uiState.devices.isEmpty() && !uiState.connectionStatus.isWifiConnected ->
                                if (isAr) "لا يوجد اتصال Wi-Fi" else "No Wi-Fi Connection"
                            else -> strings.devicesNoMatch
                        },
                        subtitle = when {
                            uiState.isRefreshing -> if (isAr) "يتم البحث عن الأجهزة المتصلة بالراوتر الآن" else "Discovering active hosts on your local subnet"
                            uiState.devices.isEmpty() && !uiState.connectionStatus.isWifiConnected ->
                                if (isAr) "اتصل بشبكة الواي فاي ثم اضغط زر التحديث بالأعلى." else "Connect to Wi-Fi and tap refresh above."
                            else -> strings.devicesTryClearSearch
                        },
                    )
                }
            } else {
                items(uiState.filteredDevices, key = { it.mac }, contentType = { "device_card" }) { device ->
                    DeviceFullCard(
                        device = device,
                        period = uiState.selectedPeriod,
                        countdownNowMs = countdownNowMs,
                        onOpen = { onOpenDevice(device.mac) },
                        onQuickToggle = {
                            if (device.isBlocked) {
                                onRestoreDevice(device.mac)
                            } else {
                                sheetTarget = device
                            }
                        },
                    )
                }
            }
        }
    }

    sheetTarget?.let { target ->
        BlockOptionsBottomSheet(
            deviceName = target.displayName,
            onDismiss = { sheetTarget = null },
            onBlockPermanent = {
                onBlockPermanent(target.mac)
                sheetTarget = null
            },
            onBlockTimed = { minutes ->
                onBlockTimed(target.mac, minutes)
                sheetTarget = null
            },
            onBlockPeriod = { startMs, endMs ->
                onBlockPeriod(target.mac, startMs, endMs)
                sheetTarget = null
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DeviceFullCard(
    device: DeviceUiModel,
    period: UsagePeriod,
    countdownNowMs: StateFlow<Long>,
    onOpen: () -> Unit,
    onQuickToggle: () -> Unit,
) {
    val statusColors = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    val accent = deviceStatusColor(device)
    val container = deviceStatusContainer(device)
    val quota = device.quotaMb(period)

    GlowCard(
        onClick = onOpen,
        borderColor = if (device.isQuotaLocked) statusColors.danger.copy(alpha = 0.6f)
        else if (!tokens.isWireframe && device.isWarning80) statusColors.warning.copy(alpha = 0.5f)
        else MaterialTheme.colorScheme.outline,
        modifier = Modifier.fillMaxWidth().testTag("device_card_${device.mac}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DeviceTypeBadge(
                deviceType = device.deviceType,
                accentColor = accent,
                size = 48.dp,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = device.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${device.deviceType.label(lang)} • ${device.ipAddress}",
                    style = tokens.codeSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    StatusPill(
                        text = device.accessStatus.label(lang),
                        color = accent,
                        containerColor = container,
                        icon = deviceStatusIcon(device.accessStatus),
                    )
                    if (device.blockedAppsCount > 0) {
                        StatusPill(
                            text = "${device.blockedAppsCount} ${strings.detailBlockedBadge}",
                            color = statusColors.cyan,
                            containerColor = statusColors.cyanContainer,
                            icon = Icons.Rounded.Apps,
                        )
                    }
                }
            }
            // Quick Disconnect / Restore Button (48.dp minimum touch target)
            val btnCorner = if (tokens.isWireframe) tokens.buttonCornerRadius else 12.dp
            Surface(
                shape = RoundedCornerShape(btnCorner),
                color = if (tokens.isWireframe) {
                    if (device.isBlocked) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface
                } else {
                    if (device.isBlocked) statusColors.safeContainer else statusColors.dangerContainer
                },
                border = BorderStroke(
                    1.dp,
                    if (device.isBlocked) {
                        if (tokens.isWireframe) MaterialTheme.colorScheme.outline else statusColors.safe.copy(alpha = 0.55f)
                    } else {
                        statusColors.danger.copy(alpha = 0.55f)
                    },
                ),
                modifier = Modifier
                    .heightIn(min = 48.dp)
                    .testTag("device_toggle_block_${device.mac}")
                    .clip(RoundedCornerShape(btnCorner))
                    .clickable(onClick = onQuickToggle),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Icon(
                        imageVector = if (device.isBlocked) Icons.Rounded.PlayArrow else Icons.Rounded.Block,
                        contentDescription = if (device.isBlocked) strings.devicesRestoreNet else strings.blockNow,
                        tint = if (device.isBlocked) statusColors.safe else statusColors.danger,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (device.isBlocked) strings.restore else strings.blockNow,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (device.isBlocked) statusColors.safe else statusColors.danger,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
            }
        }

        // Isolated countdown timer — only this row recomposes every second!
        if ((device.accessStatus == AccessStatus.BLOCKED_TIMED || device.accessStatus == AccessStatus.BLOCKED_PERIOD) &&
            device.blockUntilEpochMs != null
        ) {
            Spacer(modifier = Modifier.height(10.dp))
            CountdownTimerText(
                blockUntilEpochMs = device.blockUntilEpochMs,
                nowFlow = countdownNowMs,
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                    Icon(
                        imageVector = Icons.Rounded.SignalWifi4Bar,
                        contentDescription = null,
                        tint = statusColors.cyan,
                        modifier = Modifier.size(14.dp),
                    )
                    Text(
                        text = "${device.band.label(lang)} (${device.signalPercent}%)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (device.schedules.any { it.isEnabled }) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = if (isAr) "مجدول" else "Scheduled",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = Formatters.formatDurationMinutes(device.durationMin(period), lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = Formatters.formatData(device.usedMb(period)),
                    style = tokens.metricMediumStyle,
                    color = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
                )
            }
        }

        if (quota != null && quota > 0.0) {
            Spacer(modifier = Modifier.height(8.dp))
            QuotaProgressBar(usedMb = device.usedMb(period), quotaMb = quota)
        }
    }
}

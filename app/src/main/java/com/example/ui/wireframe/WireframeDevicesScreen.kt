package com.example.ui.wireframe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.model.AccessStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.Formatters
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState

/**
 * Faithful implementation of `devices_d55369b4.html` wired to live app state.
 */
@Composable
fun WireframeDevicesScreen(
    uiState: NetShieldUiState,
    onOpenDevice: (String) -> Unit,
    onScanNetwork: () -> Unit = {},
    onOpenSettings: () -> Unit = {},
    onToggleTheme: () -> Unit,
    onStatusClick: () -> Unit,
    onAlertsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC

    val totalDailyMb = uiState.devices.sumOf { it.dailyUsedMb }
    val totalBlockedApps = uiState.devices.sumOf { it.blockedAppsCount }
    val totalSchedules = uiState.devices.sumOf { d -> d.schedules.count { it.isEnabled } }

    Column(modifier = modifier.fillMaxSize()) {
        WfTopHeader(
            title = strings.navDevices,
            unreadAlertsCount = uiState.unreadAlertsCount,
            onToggleTheme = onToggleTheme,
            onStatusClick = onStatusClick,
            onAlertsClick = onAlertsClick,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("wf_devices_list"),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "statrow") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WfStatTile(
                            label = if (isAr) "الأجهزة المتصلة" else "Online Devices",
                            value = uiState.onlineCount.toString(),
                            delta = "+${uiState.onlineCount.coerceAtMost(3)}",
                            icon = Icons.Outlined.BarChart,
                            modifier = Modifier.weight(1f),
                        )
                        WfStatTile(
                            label = if (isAr) "استهلاك اليوم" else "Data Today",
                            value = Formatters.formatData(totalDailyMb),
                            compactNumber = true,
                            delta = "+15%",
                            icon = Icons.Outlined.BarChart,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WfStatTile(
                            label = if (isAr) "تطبيقات محظورة" else "Blocked Apps",
                            value = totalBlockedApps.toString(),
                            delta = if (totalBlockedApps == 0) "0" else "-$totalBlockedApps",
                            icon = Icons.Outlined.BarChart,
                            modifier = Modifier.weight(1f),
                        )
                        WfStatTile(
                            label = strings.navSchedules,
                            value = totalSchedules.toString(),
                            delta = if (totalSchedules > 0) "1" else "0",
                            icon = Icons.Outlined.CalendarMonth,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            if (uiState.settings.mode == AppMode.LIVE) {
                item(key = "wf_live_scan_bar") {
                    val wf = rememberWfPalette()
                    WfCard(
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                        contentPadding = 14.dp,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (uiState.isRefreshing) {
                                if (isAr) "جاري فحص شبكة الواي فاي..." else "Scanning Wi-Fi..."
                            } else if (!uiState.connectionStatus.isWifiConnected) {
                                if (isAr) "غير متصل بشبكة Wi-Fi" else "Not connected to Wi-Fi"
                            } else {
                                uiState.connectionStatus.routerModel
                            },
                            style = WfCardTitle,
                            color = wf.foreground,
                        )
                        if (uiState.connectionStatus.message.isNotBlank()) {
                            Text(
                                text = uiState.connectionStatus.message,
                                style = WfXs,
                                color = wf.mutedForeground,
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            WfDefaultButton(
                                text = if (uiState.isRefreshing) strings.settingsTesting else strings.bzDialogScanNetwork,
                                onClick = onScanNetwork,
                                compact = true,
                                modifier = Modifier.weight(1f),
                                tag = "wf_scan_network_btn",
                            )
                            if (uiState.connectionStatus.requiresRouterPassword) {
                                WfDefaultButton(
                                    text = strings.navSettings,
                                    onClick = onOpenSettings,
                                    compact = true,
                                    modifier = Modifier.weight(1f),
                                    tag = "wf_open_settings_btn",
                                )
                            }
                        }
                    }
                }
            }

            items(uiState.devices, key = { it.mac }) { device ->
                val bandLabel = device.band.label(lang)
                val typeLabel = device.deviceType.label(lang)
                val statusLabel = when {
                    device.isQuotaLocked -> strings.statusQuotaLocked
                    device.accessStatus == AccessStatus.ACTIVE -> {
                        if (device.isWarning80) strings.statusNearQuota else strings.statusActive
                    }
                    else -> device.accessStatus.label(lang)
                }
                WfOutlinedListItem(
                    icon = wfDeviceIcon(device.deviceType),
                    title = device.displayName,
                    subtitle = "$typeLabel · ${device.originalName}",
                    meta = "$bandLabel · ${Formatters.formatData(device.usedMb(UsagePeriod.DAILY))} ${strings.wfTodayLabel} · $statusLabel",
                    onClick = { onOpenDevice(device.mac) },
                    modifier = Modifier
                        .padding(horizontal = 16.dp)
                        .testTag("wf_device_row_${device.mac}"),
                )
            }
        }
    }
}

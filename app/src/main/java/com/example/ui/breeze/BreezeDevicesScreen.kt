package com.example.ui.breeze

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.WifiFind
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccessStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.Formatters
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState

@Composable
fun BreezeDevicesScreen(
    uiState: NetShieldUiState,
    palette: BreezePalette,
    onScanNetwork: () -> Unit,
    onOpenDevice: (String) -> Unit,
    onOpenSettings: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    val totalDailyMb = uiState.devices.sumOf { it.dailyUsedMb }
    val totalBlockedApps = uiState.devices.sumOf { it.blockedAppsCount }
    val totalSchedules = uiState.devices.sumOf { d -> d.schedules.count { it.isEnabled } }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("breeze_devices_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // 1. 2x2 Stat Tiles Grid
        item(key = "stat_grid") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BreezeStatTile(
                        label = if (isAr) "الأجهزة المتصلة" else "Online Devices",
                        value = uiState.onlineCount.toString(),
                        delta = if (uiState.connectionStatus.isWifiConnected) "Wi-Fi" else "—",
                        deltaColor = palette.onTertiarySoft,
                        captionLeft = uiState.connectionStatus.wifiSubnet.ifBlank {
                            if (isAr) "الشبكة المحلية" else "Local LAN"
                        },
                        captionRight = if (isAr) "الحد 32" else "32 max",
                        progress = (uiState.onlineCount / 32f).coerceIn(0.08f, 1f),
                        barColor = palette.primary,
                        sparkPoints = listOf(0.22f, 0.39f, 0.28f, 0.67f, 0.85f),
                        sparkColor = palette.success,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    BreezeStatTile(
                        label = if (isAr) "استهلاك اليوم" else "Data Today",
                        value = Formatters.formatData(totalDailyMb),
                        delta = if (uiState.settings.mode == AppMode.PREVIEW) "+15%" else "Live",
                        deltaColor = palette.primaryText,
                        captionLeft = uiState.connectionStatus.gatewayIp.ifBlank {
                            if (isAr) "الراوتر" else "Gateway"
                        },
                        captionRight = if (isAr) "سقف 100 GB" else "100 GB cap",
                        progress = (totalDailyMb / (100.0 * 1024.0)).toFloat().coerceIn(0.10f, 1f),
                        barColor = palette.primary,
                        sparkPoints = listOf(0.18f, 0.33f, 0.50f, 0.39f, 0.80f),
                        sparkColor = palette.primary,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BreezeStatTile(
                        label = if (isAr) "تطبيقات محظورة" else "Blocked Apps",
                        value = totalBlockedApps.toString(),
                        delta = if (totalBlockedApps == 0) "0" else "$totalBlockedApps",
                        deltaColor = palette.ink2,
                        captionLeft = if (isAr) "ثابت" else "unchanged",
                        captionRight = if (isAr) "قواعد نشطة" else "Active rules",
                        progress = if (totalBlockedApps > 0) 1f else 0.15f,
                        barColor = palette.secondary,
                        sparkPoints = listOf(0.5f, 0.5f, 0.5f, 0.5f),
                        sparkColor = palette.secondary,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    BreezeStatTile(
                        label = strings.navSchedules,
                        value = totalSchedules.toString(),
                        delta = if (totalSchedules > 0) "1" else "0",
                        deltaColor = palette.onTertiarySoft,
                        captionLeft = if (isAr) "نشط اليوم" else "active today",
                        captionRight = if (isAr) "ملفات" else "Profiles",
                        progress = (totalSchedules / 4f).coerceIn(0.15f, 1f),
                        barColor = palette.tertiary,
                        sparkPoints = listOf(0.22f, 0.22f, 0.62f, 0.62f),
                        sparkColor = palette.tertiary,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 2. Section Header + Scan network button
        item(key = "section_header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = strings.devicesTitle,
                        style = BreezeTitleLg,
                        color = palette.ink,
                    )
                    BreezeCountBadge(count = uiState.devices.size, palette = palette)
                }
                BreezePillButton(
                    text = if (uiState.isRefreshing) strings.settingsTesting else strings.bzDialogScanNetwork,
                    onClick = onScanNetwork,
                    palette = palette,
                    leadingIcon = Icons.Outlined.WifiFind,
                    variant = BreezeButtonVariant.SOFT_PRIMARY,
                    compact = true,
                    tag = "breeze_scan_network_btn",
                )
            }
        }

        // 2.5 Live Wi-Fi / Router Control Banner
        if (uiState.settings.mode == AppMode.LIVE && !uiState.isRefreshing) {
            if (!uiState.connectionStatus.isWifiConnected || uiState.connectionStatus.requiresRouterPassword) {
                item(key = "live_status_card") {
                    val offline = !uiState.connectionStatus.isWifiConnected
                    BreezeCard(
                        palette = palette,
                        contentPadding = 14.dp,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = if (offline) {
                                if (isAr) "غير متصل بشبكة Wi-Fi" else "Not connected to Wi-Fi"
                            } else {
                                if (isAr) "الراوتر: ${uiState.connectionStatus.gatewayIp}" else "Router: ${uiState.connectionStatus.gatewayIp}"
                            },
                            style = BreezeTitleMd,
                            color = if (offline) palette.danger else palette.ink,
                        )
                        Text(
                            text = if (offline) {
                                uiState.connectionStatus.message
                            } else {
                                if (isAr) "تم فحص الشبكة بنجاح. أدخل كلمة مرور الراوتر من الإعدادات للتحكم بفصل الأجهزة."
                                else "Network scanned. Enter your router password in Settings to block or pause devices."
                            },
                            style = BreezeLabelMd,
                            color = palette.ink2,
                        )
                        BreezePillButton(
                            text = if (offline) {
                                if (isAr) "إعادة الفحص" else "Rescan Wi-Fi"
                            } else {
                                strings.navSettings
                            },
                            onClick = if (offline) onScanNetwork else onOpenSettings,
                            palette = palette,
                            variant = BreezeButtonVariant.SOFT_PRIMARY,
                            compact = true,
                        )
                    }
                }
            }
        }

        // 3. Device List Cards
        items(uiState.devices, key = { it.mac }) { device ->
            val bandLabel = device.band.label(lang)
            val typeLabel = device.deviceType.label(lang)
            val statusLabel = when {
                device.isQuotaLocked -> strings.statusQuotaLocked
                device.accessStatus == AccessStatus.ACTIVE -> if (device.isWarning80) strings.statusNearQuota else strings.statusActive
                else -> device.accessStatus.label(lang)
            }
            val dailyMb = device.usedMb(UsagePeriod.DAILY)
            val dailyQuota = device.quotaMb(UsagePeriod.DAILY)
            val ratio = if (dailyQuota != null && dailyQuota > 0.0) {
                (dailyMb / dailyQuota).toFloat().coerceIn(0f, 1f)
            } else {
                (dailyMb / 10240.0).toFloat().coerceIn(0.12f, 0.85f)
            }
            val isHighlighted = device.isQuotaLocked || device.isWarning80 || device.isBlocked
            val barColor = when {
                device.isQuotaLocked || device.isBlocked -> palette.primary
                device.isWarning80 -> palette.warning
                device.deviceType == com.example.data.model.DeviceType.SMART_TV -> palette.tertiary
                device.deviceType == com.example.data.model.DeviceType.SMARTPHONE -> palette.success
                else -> palette.secondary
            }

            BreezeCard(
                palette = palette,
                contentPadding = 16.dp,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                onClick = { onOpenDevice(device.mac) },
                modifier = Modifier.testTag("breeze_device_card_${device.mac}"),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isHighlighted) palette.primarySoft else palette.surface2),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = breezeDeviceIcon(device.deviceType),
                                contentDescription = null,
                                tint = if (isHighlighted) palette.primaryText else palette.ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = device.displayName,
                                style = BreezeTitleMd,
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "$typeLabel · ${device.originalName} · $bandLabel · $statusLabel",
                                style = BreezeLabelMd,
                                color = palette.ink2,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = Formatters.formatData(dailyMb),
                            style = BreezeTitleMd,
                            color = if (isHighlighted) palette.primaryText else palette.ink,
                            maxLines = 1,
                        )
                        Text(
                            text = if (dailyQuota != null) {
                                if (isAr) "من ${Formatters.formatData(dailyQuota)}" else "of ${Formatters.formatData(dailyQuota)}"
                            } else {
                                strings.unlimited
                            },
                            style = BreezeLabelSm,
                            color = palette.ink2,
                            maxLines = 1,
                        )
                    }
                }
                BreezeProgressBar(
                    fraction = ratio,
                    fillColor = barColor,
                    trackColor = palette.surface2,
                )
            }
        }
    }
}

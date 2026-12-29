package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Dns
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PauseCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Router
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.DeviceUiModel
import com.example.data.model.DnsProvider
import com.example.data.model.Formatters
import com.example.data.model.UsagePeriod
import com.example.ui.components.AlertBanner
import com.example.ui.components.DeviceTypeBadge
import com.example.ui.components.GlowCard
import com.example.ui.components.ModeChip
import com.example.ui.components.PeriodSegmentedControl
import com.example.ui.components.QuotaProgressBar
import com.example.ui.components.RadialUsageGauge
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.deviceStatusColor
import com.example.ui.components.deviceStatusContainer
import com.example.ui.components.deviceStatusIcon
import com.example.ui.theme.MonoCodeSmall
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState

@Composable
fun DashboardScreen(
    uiState: NetShieldUiState,
    onSelectPeriod: (UsagePeriod) -> Unit,
    onToggleMode: () -> Unit,
    onToggleTheme: () -> Unit,
    onRefresh: () -> Unit,
    onPauseAll: () -> Unit,
    onOpenDevices: () -> Unit,
    onOpenSettings: () -> Unit,
    onOpenDevice: (String) -> Unit,
    onRestoreDevice: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val statusColors = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    val lockedDevices = uiState.lockedDevices
    val warningDevices = uiState.warningDevices
    val topDevices = uiState.topDevices

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        // Header bar
        item(key = "header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(if (tokens.isWireframe) tokens.controlCornerRadius else 12.dp))
                            .background(
                                if (tokens.isWireframe) {
                                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primary))
                                } else {
                                    Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, statusColors.cyan))
                                }
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = if (tokens.isWireframe) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.background,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = strings.routerModel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    ModeChip(
                        mode = uiState.settings.mode,
                        onClick = onToggleMode,
                    )
                    IconButton(
                        onClick = onToggleTheme,
                        modifier = Modifier.testTag("top_theme_toggle"),
                    ) {
                        Icon(
                            imageVector = if (tokens.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = strings.toggleThemeCd,
                            tint = MaterialTheme.colorScheme.secondary,
                        )
                    }
                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.testTag("dashboard_refresh_button"),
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
                }
            }
        }

        // Router Hero Banner Card with generated artwork (glow waves bright on left, dark scrim behind RTL text on right)
        item(key = "hero_banner") {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_router_hero_1798552478986)
            } else {
                null
            }
            Surface(
                shape = RoundedCornerShape(if (tokens.isWireframe) tokens.cardCornerRadius else 24.dp),
                border = BorderStroke(1.dp, statusColors.borderGlow),
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth().height(176.dp),
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    AsyncImage(
                        model = R.drawable.img_router_hero_1798552478986,
                        contentDescription = strings.routerBannerCd,
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        alpha = if (tokens.isWireframe) 0.14f else 1f,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(colors = tokens.heroScrimColors)
                            ),
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Router,
                                    contentDescription = null,
                                    tint = statusColors.cyan,
                                    modifier = Modifier.size(22.dp),
                                )
                                Text(
                                    text = uiState.connectionStatus.routerModel,
                                    style = tokens.metricMediumStyle,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            StatusPill(
                                text = when {
                                    uiState.isRefreshing -> if (isAr) "جاري الفحص" else "Scanning"
                                    uiState.settings.mode == AppMode.PREVIEW -> strings.dashPreview
                                    uiState.connectionStatus.hasRouterControl -> strings.dashConnected
                                    uiState.connectionStatus.isWifiConnected -> if (isAr) "واي فاي نشط" else "Wi-Fi Active"
                                    else -> if (isAr) "غير متصل" else "Offline"
                                },
                                color = when {
                                    uiState.connectionStatus.hasRouterControl || uiState.settings.mode == AppMode.PREVIEW -> statusColors.safe
                                    uiState.connectionStatus.isWifiConnected -> statusColors.warning
                                    else -> statusColors.danger
                                },
                                containerColor = when {
                                    uiState.connectionStatus.hasRouterControl || uiState.settings.mode == AppMode.PREVIEW -> statusColors.safeContainer
                                    uiState.connectionStatus.isWifiConnected -> statusColors.warningContainer
                                    else -> statusColors.dangerContainer
                                },
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = buildString {
                                    append(uiState.connectionStatus.gatewayIp.ifBlank { uiState.settings.routerHost })
                                    if (uiState.connectionStatus.wifiSubnet.isNotBlank()) {
                                        append("  •  ")
                                        append(uiState.connectionStatus.wifiSubnet)
                                    }
                                },
                                style = tokens.codeSmallStyle,
                                color = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else statusColors.cyan,
                            )
                            Text(
                                text = uiState.connectionStatus.message.ifBlank {
                                    if (isAr) "إدارة كاملة للأجهزة والحصص والتطبيقات" else "Full control over devices, quotas & apps"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(top = 4.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Dns,
                                    contentDescription = null,
                                    tint = if (uiState.settings.dnsProvider != DnsProvider.NONE) statusColors.safe else statusColors.mutedText,
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "DNS: ${uiState.settings.dnsProvider.label(lang)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
        }

        // KPI Summary Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                MiniStatCard(
                    label = if (isAr) "متصلون الآن" else "Online Now",
                    value = uiState.onlineCount.toString(),
                    icon = Icons.Rounded.Wifi,
                    accent = statusColors.safe,
                    modifier = Modifier.weight(1f),
                )
                MiniStatCard(
                    label = strings.dashBlockedLabel,
                    value = uiState.blockedCount.toString(),
                    icon = Icons.Rounded.Block,
                    accent = statusColors.danger,
                    modifier = Modifier.weight(1f),
                )
                MiniStatCard(
                    label = if (isAr) "قريب من 80%" else "Near 80%",
                    value = uiState.warning80Count.toString(),
                    icon = Icons.Rounded.WarningAmber,
                    accent = statusColors.warning,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Live Wi-Fi / Router Control Action Banners
        if (uiState.settings.mode == AppMode.LIVE && !uiState.isRefreshing) {
            if (!uiState.connectionStatus.isWifiConnected) {
                item(key = "wifi_offline_banner") {
                    AlertBanner(
                        title = if (isAr) "غير متصل بشبكة Wi-Fi" else "Not connected to Wi-Fi",
                        subtitle = if (isAr) {
                            "اتصل بشبكة الواي فاي الخاصة بك واضغط إعادة الفحص لاكتشاف الأجهزة المتصلة."
                        } else {
                            "Connect to your Wi-Fi network and tap Rescan to discover connected devices."
                        },
                        isCritical = true,
                        actionLabel = if (isAr) "إعادة الفحص" else "Rescan",
                        onAction = onRefresh,
                        modifier = Modifier.testTag("wifi_offline_banner"),
                    )
                }
            } else if (uiState.connectionStatus.requiresRouterPassword) {
                item(key = "router_password_banner") {
                    AlertBanner(
                        title = if (isAr) {
                            "الراوتر المكتشف: ${uiState.connectionStatus.gatewayIp}"
                        } else {
                            "Detected Router: ${uiState.connectionStatus.gatewayIp}"
                        },
                        subtitle = if (isAr) {
                            "تم رصد أجهزة الواي فاي! أدخل كلمة مرور الراوتر لتفعيل قطع وفصل الإنترنت عن الأجهزة."
                        } else {
                            "Wi-Fi devices scanned! Enter your router admin password to enable device blocking."
                        },
                        isCritical = false,
                        actionLabel = if (isAr) "إدخال كلمة المرور" else "Router Login",
                        onAction = onOpenSettings,
                        modifier = Modifier.testTag("router_password_banner"),
                    )
                }
            }
        }

        // Critical 100% Quota Lock Banners
        items(lockedDevices, key = { "lock_${it.mac}" }) { device ->
            AlertBanner(
                title = "${strings.dashExceeded100Restore} — ${device.displayName}",
                subtitle = if (isAr) "لن يعود الإنترنت تلقائياً حتى تعيد تشغيله أو تزيد الحصة." else "Internet remains paused until you restore or raise the quota.",
                isCritical = true,
                actionLabel = strings.dashRestoreNow,
                onAction = { onRestoreDevice(device.mac) },
                modifier = Modifier.testTag("quota_lock_banner_${device.mac}"),
            )
        }

        // Warning 80% Banners
        items(warningDevices, key = { "warn_${it.mac}" }) { device ->
            val pct = (device.highestQuotaRatio * 100).toInt()
            AlertBanner(
                title = "${strings.dashCloseTo80} ($pct%) — ${device.displayName}",
                subtitle = if (isAr) "اقترب الجهاز من الحصة وسيتم فصله تلقائياً عند 100%." else "Approaching quota limit; auto-locks at 100%.",
                isCritical = false,
                actionLabel = strings.devicesManage,
                onAction = { onOpenDevice(device.mac) },
                modifier = Modifier.testTag("quota_warn_banner_${device.mac}"),
            )
        }

        // Period Switcher + Consumption Gauge Card
        item {
            GlowCard {
                PeriodSegmentedControl(
                    selected = uiState.selectedPeriod,
                    onSelect = onSelectPeriod,
                )
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    RadialUsageGauge(
                        usedMb = uiState.totalUsageMb,
                        quotaMb = uiState.totalQuotaMb,
                        label = "${strings.dashTotalConsumption} (${uiState.selectedPeriod.label(lang)})",
                        size = 148.dp,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Column {
                            Text(
                                text = strings.dashAllDevices,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = if (isAr) "${uiState.devices.size} أجهزة مسجلة" else "${uiState.devices.size} registered",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Column {
                            Text(
                                text = strings.dashTotalQuotas,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Text(
                                text = uiState.totalQuotaMb?.let { Formatters.formatData(it) } ?: strings.unlimited,
                                style = tokens.metricMediumStyle,
                                color = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
                            )
                        }
                        if (uiState.lockedCount > 0) {
                            StatusPill(
                                text = "${uiState.lockedCount} ${strings.statusQuotaLocked}",
                                color = statusColors.danger,
                                containerColor = statusColors.dangerContainer,
                                icon = Icons.Rounded.Lock,
                            )
                        }
                    }
                }
            }
        }

        // Quick Actions
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                QuickActionTile(
                    title = strings.dashPauseAll30m,
                    subtitle = if (isAr) "30 دقيقة" else "30 min",
                    icon = Icons.Rounded.PauseCircle,
                    accent = statusColors.warning,
                    onClick = onPauseAll,
                    modifier = Modifier.weight(1f).testTag("quick_pause_all_button"),
                )
                QuickActionTile(
                    title = strings.devicesManage,
                    subtitle = if (isAr) "${uiState.devices.size} جهاز" else "${uiState.devices.size} devices",
                    icon = Icons.Rounded.Tune,
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onOpenDevices,
                    modifier = Modifier.weight(1f).testTag("quick_open_devices_button"),
                )
                QuickActionTile(
                    title = strings.dashDnsSettings,
                    subtitle = uiState.settings.dnsProvider.label(lang),
                    icon = Icons.Rounded.Dns,
                    accent = statusColors.cyan,
                    onClick = onOpenSettings,
                    modifier = Modifier.weight(1f).testTag("quick_open_dns_button"),
                )
            }
        }

        // Top Consumers Section
        item {
            SectionHeader(
                title = "${strings.dashTopConsumers} (${uiState.selectedPeriod.label(lang)})",
                actionText = strings.dashViewAll,
                onAction = onOpenDevices,
            )
        }

        items(topDevices, key = { "top_${it.mac}" }) { device ->
            CompactDeviceRow(
                device = device,
                period = uiState.selectedPeriod,
                onClick = { onOpenDevice(device.mac) },
            )
        }
    }
}

@Composable
private fun MiniStatCard(
    label: String,
    value: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    val tokens = NetShieldThemeExt.tokens
    GlowCard(
        modifier = modifier,
        borderColor = if (tokens.isWireframe) MaterialTheme.colorScheme.outline else accent.copy(alpha = 0.25f),
        cornerRadius = if (tokens.isWireframe) tokens.cardCornerRadius else 16.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                style = tokens.metricMediumStyle.copy(fontSize = tokens.metricMediumStyle.fontSize * 1.25f),
                color = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else accent,
            )
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurfaceVariant else accent,
                modifier = Modifier.size(18.dp),
            )
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NetShieldThemeExt.tokens
    val tileShape = RoundedCornerShape(if (tokens.isWireframe) tokens.cardCornerRadius else 16.dp)
    Surface(
        modifier = modifier
            .clip(tileShape)
            .clickable(onClick = onClick),
        shape = tileShape,
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, if (tokens.isWireframe) MaterialTheme.colorScheme.outline else accent.copy(alpha = 0.28f)),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(if (tokens.isWireframe) RoundedCornerShape(tokens.iconTileCornerRadius) else CircleShape)
                    .background(
                        if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer
                        else accent.copy(alpha = 0.14f)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else accent,
                    modifier = Modifier.size(20.dp),
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CompactDeviceRow(
    device: DeviceUiModel,
    period: UsagePeriod,
    onClick: () -> Unit,
) {
    val accent = deviceStatusColor(device)
    val container = deviceStatusContainer(device)
    val quota = device.quotaMb(period)

    GlowCard(
        onClick = onClick,
        borderColor = if (device.isQuotaLocked) accent.copy(alpha = 0.55f) else MaterialTheme.colorScheme.outline,
        cornerRadius = 18.dp,
        modifier = Modifier.fillMaxWidth().testTag("top_device_card_${device.mac}"),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            DeviceTypeBadge(deviceType = device.deviceType, accentColor = accent)
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = device.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = Formatters.formatData(device.usedMb(period)),
                        style = NetShieldThemeExt.tokens.metricMediumStyle,
                        color = if (NetShieldThemeExt.tokens.isWireframe) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.secondary,
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                val lang = NetShieldThemeExt.language
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    StatusPill(
                        text = device.accessStatus.label(lang),
                        color = accent,
                        containerColor = container,
                        icon = deviceStatusIcon(device.accessStatus),
                    )
                    Text(
                        text = "${device.band.label(lang)} • ${Formatters.formatDurationMinutes(device.durationMin(period), lang)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        if (quota != null && quota > 0.0) {
            Spacer(modifier = Modifier.height(10.dp))
            QuotaProgressBar(usedMb = device.usedMb(period), quotaMb = quota)
        }
    }
}

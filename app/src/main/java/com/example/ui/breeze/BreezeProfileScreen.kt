package com.example.ui.breeze

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.MusicNote
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AlertType
import com.example.data.model.AppLanguage
import com.example.data.model.DeviceType
import com.example.data.model.Formatters
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState
import java.util.Locale

@Composable
fun BreezeProfileScreen(
    uiState: NetShieldUiState,
    palette: BreezePalette,
    onToggleAppBlock: (mac: String, app: TrackedApp, blocked: Boolean) -> Unit,
    onUpdateProfile: (mac: String, customName: String, type: DeviceType) -> Unit,
    onUpdateQuotas: (mac: String, dailyMb: Double?, weeklyMb: Double?, monthlyMb: Double?) -> Unit,
    onOpenAlerts: () -> Unit,
    onOpenSchedules: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    var selectedIdx by remember { mutableIntStateOf(0) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showQuotaDialog by remember { mutableStateOf(false) }

    val device = uiState.devices.getOrNull(selectedIdx) ?: uiState.devices.firstOrNull()
    val blockedAppsCount = device?.blockedAppsCount ?: 0
    val dailyQuotaText = device?.dailyQuotaMb?.let { Formatters.formatData(it) } ?: strings.unlimited
    val dailyUsed = device?.usedMb(UsagePeriod.DAILY) ?: 0.0
    val dailyQuota = device?.dailyQuotaMb ?: (10.0 * 1024.0)

    val ytItem = device?.appUsages?.firstOrNull { it.app == TrackedApp.YOUTUBE }
    val ttItem = device?.appUsages?.firstOrNull { it.app == TrackedApp.TIKTOK }
    val igItem = device?.appUsages?.firstOrNull { it.app == TrackedApp.INSTAGRAM }

    val featuredApps = remember(device) {
        val list = listOfNotNull(ytItem, ttItem, igItem)
        if (list.isNotEmpty()) list else device?.appUsages?.take(3).orEmpty()
    }

    val recentBlockAlerts = remember(uiState.alerts) {
        uiState.alerts.filter {
            it.alertType == AlertType.APP_BLOCKED || it.alertType == AlertType.BLOCK_APPLIED
        }.ifEmpty { uiState.alerts }.take(3)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("breeze_profile_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Household Profile Summary Card
        item(key = "profile_summary") {
            BreezeCard(
                palette = palette,
                contentPadding = 16.dp,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(palette.primarySoft),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.VerifiedUser,
                                contentDescription = null,
                                tint = palette.primaryText,
                                modifier = Modifier.size(24.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device?.displayName ?: if (isAr) "ملف الجهاز" else "Device Profile",
                                style = BreezeTitleLg,
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = if (isAr) "مُدار عبر ZXHN H188A V1.0" else "Managed under ZXHN H188A V1.0",
                                style = BreezeLabelMd,
                                color = palette.ink2,
                            )
                        }
                    }
                    if (device != null) {
                        BreezePillButton(
                            text = strings.bzDetailEditProfile,
                            onClick = { showEditDialog = true },
                            palette = palette,
                            variant = BreezeButtonVariant.PRIMARY,
                            compact = true,
                            tag = "breeze_profile_edit_btn",
                        )
                    }
                }

                // Device switcher pills if multiple devices exist
                if (uiState.devices.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        uiState.devices.take(3).forEachIndexed { idx, d ->
                            BreezeFilterChip(
                                text = d.displayName.substringBefore(" "),
                                selected = idx == selectedIdx,
                                onClick = { selectedIdx = idx },
                                palette = palette,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.line)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(blockedAppsCount.toString(), style = BreezeTitleLg, color = palette.ink)
                        Text(strings.wfDetailAppBlocked, style = BreezeLabelSm, color = palette.ink2)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(dailyQuotaText, style = BreezeTitleLg, color = palette.ink)
                        Text(strings.bzQuotaLabel, style = BreezeLabelSm, color = palette.ink2)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        val active = device?.isBlocked != true
                        Text(
                            text = if (active) strings.bzActiveLabel else if (isAr) "مقيّد" else "Restricted",
                            style = BreezeTitleLg,
                            color = if (active) palette.onTertiarySoft else palette.danger,
                        )
                        Text(strings.wfDetailStatusCap, style = BreezeLabelSm, color = palette.ink2)
                    }
                }
            }
        }

        // 2. 2x2 Profile Usage Limits Stat Tiles
        item(key = "profile_stat_tiles") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BreezeStatTile(
                        label = if (isAr) "الاستهلاك اليومي" else "Daily Consumption",
                        value = Formatters.formatData(dailyUsed),
                        delta = "+12%",
                        deltaColor = palette.primaryText,
                        captionLeft = if (isAr) "مقارنة بالأمس" else "vs yesterday",
                        captionRight = dailyQuotaText,
                        progress = (dailyUsed / dailyQuota).toFloat().coerceIn(0.08f, 1f),
                        barColor = palette.primary,
                        sparkPoints = listOf(0.25f, 0.42f, 0.65f, 0.85f),
                        sparkColor = palette.primary,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    BreezeStatTile(
                        label = if (isAr) "استخدام يوتيوب" else "YouTube Usage",
                        value = String.format(Locale.US, if (isAr) "%.1f س" else "%.1f hrs", (ytItem?.dailyDurationMin ?: 126) / 60.0),
                        delta = "+5%",
                        deltaColor = palette.primaryText,
                        captionLeft = if (isAr) "مقارنة بالأمس" else "vs yesterday",
                        captionRight = if (isAr) "من 3 س" else "of 3 hrs",
                        progress = ((ytItem?.dailyDurationMin ?: 126) / 180f).coerceIn(0.1f, 1f),
                        barColor = palette.secondary,
                        sparkPoints = listOf(0.30f, 0.45f, 0.55f, 0.78f),
                        sparkColor = palette.secondary,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BreezeStatTile(
                        label = if (isAr) "استخدام تيك توك" else "TikTok Usage",
                        value = String.format(Locale.US, if (isAr) "%.1f س" else "%.1f hrs", (ttItem?.dailyDurationMin ?: 90) / 60.0),
                        delta = "-8%",
                        deltaColor = palette.onTertiarySoft,
                        captionLeft = if (isAr) "مقارنة بالأمس" else "vs yesterday",
                        captionRight = if (isAr) "من 2 س" else "of 2 hrs",
                        progress = ((ttItem?.dailyDurationMin ?: 90) / 120f).coerceIn(0.1f, 1f),
                        barColor = palette.tertiary,
                        sparkPoints = listOf(0.80f, 0.62f, 0.40f, 0.25f),
                        sparkColor = palette.success,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    BreezeStatTile(
                        label = if (isAr) "استخدام إنستجرام" else "Instagram Usage",
                        value = String.format(Locale.US, if (isAr) "%.1f س" else "%.1f hrs", (igItem?.dailyDurationMin ?: 36) / 60.0),
                        delta = "+2%",
                        deltaColor = palette.warning,
                        captionLeft = if (isAr) "مقارنة بالأمس" else "vs yesterday",
                        captionRight = if (isAr) "من 1 س" else "of 1 hr",
                        progress = ((igItem?.dailyDurationMin ?: 36) / 60f).coerceIn(0.1f, 1f),
                        barColor = palette.warning,
                        sparkPoints = listOf(0.40f, 0.48f, 0.48f, 0.62f),
                        sparkColor = palette.warning,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 3. Blocked Applications
        item(key = "blocked_apps") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(strings.bzDetailBlockAppsTitle, style = BreezeTitleLg, color = palette.ink)
                        BreezeCountBadge(count = featuredApps.count { it.isBlocked }, palette = palette)
                    }
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = { showQuotaDialog = true })
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(Icons.Outlined.Shield, contentDescription = null, tint = palette.primaryText, modifier = Modifier.size(16.dp))
                        Text(strings.bzDetailEditQuotas, style = BreezeLabelMd, color = palette.primaryText)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.line),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        featuredApps.forEachIndexed { idx, appItem ->
                            val icon = when (appItem.app) {
                                TrackedApp.YOUTUBE -> Icons.Outlined.PlayCircle
                                TrackedApp.TIKTOK -> Icons.Outlined.MusicNote
                                else -> Icons.Outlined.PhotoCamera
                            }
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f).padding(end = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(palette.primarySoft),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = palette.primaryText,
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(appItem.app.label(lang), style = BreezeTitleMd, color = palette.ink)
                                            BreezeStatusPill(
                                                text = if (appItem.isBlocked) strings.wfDetailAppBlocked else strings.wfDetailAppAllowed,
                                                containerColor = if (appItem.isBlocked) palette.danger else palette.success,
                                                contentColor = if (appItem.isBlocked) palette.onDanger else palette.onSuccess,
                                            )
                                        }
                                        Text(
                                            text = "${Formatters.formatData(appItem.dailyUsedMb)} ${strings.wfTodayLabel} · ZXHN H188A V1.0",
                                            style = BreezeLabelSm,
                                            color = palette.ink2,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (device != null) {
                                    BreezeSwitch(
                                        checked = appItem.isBlocked,
                                        onCheckedChange = { onToggleAppBlock(device.mac, appItem.app, it) },
                                        palette = palette,
                                        tag = "breeze_profile_app_${appItem.app.id}",
                                    )
                                }
                            }
                            if (idx < featuredApps.lastIndex) {
                                HorizontalDivider(thickness = 1.dp, color = palette.line)
                            }
                        }
                    }
                }
            }
        }

        // 4. Recent App Blocks
        item(key = "recent_blocks") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(strings.wfUsageAlertsCap, style = BreezeTitleLg, color = palette.ink)
                        BreezeCountBadge(count = recentBlockAlerts.size, palette = palette)
                    }
                    Text(
                        text = strings.bzUsageViewAll,
                        style = BreezeLabelMd,
                        color = palette.primaryText,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onOpenAlerts)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.line),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        if (recentBlockAlerts.isEmpty()) {
                            Text(
                                text = strings.analyticsNoAlerts,
                                style = BreezeBodyMd,
                                color = palette.ink2,
                                modifier = Modifier.padding(16.dp),
                            )
                        } else {
                            recentBlockAlerts.forEachIndexed { idx, alert ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f).padding(end = 10.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp),
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            Text(
                                                text = alert.title,
                                                style = BreezeTitleMd,
                                                color = palette.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            BreezeStatusPill(
                                                text = if (isAr) "مُطبّق" else "Enforced",
                                                containerColor = palette.success,
                                                contentColor = palette.onSuccess,
                                            )
                                        }
                                        Text(
                                            text = "${alert.message} · ${Formatters.formatRelativeTime(alert.timestampEpochMs, lang = lang)}",
                                            style = BreezeLabelSm,
                                            color = palette.ink2,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                                if (idx < recentBlockAlerts.lastIndex) {
                                    HorizontalDivider(thickness = 1.dp, color = palette.line)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Profile Rules Property List
        item(key = "profile_rules") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(if (isAr) "قواعد الملف" else "Profile Rules", style = BreezeTitleLg, color = palette.ink)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.surface,
                    border = BorderStroke(1.dp, palette.line),
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = device != null) { showQuotaDialog = true }
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(strings.detailDailyLimitGb, style = BreezeBodyMd, color = palette.ink2)
                            Text(dailyQuotaText, style = BreezeLabelLg, color = palette.ink)
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = onOpenSchedules)
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(strings.bzDetailSchedulesTitle, style = BreezeBodyMd, color = palette.ink2)
                            val count = device?.schedules?.count { it.isEnabled } ?: 0
                            Text(
                                text = if (isAr) "$count قواعد نشطة" else "$count active windows",
                                style = BreezeLabelLg,
                                color = palette.ink,
                            )
                        }
                        HorizontalDivider(thickness = 1.dp, color = palette.line)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(if (isAr) "عند تجاوز الحصة" else "Exceeded Quota Action", style = BreezeBodyMd, color = palette.ink2)
                            Text(if (isAr) "فصل الإنترنت" else "Block Internet Access", style = BreezeLabelLg, color = palette.danger)
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog && device != null) {
        BreezeEditDeviceDialog(
            device = device,
            palette = palette,
            onDismiss = { showEditDialog = false },
            onSave = { name, type ->
                onUpdateProfile(device.mac, name, type)
                showEditDialog = false
            },
        )
    }

    if (showQuotaDialog && device != null) {
        BreezeQuotaDialog(
            device = device,
            palette = palette,
            onDismiss = { showQuotaDialog = false },
            onSaveQuotas = { d, w, m -> onUpdateQuotas(device.mac, d, w, m) },
        )
    }
}

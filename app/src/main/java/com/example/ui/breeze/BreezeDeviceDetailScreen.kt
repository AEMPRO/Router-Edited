package com.example.ui.breeze

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DataUsage
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Favorite
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DeviceType
import com.example.data.model.DeviceUiModel
import com.example.data.model.Formatters
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt

@Composable
fun BreezeDeviceDetailScreen(
    device: DeviceUiModel?,
    palette: BreezePalette,
    onNavigateToSchedules: () -> Unit,
    onUpdateProfile: (String, DeviceType) -> Unit,
    onBlockPermanent: () -> Unit,
    onBlockTimed: (Int) -> Unit,
    onRestore: () -> Unit,
    onUpdateQuotas: (dailyMb: Double?, weeklyMb: Double?, monthlyMb: Double?) -> Unit,
    onToggleAppBlock: (TrackedApp, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC

    if (device == null) {
        Box(
            modifier = modifier.fillMaxSize().padding(24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(strings.detailNotFound, style = BreezeBodyMd, color = palette.ink2)
        }
        return
    }

    var isFavorite by rememberSaveable(device.mac) { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showQuotaDialog by remember { mutableStateOf(false) }

    val bandLabel = device.band.label(lang)
    val dailyUsed = device.usedMb(UsagePeriod.DAILY)
    val dailyQuota = device.quotaMb(UsagePeriod.DAILY)
    val ringFraction = if (dailyQuota != null && dailyQuota > 0.0) {
        (dailyUsed / dailyQuota).toFloat().coerceIn(0f, 1f)
    } else {
        0.65f
    }
    val exceeded = dailyQuota != null && dailyUsed >= dailyQuota
    val ringSubtext = when {
        exceeded -> if (isAr) {
            "تجاوز حد ${Formatters.formatData(dailyQuota!!)}"
        } else {
            "Exceeded ${Formatters.formatData(dailyQuota!!)} daily quota"
        }
        dailyQuota != null -> if (isAr) {
            "${(ringFraction * 100).toInt()}% من ${Formatters.formatData(dailyQuota)}"
        } else {
            "${(ringFraction * 100).toInt()}% of ${Formatters.formatData(dailyQuota)} quota"
        }
        else -> strings.unlimited
    }

    val topApps = remember(device) {
        device.appUsages
            .filter { it.app != TrackedApp.BROWSING }
            .sortedByDescending { it.dailyUsedMb }
    }
    val dotColors = listOf(palette.primary, palette.secondary, palette.tertiary, palette.warning, palette.success)

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("breeze_device_detail_scroll"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // 1. Detail Header Card
        item(key = "detail_header") {
            BreezeCard(
                palette = palette,
                contentPadding = 16.dp,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top,
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Text(
                            text = device.displayName,
                            style = BreezeHeadlineMd,
                            color = palette.ink,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = if (isAr) {
                                "متصل عبر $bandLabel · ZTE ZXHN H188A V1.0"
                            } else {
                                "Connected via $bandLabel · ZTE ZXHN H188A V1.0"
                            },
                            style = BreezeLabelMd,
                            color = palette.ink2,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        BreezeCircleIconButton(
                            icon = if (isFavorite) Icons.Outlined.Favorite else Icons.Outlined.FavoriteBorder,
                            contentDescription = if (isAr) "حفظ في المفضلة" else "Save device",
                            onClick = { isFavorite = !isFavorite },
                            palette = palette,
                            surfaceColor = palette.surface2,
                            iconTint = if (isFavorite) palette.primaryText else palette.ink,
                            visualSize = 36.dp,
                            iconSize = 18.dp,
                        )
                        BreezeCircleIconButton(
                            icon = Icons.Outlined.Edit,
                            contentDescription = strings.bzDetailEditProfile,
                            onClick = { showEditDialog = true },
                            palette = palette,
                            surfaceColor = palette.surface2,
                            visualSize = 36.dp,
                            iconSize = 18.dp,
                        )
                    }
                }

                // Quick Controls: pause/restore · schedule · quota
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    BreezePillButton(
                        text = if (device.isBlocked) strings.restore else strings.wfPause,
                        onClick = { if (device.isBlocked) onRestore() else onBlockTimed(30) },
                        palette = palette,
                        leadingIcon = if (device.isBlocked) Icons.Outlined.PlayCircle else Icons.Outlined.PauseCircle,
                        variant = BreezeButtonVariant.PRIMARY,
                        compact = true,
                        modifier = Modifier.weight(1f),
                        tag = "breeze_detail_pause_btn",
                    )
                    BreezePillButton(
                        text = strings.navSchedules,
                        onClick = onNavigateToSchedules,
                        palette = palette,
                        leadingIcon = Icons.Outlined.Schedule,
                        variant = BreezeButtonVariant.SECONDARY,
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                    BreezePillButton(
                        text = strings.bzQuotaLabel,
                        onClick = { showQuotaDialog = true },
                        palette = palette,
                        leadingIcon = Icons.Outlined.DataUsage,
                        variant = BreezeButtonVariant.SECONDARY,
                        compact = true,
                        modifier = Modifier.weight(1f),
                    )
                }

                HorizontalDivider(thickness = 1.dp, color = palette.line)

                // 3 Counts: Today, Weekly, Monthly
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = Formatters.formatData(device.dailyUsedMb),
                            style = BreezeTitleLg,
                            color = palette.primaryText,
                        )
                        Text(strings.wfTodayLabel, style = BreezeLabelSm, color = palette.ink2)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = Formatters.formatData(device.weeklyUsedMb),
                            style = BreezeTitleLg,
                            color = palette.ink,
                        )
                        Text(UsagePeriod.WEEKLY.label(lang), style = BreezeLabelSm, color = palette.ink2)
                    }
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(
                            text = Formatters.formatData(device.monthlyUsedMb),
                            style = BreezeTitleLg,
                            color = palette.ink,
                        )
                        Text(UsagePeriod.MONTHLY.label(lang), style = BreezeLabelSm, color = palette.ink2)
                    }
                }
            }
        }

        // 2. App Consumption Breakdown Ring Gauge + Legend + App Toggles
        item(key = "app_breakdown") {
            BreezeCard(
                palette = palette,
                contentPadding = 16.dp,
                verticalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.wfUsageAppBreakdown, style = BreezeTitleLg, color = palette.ink)
                    Text(strings.wfTodayLabel, style = BreezeLabelMd, color = palette.ink2)
                }

                // Centered Circular Gauge Ring
                Box(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier.size(176.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val trackColor = palette.surface2
                        val arcColor = palette.primary
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val strokeW = 14.dp.toPx()
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                            drawArc(
                                color = arcColor,
                                startAngle = -90f,
                                sweepAngle = 360f * ringFraction,
                                useCenter = false,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 18.dp),
                        ) {
                            Text(
                                text = Formatters.formatData(dailyUsed),
                                style = BreezeHeadlineLg,
                                color = palette.ink,
                                textAlign = TextAlign.Center,
                            )
                            Text(
                                text = ringSubtext,
                                style = BreezeLabelSm,
                                color = if (exceeded) palette.danger else palette.ink2,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.line)

                // Series Breakdown & App Blocking Switches
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    topApps.forEachIndexed { idx, item ->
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
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(dotColors[idx % dotColors.size]),
                                )
                                Column {
                                    Text(
                                        text = item.app.label(lang),
                                        style = BreezeBodyMd,
                                        color = palette.ink,
                                    )
                                    Text(
                                        text = if (item.isBlocked) strings.wfDetailAppBlocked else strings.wfDetailAppAllowed,
                                        style = BreezeLabelSm,
                                        color = if (item.isBlocked) palette.danger else palette.ink2,
                                    )
                                }
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Text(
                                    text = Formatters.formatData(item.dailyUsedMb),
                                    style = BreezeLabelLg,
                                    color = palette.ink,
                                )
                                BreezeSwitch(
                                    checked = item.isBlocked,
                                    onCheckedChange = { onToggleAppBlock(item.app, it) },
                                    palette = palette,
                                    tag = "breeze_detail_app_${item.app.id}",
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.line)

                BreezePillButton(
                    text = if (device.isBlocked) strings.devicesRestoreNet else strings.blockApplyPerm,
                    onClick = { if (device.isBlocked) onRestore() else onBlockPermanent() },
                    palette = palette,
                    variant = if (device.isBlocked) BreezeButtonVariant.PRIMARY else BreezeButtonVariant.SECONDARY,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        }
    }

    if (showEditDialog) {
        BreezeEditDeviceDialog(
            device = device,
            palette = palette,
            onDismiss = { showEditDialog = false },
            onSave = { name, type ->
                onUpdateProfile(name, type)
                showEditDialog = false
            },
        )
    }

    if (showQuotaDialog) {
        BreezeQuotaDialog(
            device = device,
            palette = palette,
            onDismiss = { showQuotaDialog = false },
            onSaveQuotas = onUpdateQuotas,
        )
    }
}

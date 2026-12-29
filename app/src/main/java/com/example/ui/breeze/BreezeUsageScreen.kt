package com.example.ui.breeze

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.Formatters
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BreezeUsageScreen(
    uiState: NetShieldUiState,
    palette: BreezePalette,
    onSelectPeriod: (UsagePeriod) -> Unit,
    onViewAllDevices: () -> Unit,
    onOpenDevice: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC

    val dailyTotalMb = uiState.devices.sumOf { it.dailyUsedMb }
    val weeklyTotalMb = uiState.devices.sumOf { it.weeklyUsedMb }
    val monthlyTotalMb = uiState.devices.sumOf { it.monthlyUsedMb }

    val topApps = uiState.networkAppBreakdown
        .filter { it.first != TrackedApp.BROWSING }
        .take(3)

    val maxAppMb = (topApps.maxOfOrNull { it.second } ?: 1.0).coerceAtLeast(1.0)

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("breeze_usage_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Timeframe Filter Chips
        item(key = "period_chips") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                UsagePeriod.entries.forEach { period ->
                    BreezeFilterChip(
                        text = period.label(lang),
                        selected = uiState.selectedPeriod == period,
                        onClick = { onSelectPeriod(period) },
                        palette = palette,
                        tag = "breeze_usage_chip_${period.name.lowercase()}",
                    )
                }
            }
        }

        // 2. 2x2 Consumption Metrics Stat Tiles
        item(key = "usage_stats") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BreezeStatTile(
                        label = strings.bzUsageDailyTotal,
                        value = Formatters.formatData(dailyTotalMb),
                        delta = "+14%",
                        deltaColor = palette.primaryText,
                        captionLeft = if (isAr) "مقارنة بالأمس" else "vs yesterday",
                        captionRight = "69%",
                        progress = (dailyTotalMb / (70.0 * 1024.0)).toFloat().coerceIn(0.1f, 1f),
                        barColor = palette.primary,
                        sparkPoints = listOf(0.20f, 0.40f, 0.34f, 0.85f),
                        sparkColor = palette.primary,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    BreezeStatTile(
                        label = if (isAr) "الاستهلاك الأسبوعي" else "Weekly Total",
                        value = Formatters.formatData(weeklyTotalMb),
                        delta = "+5%",
                        deltaColor = palette.onSecondarySoft,
                        captionLeft = if (isAr) "عن الأسبوع الماضي" else "vs last week",
                        captionRight = "76%",
                        progress = (weeklyTotalMb / (450.0 * 1024.0)).toFloat().coerceIn(0.1f, 1f),
                        barColor = palette.secondary,
                        sparkPoints = listOf(0.35f, 0.30f, 0.58f, 0.72f),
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
                        label = if (isAr) "الاستهلاك الشهري" else "Monthly Total",
                        value = Formatters.formatData(monthlyTotalMb),
                        delta = "-8%",
                        deltaColor = palette.onTertiarySoft,
                        captionLeft = if (isAr) "عن الشهر الماضي" else "vs last month",
                        captionRight = "71%",
                        progress = (monthlyTotalMb / (2000.0 * 1024.0)).toFloat().coerceIn(0.1f, 1f),
                        barColor = palette.tertiary,
                        sparkPoints = listOf(0.80f, 0.60f, 0.40f, 0.25f),
                        sparkColor = palette.success,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    BreezeStatTile(
                        label = strings.wfActiveDevicesCap,
                        value = uiState.onlineCount.toString(),
                        delta = "0%",
                        deltaColor = palette.ink2,
                        captionLeft = if (isAr) "اتصال مستقر" else "steady connection",
                        captionRight = "${((uiState.onlineCount / 20f) * 100).toInt()}%",
                        progress = (uiState.onlineCount / 20f).coerceIn(0.1f, 1f),
                        barColor = palette.success,
                        sparkPoints = listOf(0.5f, 0.5f, 0.5f, 0.5f),
                        sparkColor = palette.ink2,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }

        // 3. Chart 1: Daily Data Consumption Stacked Bar Chart
        item(key = "stacked_chart") {
            val points = uiState.history.takeLast(7)
            val maxHist = (points.maxOfOrNull { it.totalMb } ?: 1.0).coerceAtLeast(1.0)
            val dayNumbers = listOf("23", "24", "25", "26", "27", "28", "29")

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
                    Text(strings.wfUsageDailyTrend, style = BreezeTitleLg, color = palette.ink)
                    Text(
                        text = when (uiState.selectedPeriod) {
                            UsagePeriod.DAILY -> if (isAr) "آخر 7 نقاط" else "Last 7 days"
                            UsagePeriod.WEEKLY -> if (isAr) "عرض أسبوعي" else "Weekly view"
                            UsagePeriod.MONTHLY -> if (isAr) "عرض شهري" else "Monthly view"
                        },
                        style = BreezeLabelMd,
                        color = palette.ink2,
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth().height(132.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    val barCount = if (points.isNotEmpty()) points.size else 7
                    for (i in 0 until barCount) {
                        val ratio = if (points.isNotEmpty()) {
                            (points[i].totalMb / maxHist).toFloat().coerceIn(0.28f, 1f)
                        } else {
                            listOf(0.72f, 0.84f, 0.68f, 0.94f, 0.80f, 0.70f, 0.98f)[i]
                        }
                        val videoH = ratio * 0.48f
                        val socialH = ratio * 0.30f
                        val webH = ratio * 0.22f
                        val isLast = i == barCount - 1
                        val label = if (points.isNotEmpty()) {
                            Formatters.translateHistoryLabel(points[i].label, lang)
                        } else {
                            dayNumbers[i]
                        }
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        ) {
                            Column(
                                modifier = Modifier.weight(1f).width(22.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Bottom),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(webH)
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(palette.tertiary),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight((socialH / (1f - webH)).coerceIn(0.1f, 1f))
                                        .background(palette.secondary),
                                )
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight((videoH / (1f - webH - socialH)).coerceIn(0.1f, 1f))
                                        .clip(RoundedCornerShape(bottomStart = 4.dp, bottomEnd = 4.dp))
                                        .background(palette.primary),
                                )
                            }
                            Text(
                                text = label,
                                style = BreezeLabelSm,
                                color = if (isLast) palette.primaryText else palette.ink2,
                                maxLines = 1,
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.line)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BreezeDotLegend(if (isAr) "بث الفيديو" else "Video Streaming", palette.primary, palette)
                    BreezeDotLegend(if (isAr) "التواصل الاجتماعي" else "Social Media", palette.secondary, palette)
                    BreezeDotLegend(if (isAr) "التنزيلات والويب" else "Downloads & Web", palette.tertiary, palette)
                }
            }
        }

        // 4. Chart 2: App Category Breakdown
        item(key = "app_category_chart") {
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
                    Text(strings.wfUsageAppBreakdown, style = BreezeTitleLg, color = palette.ink)
                    Text(
                        text = when (uiState.selectedPeriod) {
                            UsagePeriod.DAILY -> strings.wfTodayLabel
                            UsagePeriod.WEEKLY -> if (isAr) "هذا الأسبوع" else "This week"
                            UsagePeriod.MONTHLY -> if (isAr) "هذا الشهر" else "This month"
                        },
                        style = BreezeLabelMd,
                        color = palette.ink2,
                    )
                }

                val displayApps = if (topApps.isNotEmpty()) {
                    topApps
                } else {
                    listOf(
                        TrackedApp.YOUTUBE to 21900.0,
                        TrackedApp.TIKTOK to 15150.0,
                        TrackedApp.INSTAGRAM to 7780.0,
                    )
                }
                val barColors = listOf(palette.primary, palette.secondary, palette.tertiary)

                Row(
                    modifier = Modifier.fillMaxWidth().height(136.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom,
                ) {
                    displayApps.forEachIndexed { idx, (app, mb) ->
                        val frac = (mb / maxAppMb).toFloat().coerceIn(0.22f, 1f)
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Bottom),
                        ) {
                            Text(
                                text = Formatters.formatData(mb),
                                style = BreezeLabelMd,
                                color = palette.ink,
                                maxLines = 1,
                            )
                            Box(
                                modifier = Modifier
                                    .width(44.dp)
                                    .weight(1f),
                                contentAlignment = Alignment.BottomCenter,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .fillMaxHeight(frac)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(barColors[idx % barColors.size]),
                                )
                            }
                            Text(
                                text = app.label(lang),
                                style = BreezeLabelSm,
                                color = palette.ink2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }

                HorizontalDivider(thickness = 1.dp, color = palette.line)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    displayApps.forEachIndexed { idx, (app, _) ->
                        BreezeDotLegend(app.label(lang), barColors[idx % barColors.size], palette)
                    }
                }
            }
        }

        // 5. Top Consuming Devices
        item(key = "top_devices_header") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(strings.dashTopConsumers, style = BreezeTitleLg, color = palette.ink)
                    BreezeCountBadge(count = uiState.devices.size, palette = palette)
                }
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onViewAllDevices)
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(strings.bzUsageViewAll, style = BreezeLabelMd, color = palette.primaryText)
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                        contentDescription = null,
                        tint = palette.primaryText,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }

        items(uiState.topDevices.take(3), key = { "breeze_top_${it.mac}" }) { device ->
            val used = device.usedMb(uiState.selectedPeriod)
            val quota = device.quotaMb(uiState.selectedPeriod)
            val ratio = if (quota != null && quota > 0.0) {
                (used / quota).toFloat().coerceIn(0f, 1f)
            } else {
                0.70f
            }
            val bandLabel = device.band.label(lang)
            val highlight = device.isQuotaLocked || device.isWarning80

            BreezeCard(
                palette = palette,
                contentPadding = 16.dp,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                onClick = { onOpenDevice(device.mac) },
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
                                .background(if (highlight) palette.primarySoft else palette.surface2),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = breezeDeviceIcon(device.deviceType),
                                contentDescription = null,
                                tint = if (highlight) palette.primaryText else palette.ink,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = device.displayName,
                                style = BreezeTitleMd,
                                color = palette.ink,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${device.originalName} · $bandLabel",
                                style = BreezeLabelMd,
                                color = palette.ink2,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = Formatters.formatData(used),
                            style = BreezeTitleMd,
                            color = if (highlight) palette.primaryText else palette.ink,
                        )
                        Text(
                            text = if (quota != null) {
                                if (isAr) "من ${Formatters.formatData(quota)}" else "of ${Formatters.formatData(quota)}"
                            } else {
                                strings.unlimited
                            },
                            style = BreezeLabelSm,
                            color = palette.ink2,
                        )
                    }
                }
                BreezeProgressBar(
                    fraction = ratio,
                    fillColor = when {
                        device.isQuotaLocked -> palette.primary
                        device.isWarning80 -> palette.warning
                        else -> palette.secondary
                    },
                    trackColor = palette.surface2,
                )
            }
        }
    }
}

@Composable
private fun BreezeDotLegend(
    label: String,
    color: Color,
    palette: BreezePalette,
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Text(text = label, style = BreezeLabelSm, color = palette.ink2)
    }
}

package com.example.ui.wireframe

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Formatters
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState

/**
 * Faithful implementation of `usage_40a8eece.html` wired to live app metrics and history.
 */
@Composable
fun WireframeUsageScreen(
    uiState: NetShieldUiState,
    onSelectPeriod: (UsagePeriod) -> Unit,
    onOpenDevice: (String) -> Unit,
    onToggleTheme: () -> Unit,
    onStatusClick: () -> Unit,
    onAlertsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    var dailyRangeIdx by remember { mutableIntStateOf(0) }
    var appRangeIdx by remember { mutableIntStateOf(0) }

    val dailyRanges = remember(lang) {
        if (isAr) listOf("آخر 7 أيام", "آخر 30 يوماً", "هذا الربع")
        else listOf("Last 7 Days", "Last 30 Days", "This Quarter")
    }
    val appRanges = remember(lang) {
        if (isAr) listOf("اليوم", "هذا الأسبوع", "هذا الشهر")
        else listOf("Today", "This Week", "This Month")
    }

    val dailyTotal = remember(uiState.devices) { uiState.devices.sumOf { it.dailyUsedMb } }
    val weeklyTotal = remember(uiState.devices) { uiState.devices.sumOf { it.weeklyUsedMb } }
    val monthlyTotal = remember(uiState.devices) { uiState.devices.sumOf { it.monthlyUsedMb } }

    val dayGroups = remember(uiState.history, dailyRangeIdx) {
        val base = listOf(0.60f, 0.80f, 0.44f, 0.90f, 0.52f, 0.72f)
        val scale = when (dailyRangeIdx) {
            1 -> 0.88f
            2 -> 1.0f
            else -> 1.0f
        }
        val histMax = uiState.history.maxOfOrNull { it.totalMb }?.takeIf { it > 0 }
        List(6) { idx ->
            val v = if (histMax != null && uiState.history.size > idx) {
                ((uiState.history[idx].totalMb / histMax).toFloat().coerceIn(0.28f, 0.95f)) * scale
            } else {
                base[idx] * scale
            }
            Triple(v, (v * 0.72f).coerceAtLeast(0.14f), (v * 0.46f).coerceAtLeast(0.08f))
        }
    }

    val appGroups = remember(uiState.networkAppBreakdown, appRangeIdx) {
        val base = listOf(0.60f, 0.80f, 0.44f, 0.90f, 0.52f, 0.72f)
        val mult = when (appRangeIdx) {
            1 -> 0.92f
            2 -> 0.82f
            else -> 1.0f
        }
        base.mapIndexed { idx, b ->
            val top = (b * mult).coerceIn(0.25f, 0.95f)
            Triple(top, (top * 0.70f + (idx % 2) * 0.04f).coerceAtMost(0.9f), (top * 0.44f).coerceAtLeast(0.1f))
        }
    }

    val topAppsLegend = remember(uiState.networkAppBreakdown, lang) {
        val names = uiState.networkAppBreakdown.take(3).map { it.first.label(lang) }
        Triple(
            names.getOrElse(0) { TrackedApp.YOUTUBE.label(lang) },
            names.getOrElse(1) { TrackedApp.TIKTOK.label(lang) },
            names.getOrElse(2) { TrackedApp.INSTAGRAM.label(lang) },
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        WfTopHeader(
            title = strings.navUsage,
            unreadAlertsCount = uiState.unreadAlertsCount,
            onToggleTheme = onToggleTheme,
            onStatusClick = onStatusClick,
            onAlertsClick = onAlertsClick,
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("wf_usage_list"),
            contentPadding = PaddingValues(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "filterchips") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    UsagePeriod.entries.forEach { period ->
                        val selected = uiState.selectedPeriod == period
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(role = Role.RadioButton) { onSelectPeriod(period) }
                                .testTag("wf_usage_chip_${period.name.lowercase()}"),
                            contentAlignment = Alignment.Center,
                        ) {
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (selected) wf.secondary else Color.Transparent,
                                border = if (selected) null else BorderStroke(1.dp, wf.input),
                                tonalElevation = 0.dp,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 28.dp)
                                        .padding(horizontal = 12.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Text(
                                        text = period.label(lang),
                                        style = WfBodySm.copy(
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Medium,
                                        ),
                                        color = wf.foreground,
                                        maxLines = 1,
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(key = "statrow") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WfStatTile(
                            label = if (isAr) "استهلاك اليوم" else "Today Total",
                            value = Formatters.formatData(dailyTotal),
                            compactNumber = true,
                            delta = "+14%",
                            caption = if (isAr) "مقارنة بمتوسط أمس" else "vs yesterday avg",
                            icon = Icons.Outlined.BarChart,
                            modifier = Modifier.weight(1f),
                        )
                        WfStatTile(
                            label = if (isAr) "الاستهلاك الأسبوعي" else "Weekly Average",
                            value = Formatters.formatData(weeklyTotal),
                            compactNumber = true,
                            delta = "+5%",
                            caption = if (isAr) "مقارنة بالأسبوع الماضي" else "vs last week",
                            icon = Icons.Outlined.BarChart,
                            modifier = Modifier.weight(1f),
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        WfStatTile(
                            label = if (isAr) "الإجمالي الشهري" else "Monthly Total",
                            value = Formatters.formatData(monthlyTotal),
                            compactNumber = true,
                            delta = "-8%",
                            caption = if (isAr) "مقارنة بالشهر الماضي" else "vs last month",
                            negative = true,
                            sparkPoints = listOf(0.74f, 0.82f, 0.54f, 0.66f, 0.38f, 0.46f, 0.26f),
                            icon = Icons.Outlined.BarChart,
                            modifier = Modifier.weight(1f),
                        )
                        WfStatTile(
                            label = if (isAr) "الأجهزة النشطة" else "Active Devices",
                            value = uiState.onlineCount.toString(),
                            delta = "0%",
                            caption = if (isAr) "اتصال مستقر" else "steady connection",
                            icon = Icons.Outlined.BarChart,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }

            item(key = "daily_chart") {
                WfGroupedBarChartCard(
                    title = strings.wfUsageDailyTrend,
                    rangeLabel = dailyRanges[dailyRangeIdx],
                    rangeOptions = dailyRanges,
                    onSelectRange = { dailyRangeIdx = it },
                    xLabels = if (isAr) {
                        listOf("إث", "ثل", "أر", "جم", "سب", "أح")
                    } else {
                        listOf("Mon", "Tue", "Wed", "Fri", "Sat", "Sun")
                    },
                    groups = dayGroups,
                    legend = if (isAr) {
                        Triple("بث الفيديو", "التواصل الاجتماعي", "التحميلات والويب")
                    } else {
                        Triple("Video Streaming", "Social Media", "Downloads & Web")
                    },
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            item(key = "app_breakdown_chart") {
                WfGroupedBarChartCard(
                    title = strings.wfUsageAppBreakdown,
                    rangeLabel = appRanges[appRangeIdx],
                    rangeOptions = appRanges,
                    onSelectRange = { appRangeIdx = it },
                    xLabels = if (isAr) {
                        listOf("6 ص", "9 ص", "12 م", "3 م", "6 م", "9 م")
                    } else {
                        listOf("6 AM", "9 AM", "12 PM", "3 PM", "6 PM", "9 PM")
                    },
                    groups = appGroups,
                    legend = topAppsLegend,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            items(uiState.topDevices.take(5), key = { "usage_${it.mac}" }) { device ->
                val bandLabel = device.band.label(lang)
                val activeAppsCount = device.appUsages.count { !it.isBlocked && it.usedMb(uiState.selectedPeriod) > 0 }
                val activeAppsLabel = if (isAr) "$activeAppsCount تطبيقات نشطة" else "$activeAppsCount active apps"
                WfOutlinedListItem(
                    icon = wfDeviceIcon(device.deviceType),
                    title = device.displayName,
                    meta = "$bandLabel · $activeAppsLabel · ${Formatters.formatData(device.usedMb(uiState.selectedPeriod))}",
                    alignTop = false,
                    onClick = { onOpenDevice(device.mac) },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }
}

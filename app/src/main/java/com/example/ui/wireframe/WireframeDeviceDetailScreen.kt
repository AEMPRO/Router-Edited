package com.example.ui.wireframe

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.DeviceType
import com.example.data.model.DeviceUiModel
import com.example.data.model.Formatters
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt

/**
 * Faithful implementation of `device-details_4d5de04c.html`, with the exact back header,
 * Detail Header card + Edit button, 3-line area chart, and interactive app/block controls below.
 */
@Composable
fun WireframeDeviceDetailScreen(
    device: DeviceUiModel?,
    unreadAlertsCount: Int,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onStatusClick: () -> Unit,
    onAlertsClick: () -> Unit,
    onUpdateProfile: (String, DeviceType) -> Unit,
    onBlockPermanent: () -> Unit,
    onBlockTimed: (Int) -> Unit,
    onRestore: () -> Unit,
    onToggleAppBlock: (TrackedApp, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    var rangeIdx by remember { mutableIntStateOf(0) }
    val ranges = remember(lang) {
        if (isAr) listOf("اليوم", "أسبوعي", "شهري") else listOf("Today", "Weekly", "Monthly")
    }
    var showEditDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        WfBackHeader(
            title = if (isAr) "تفاصيل الجهاز" else "Device Details",
            unreadAlertsCount = unreadAlertsCount,
            onBack = onBack,
            onToggleTheme = onToggleTheme,
            onStatusClick = onStatusClick,
            onAlertsClick = onAlertsClick,
        )

        if (device == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(24.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(strings.detailNotFound, style = WfBodySm, color = wf.mutedForeground)
            }
            return@Column
        }

        val bandLabel = device.band.label(lang)

        val period = when (rangeIdx) {
            1 -> UsagePeriod.WEEKLY
            2 -> UsagePeriod.MONTHLY
            else -> UsagePeriod.DAILY
        }

        val topApps = remember(device, period) {
            device.appUsages
                .filter { it.app != TrackedApp.BROWSING }
                .sortedByDescending { it.usedMb(period) }
                .take(3)
        }

        val legend = remember(topApps, lang) {
            Triple(
                (topApps.getOrNull(0)?.app ?: TrackedApp.YOUTUBE).label(lang),
                (topApps.getOrNull(1)?.app ?: TrackedApp.TIKTOK).label(lang),
                (topApps.getOrNull(2)?.app ?: TrackedApp.INSTAGRAM).label(lang),
            )
        }

        val xLabels = when (rangeIdx) {
            1 -> if (isAr) listOf("إث", "ثل", "أر", "خم", "جم", "سب", "أح") else listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
            2 -> if (isAr) listOf("أسبوع 1", "أسبوع 2", "أسبوع 3", "أسبوع 4") else listOf("W1", "W2", "W3", "W4")
            else -> if (isAr) listOf("6 ص", "9 ص", "12 م", "3 م", "6 م", "9 م") else listOf("6 AM", "9 AM", "12 PM", "3 PM", "6 PM", "9 PM")
        }

        val seriesTop = when (rangeIdx) {
            1 -> listOf(0.32f, 0.56f, 0.44f, 0.72f, 0.64f, 0.88f, 0.80f)
            2 -> listOf(0.42f, 0.68f, 0.60f, 0.90f)
            else -> listOf(0.38f, 0.60f, 0.48f, 0.76f, 0.66f, 0.88f, 0.80f, 0.94f)
        }
        val seriesMid = when (rangeIdx) {
            1 -> listOf(0.18f, 0.34f, 0.28f, 0.48f, 0.40f, 0.62f, 0.56f)
            2 -> listOf(0.24f, 0.44f, 0.38f, 0.64f)
            else -> listOf(0.20f, 0.36f, 0.30f, 0.50f, 0.42f, 0.60f, 0.54f, 0.68f)
        }
        val seriesLow = when (rangeIdx) {
            1 -> listOf(0.08f, 0.14f, 0.12f, 0.24f, 0.20f, 0.32f, 0.28f)
            2 -> listOf(0.12f, 0.22f, 0.18f, 0.36f)
            else -> listOf(0.08f, 0.14f, 0.12f, 0.24f, 0.20f, 0.32f, 0.28f, 0.40f)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize().testTag("wf_detail_scroll"),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item(key = "detailheader") {
                Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 16.dp)) {
                    WfCard(contentPadding = 18.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top,
                        ) {
                            Column(
                                modifier = Modifier.weight(1f).padding(end = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = device.displayName,
                                    style = WfH2,
                                    color = wf.foreground,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                Text(
                                    text = if (isAr) {
                                        "متصل عبر $bandLabel · ZTE ZXHN H188A V1.0"
                                    } else {
                                        "Connected via $bandLabel · ZTE ZXHN H188A V1.0"
                                    },
                                    style = WfBodySm,
                                    color = wf.mutedForeground,
                                )
                            }
                            WfDefaultButton(
                                text = strings.edit,
                                onClick = { showEditDialog = true },
                                compact = true,
                                tag = "wf_detail_edit_btn",
                            )
                        }
                    }
                }
            }

            item(key = "chart") {
                WfMultiLineChartCard(
                    title = if (isAr) "توزيع استهلاك التطبيقات" else "App Consumption Breakdown",
                    rangeLabel = ranges[rangeIdx],
                    rangeOptions = ranges,
                    onSelectRange = { rangeIdx = it },
                    xLabels = xLabels,
                    seriesTop = seriesTop,
                    seriesMid = seriesMid,
                    seriesLow = seriesLow,
                    legend = legend,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                )
            }

            item(key = "access_controls") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    if (device.isBlocked) {
                        WfDefaultButton(
                            text = if (isAr) "إعادة التشغيل" else "Restore Access",
                            onClick = onRestore,
                            modifier = Modifier.weight(1f),
                            tag = "wf_detail_restore_btn",
                        )
                    } else {
                        WfDefaultButton(
                            text = if (isAr) "إيقاف 30 د" else "Pause 30m",
                            onClick = { onBlockTimed(30) },
                            modifier = Modifier.weight(1f),
                            tag = "wf_detail_pause_btn",
                        )
                        WfDefaultButton(
                            text = if (isAr) "حظر الجهاز" else "Block Device",
                            onClick = onBlockPermanent,
                            modifier = Modifier.weight(1f),
                            tag = "wf_detail_block_btn",
                        )
                    }
                }
            }

            item(key = "apps_heading") {
                Text(
                    text = if (isAr) "التحكم في التطبيقات" else "App Access Controls",
                    style = WfH4,
                    color = wf.foreground,
                    modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 4.dp),
                )
            }

            items(
                device.appUsages.filter { it.app != TrackedApp.BROWSING },
                key = { "wf_dev_app_${it.app.id}" },
            ) { item ->
                val icon = when (item.app) {
                    TrackedApp.YOUTUBE -> Icons.Outlined.PlayArrow
                    TrackedApp.TIKTOK -> Icons.Outlined.Videocam
                    TrackedApp.INSTAGRAM -> Icons.Outlined.PhotoCamera
                    TrackedApp.FACEBOOK -> Icons.Outlined.Public
                    TrackedApp.NETFLIX -> Icons.Outlined.Movie
                    TrackedApp.SNAPCHAT -> Icons.Outlined.Language
                    TrackedApp.GAMING -> Icons.Outlined.Games
                    TrackedApp.BROWSING -> Icons.Outlined.Block
                }
                val appLabel = item.app.label(lang)
                WfOutlinedListItem(
                    icon = icon,
                    title = appLabel,
                    badge = if (item.isBlocked) strings.wfDetailAppBlocked else strings.wfDetailAppAllowed,
                    meta = "${Formatters.formatData(item.usedMb(period))} · ${Formatters.formatDurationMinutes(item.durationMin(period), lang)}",
                    alignTop = false,
                    trailing = {
                        WfSwitch(
                            checked = item.isBlocked,
                            onCheckedChange = { onToggleAppBlock(item.app, it) },
                            contentDescription = if (isAr) "حظر $appLabel" else "Block $appLabel",
                            tag = "wf_detail_app_switch_${item.app.id}",
                        )
                    },
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }
    }

    if (showEditDialog && device != null) {
        WfEditDeviceDialog(
            device = device,
            onDismiss = { showEditDialog = false },
            onSave = { name, type ->
                onUpdateProfile(name, type)
                showEditDialog = false
            },
        )
    }
}

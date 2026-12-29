package com.example.ui.breeze

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.Formatters
import com.example.data.model.ScheduleRule
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState

@Composable
fun BreezeSchedulesScreen(
    uiState: NetShieldUiState,
    palette: BreezePalette,
    onAddSchedule: (mac: String, daysMask: Int, startMin: Int, endMin: Int, label: String) -> Unit,
    onToggleSchedule: (ScheduleRule, Boolean) -> Unit,
    onDeleteSchedule: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    var selectedRangeChip by remember { mutableIntStateOf(1) }
    var selectedDayIndex by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }

    val dayNums = remember { listOf("28", "29", "30", "31", "1", "2", "3") }
    val dayShortLabels = Formatters.dayLabelsShort(lang)
    val dayLabels = remember(lang) { dayShortLabels.zip(dayNums) }

    val allRules = remember(uiState.devices) {
        uiState.devices.flatMap { device ->
            device.schedules.map { rule -> device.displayName to rule }
        }
    }
    val filteredRules = remember(allRules, selectedRangeChip, selectedDayIndex) {
        when (selectedRangeChip) {
            0 -> allRules.filter { (_, r) -> (r.daysMask and (1 shl selectedDayIndex)) != 0 }
            2 -> allRules.filter { (_, r) -> r.startMinutes in 360..1080 }
            else -> allRules
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize().testTag("breeze_schedules_list"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // 1. Weekly Schedule Calendar Card
        item(key = "calendar_card") {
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
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Text(
                            text = if (isAr) "ديسمبر 2026" else "December 2026",
                            style = BreezeTitleLg,
                            color = palette.ink,
                        )
                        Text(
                            text = if (isAr) "28 ديسمبر – 3 يناير" else "Dec 28 – Jan 3",
                            style = BreezeLabelMd,
                            color = palette.ink2,
                        )
                    }
                    BreezePillButton(
                        text = strings.bzAddScheduleBtn,
                        onClick = { showAddDialog = true },
                        palette = palette,
                        compact = true,
                        tag = "breeze_add_schedule_btn",
                    )
                }

                // Quick range chips
                val rangeChips = if (isAr) {
                    listOf("اليوم", "هذا الأسبوع", "ساعات العمل", "كل الملفات")
                } else {
                    listOf("Today", "This week", "Working hours", "All profiles")
                }
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    rangeChips.forEachIndexed { idx, label ->
                        BreezeFilterChip(
                            text = label,
                            selected = selectedRangeChip == idx,
                            onClick = { selectedRangeChip = idx },
                            palette = palette,
                            tag = "breeze_sched_chip_$idx",
                        )
                    }
                }

                // Week strip + visual timeline blocks
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = palette.background,
                    border = BorderStroke(1.dp, palette.line),
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            dayLabels.forEachIndexed { idx, (day, num) ->
                                val isEndpoint = idx == 0 || idx == dayLabels.lastIndex
                                val isSelected = idx == selectedDayIndex
                                val bg = when {
                                    isSelected -> palette.primary
                                    isEndpoint -> palette.primary.copy(alpha = 0.85f)
                                    else -> palette.primarySoft
                                }
                                val fg = if (isSelected || isEndpoint) palette.onPrimary else palette.onPrimarySoft
                                val shape = when (idx) {
                                    0 -> RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp)
                                    dayLabels.lastIndex -> RoundedCornerShape(topEnd = 12.dp, bottomEnd = 12.dp)
                                    else -> RoundedCornerShape(4.dp)
                                }
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(shape)
                                        .background(bg)
                                        .clickable { selectedDayIndex = idx }
                                        .padding(vertical = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(2.dp),
                                ) {
                                    Text(day, style = BreezeLabelSm, color = fg, maxLines = 1)
                                    Text(num, style = BreezeLabelMd, color = fg)
                                }
                            }
                        }

                        // Visual Time Blocks
                        val timelineEntries = if (filteredRules.isNotEmpty()) {
                            filteredRules.take(5)
                        } else {
                            emptyList()
                        }
                        if (timelineEntries.isEmpty()) {
                            Text(
                                text = strings.bzSchedulesEmpty,
                                style = BreezeLabelMd,
                                color = palette.ink2,
                                modifier = Modifier.padding(vertical = 8.dp),
                            )
                        } else {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                timelineEntries.forEachIndexed { idx, (deviceName, rule) ->
                                    val barColor = when {
                                        !rule.isEnabled -> palette.danger
                                        idx % 3 == 0 -> palette.success
                                        idx % 3 == 1 -> palette.secondary
                                        else -> palette.warning
                                    }
                                    val durationMin = if (rule.endMinutes >= rule.startMinutes) {
                                        rule.endMinutes - rule.startMinutes
                                    } else {
                                        (1440 - rule.startMinutes) + rule.endMinutes
                                    }
                                    val startStr = Formatters.formatClockMinutes(rule.startMinutes, lang)
                                    val durStr = Formatters.formatDurationMinutes(durationMin, lang)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        Text(
                                            text = startStr,
                                            style = BreezeLabelSm,
                                            color = palette.ink2,
                                            modifier = Modifier.width(62.dp),
                                            maxLines = 1,
                                        )
                                        Row(
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(28.dp)
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(palette.surface2),
                                            verticalAlignment = Alignment.CenterVertically,
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .width(6.dp)
                                                    .fillMaxHeight()
                                                    .background(barColor),
                                            )
                                            Text(
                                                text = "$deviceName ${rule.label} · $durStr",
                                                style = BreezeLabelSm,
                                                color = palette.ink,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.padding(horizontal = 8.dp),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Schedule Entries List
        items(filteredRules, key = { (_, rule) -> "breeze_rule_${rule.id}" }) { (deviceName, rule) ->
            val durationMin = if (rule.endMinutes >= rule.startMinutes) {
                rule.endMinutes - rule.startMinutes
            } else {
                (1440 - rule.startMinutes) + rule.endMinutes
            }
            val durStr = Formatters.formatDurationMinutes(durationMin, lang)
            val statusBg: Color
            val statusFg: Color
            val statusLabel: String
            when {
                !rule.isEnabled -> {
                    statusBg = palette.danger
                    statusFg = palette.onDanger
                    statusLabel = strings.bzPausedLabel
                }
                rule.daysMask == 0b1111111 -> {
                    statusBg = palette.warning
                    statusFg = palette.onWarning
                    statusLabel = if (isAr) "متكرر" else "Recurring"
                }
                else -> {
                    statusBg = palette.success
                    statusFg = palette.onSuccess
                    statusLabel = strings.bzActiveLabel
                }
            }
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onToggleSchedule(rule, !rule.isEnabled) },
                shape = RoundedCornerShape(12.dp),
                color = palette.surface2,
                border = BorderStroke(1.dp, palette.line),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(
                        modifier = Modifier.weight(1f).padding(end = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = "$deviceName · ${rule.label}",
                            style = BreezeTitleMd,
                            color = palette.ink,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "${Formatters.formatClockMinutes(rule.startMinutes, lang)} · $durStr · ${Formatters.formatDaysMask(rule.daysMask, lang)}",
                            style = BreezeLabelMd,
                            color = palette.ink2,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        BreezeStatusPill(
                            text = statusLabel,
                            containerColor = statusBg,
                            contentColor = statusFg,
                        )
                        IconButton(onClick = { onDeleteSchedule(rule.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = strings.delete,
                                tint = palette.ink2,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        // 3. Action Bar Card
        item(key = "action_bar") {
            BreezeCard(
                palette = palette,
                contentPadding = 16.dp,
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = null,
                        tint = palette.primaryText,
                        modifier = Modifier.size(18.dp),
                    )
                    Text(
                        text = if (isAr) "${allRules.size} قواعد مفعّلة" else "${allRules.size} profiles configured",
                        style = BreezeLabelMd,
                        color = palette.ink2,
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    BreezePillButton(
                        text = strings.wfFilterAll,
                        onClick = { selectedRangeChip = 1 },
                        palette = palette,
                        variant = BreezeButtonVariant.SECONDARY,
                        modifier = Modifier.weight(1f),
                    )
                    BreezePillButton(
                        text = strings.bzAddScheduleBtn,
                        onClick = { showAddDialog = true },
                        palette = palette,
                        variant = BreezeButtonVariant.PRIMARY,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        BreezeApplyScheduleDialog(
            devices = uiState.devices,
            defaultDayBit = selectedDayIndex,
            palette = palette,
            onDismiss = { showAddDialog = false },
            onSave = { mac, mask, start, end, label ->
                onAddSchedule(mac, mask, start, end, label)
                showAddDialog = false
            },
        )
    }
}

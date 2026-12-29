package com.example.ui.wireframe

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.Formatters
import com.example.data.model.ScheduleRule
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldUiState
import java.text.DateFormatSymbols
import java.util.Calendar
import java.util.Locale

private data class CalCell(
    val day: Int,
    val year: Int,
    val month: Int,
    val inMonth: Boolean,
    val isToday: Boolean,
    val dayOfWeekMaskBit: Int,
)

/**
 * Faithful implementation of `schedules_37cec22b.html` with interactive month calendar,
 * active schedule dots, and sticky bottom "Apply Schedule" action bar.
 */
@Composable
fun WireframeSchedulesScreen(
    uiState: NetShieldUiState,
    onToggleTheme: () -> Unit,
    onStatusClick: () -> Unit,
    onAlertsClick: () -> Unit,
    onAddSchedule: (mac: String, daysMask: Int, startMinutes: Int, endMinutes: Int, label: String) -> Unit,
    onToggleSchedule: (ScheduleRule, Boolean) -> Unit,
    onDeleteSchedule: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    val todayCal = remember { Calendar.getInstance() }
    var displayYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var displayMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedYear by remember { mutableIntStateOf(todayCal.get(Calendar.YEAR)) }
    var selectedMonth by remember { mutableIntStateOf(todayCal.get(Calendar.MONTH)) }
    var selectedDay by remember { mutableIntStateOf(todayCal.get(Calendar.DAY_OF_MONTH)) }
    var showApplyDialog by remember { mutableStateOf(false) }

    val allSchedules = remember(uiState.devices) {
        uiState.devices.flatMap { dev ->
            dev.schedules.map { rule -> dev.displayName to rule }
        }
    }
    val enabledDayMask = remember(allSchedules) {
        allSchedules
            .filter { it.second.isEnabled }
            .fold(0) { acc, pair -> acc or pair.second.daysMask }
    }

    val monthTitle = remember(displayYear, displayMonth, lang) {
        val locale = if (isAr) Locale("ar") else Locale.US
        val monthName = DateFormatSymbols(locale).months[displayMonth]
        "$monthName $displayYear"
    }

    val cells = remember(displayYear, displayMonth) {
        buildMonthCells(displayYear, displayMonth, todayCal)
    }

    val selectedDayBit = remember(selectedYear, selectedMonth, selectedDay) {
        val c = Calendar.getInstance().apply { set(selectedYear, selectedMonth, selectedDay) }
        calendarDayToMaskBit(c.get(Calendar.DAY_OF_WEEK))
    }

    val selectedDaySchedules = remember(allSchedules, selectedDayBit) {
        allSchedules.filter { (it.second.daysMask and (1 shl selectedDayBit)) != 0 }
    }

    val weekdayHeaders = remember(lang) {
        if (isAr) {
            listOf("إث", "ثل", "أر", "خم", "جم", "سب", "أح")
        } else {
            listOf("M", "T", "W", "T", "F", "S", "S")
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        WfTopHeader(
            title = strings.navSchedules,
            unreadAlertsCount = uiState.unreadAlertsCount,
            onToggleTheme = onToggleTheme,
            onStatusClick = onStatusClick,
            onAlertsClick = onAlertsClick,
        )

        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().testTag("wf_schedules_scroll"),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(key = "calendar_card") {
                WfCard(
                    contentPadding = 12.dp,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        WfGhostIconButton(
                            icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                            contentDescription = if (isAr) "الشهر السابق" else "Previous month",
                            onClick = {
                                if (displayMonth == 0) {
                                    displayMonth = 11
                                    displayYear -= 1
                                } else {
                                    displayMonth -= 1
                                }
                            },
                            tag = "wf_cal_prev",
                        )
                        Text(
                            text = monthTitle,
                            style = WfLabelSm,
                            color = wf.foreground,
                        )
                        WfGhostIconButton(
                            icon = Icons.AutoMirrored.Outlined.KeyboardArrowRight,
                            contentDescription = if (isAr) "الشهر التالي" else "Next month",
                            onClick = {
                                if (displayMonth == 11) {
                                    displayMonth = 0
                                    displayYear += 1
                                } else {
                                    displayMonth += 1
                                }
                            },
                            tag = "wf_cal_next",
                        )
                    }

                    Row(modifier = Modifier.fillMaxWidth()) {
                        weekdayHeaders.forEach { d ->
                            Box(
                                modifier = Modifier.weight(1f).height(24.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Text(text = d, style = WfXs, color = wf.mutedForeground)
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        cells.chunked(7).forEach { week ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                            ) {
                                week.forEach { cell ->
                                    val isSelected =
                                        cell.year == selectedYear && cell.month == selectedMonth && cell.day == selectedDay
                                    val hasDot =
                                        cell.inMonth && (enabledDayMask and (1 shl cell.dayOfWeekMaskBit)) != 0
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .aspectRatio(1f)
                                            .defaultMinSize(minHeight = 32.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) wf.accent else Color.Transparent)
                                            .then(
                                                when {
                                                    isSelected -> Modifier.border(
                                                        1.dp,
                                                        wf.input,
                                                        RoundedCornerShape(8.dp),
                                                    )
                                                    cell.isToday -> Modifier.border(
                                                        1.dp,
                                                        wf.border,
                                                        RoundedCornerShape(8.dp),
                                                    )
                                                    else -> Modifier
                                                }
                                            )
                                            .clickable(role = Role.Button) {
                                                selectedYear = cell.year
                                                selectedMonth = cell.month
                                                selectedDay = cell.day
                                                if (!cell.inMonth) {
                                                    displayYear = cell.year
                                                    displayMonth = cell.month
                                                }
                                            }
                                            .alpha(if (cell.inMonth) 1f else 0.5f),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(
                                            text = cell.day.toString(),
                                            style = WfLabelSm.copy(
                                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                                fontFeatureSettings = "tnum",
                                            ),
                                            color = if (cell.inMonth) wf.foreground else wf.mutedForeground,
                                            textAlign = TextAlign.Center,
                                        )
                                        if (hasDot) {
                                            Box(
                                                modifier = Modifier
                                                    .align(Alignment.Center)
                                                    .offset(y = 10.dp)
                                                    .size(4.dp)
                                                    .clip(CircleShape)
                                                    .background(wf.w60),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (selectedDaySchedules.isNotEmpty()) {
                item(key = "active_schedules_head") {
                    Text(
                        text = strings.wfActiveRulesTitle,
                        style = WfH4,
                        color = wf.foreground,
                        modifier = Modifier.padding(top = 4.dp),
                    )
                }
                items(selectedDaySchedules, key = { "${it.second.mac}_${it.second.id}" }) { (deviceName, rule) ->
                    WfOutlinedListItem(
                        icon = Icons.Outlined.CalendarMonth,
                        title = rule.label.ifBlank { deviceName },
                        subtitle = deviceName,
                        meta = "${Formatters.formatClockMinutes(rule.startMinutes, lang)} - ${Formatters.formatClockMinutes(rule.endMinutes, lang)}",
                        alignTop = false,
                        trailing = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                WfGhostIconButton(
                                    icon = Icons.Outlined.DeleteOutline,
                                    contentDescription = strings.delete,
                                    onClick = { onDeleteSchedule(rule.id) },
                                )
                                WfSwitch(
                                    checked = rule.isEnabled,
                                    onCheckedChange = { onToggleSchedule(rule, it) },
                                    contentDescription = if (isAr) "تفعيل أو تعطيل القاعدة" else "Toggle schedule",
                                )
                            }
                        },
                    )
                }
            }
        }

        // Sticky bottom action bar (`actionbar`)
        Column(modifier = Modifier.fillMaxWidth().background(wf.background)) {
            HorizontalDivider(thickness = 1.dp, color = wf.border)
            Box(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                WfDefaultButton(
                    text = strings.wfDialogApplySchedule,
                    onClick = { showApplyDialog = true },
                    tag = "wf_apply_schedule_button",
                )
            }
        }
    }

    if (showApplyDialog) {
        WfApplyScheduleDialog(
            devices = uiState.devices,
            defaultDayBit = selectedDayBit,
            onDismiss = { showApplyDialog = false },
            onSave = { mac, daysMask, startMin, endMin, label ->
                onAddSchedule(mac, daysMask, startMin, endMin, label)
                showApplyDialog = false
            },
        )
    }
}

private fun calendarDayToMaskBit(dayOfWeek: Int): Int = when (dayOfWeek) {
    Calendar.SATURDAY -> 0
    Calendar.SUNDAY -> 1
    Calendar.MONDAY -> 2
    Calendar.TUESDAY -> 3
    Calendar.WEDNESDAY -> 4
    Calendar.THURSDAY -> 5
    Calendar.FRIDAY -> 6
    else -> 0
}

private fun buildMonthCells(year: Int, month: Int, todayCal: Calendar): List<CalCell> {
    val first = Calendar.getInstance().apply {
        set(year, month, 1)
    }
    val daysInMonth = first.getActualMaximum(Calendar.DAY_OF_MONTH)
    // Monday-first column index (0 = Mon .. 6 = Sun)
    val firstCol = (first.get(Calendar.DAY_OF_WEEK) + 5) % 7

    val prevCal = (first.clone() as Calendar).apply { add(Calendar.MONTH, -1) }
    val prevDays = prevCal.getActualMaximum(Calendar.DAY_OF_MONTH)
    val prevYear = prevCal.get(Calendar.YEAR)
    val prevMonth = prevCal.get(Calendar.MONTH)

    val nextCal = (first.clone() as Calendar).apply { add(Calendar.MONTH, 1) }
    val nextYear = nextCal.get(Calendar.YEAR)
    val nextMonth = nextCal.get(Calendar.MONTH)

    val tY = todayCal.get(Calendar.YEAR)
    val tM = todayCal.get(Calendar.MONTH)
    val tD = todayCal.get(Calendar.DAY_OF_MONTH)

    val list = ArrayList<CalCell>(42)
    for (i in 0 until firstCol) {
        val d = prevDays - firstCol + 1 + i
        val c = Calendar.getInstance().apply { set(prevYear, prevMonth, d) }
        list += CalCell(
            day = d,
            year = prevYear,
            month = prevMonth,
            inMonth = false,
            isToday = (prevYear == tY && prevMonth == tM && d == tD),
            dayOfWeekMaskBit = calendarDayToMaskBit(c.get(Calendar.DAY_OF_WEEK)),
        )
    }
    for (d in 1..daysInMonth) {
        val c = Calendar.getInstance().apply { set(year, month, d) }
        list += CalCell(
            day = d,
            year = year,
            month = month,
            inMonth = true,
            isToday = (year == tY && month == tM && d == tD),
            dayOfWeekMaskBit = calendarDayToMaskBit(c.get(Calendar.DAY_OF_WEEK)),
        )
    }
    val remaining = (7 - (list.size % 7)) % 7
    for (d in 1..remaining) {
        val c = Calendar.getInstance().apply { set(nextYear, nextMonth, d) }
        list += CalCell(
            day = d,
            year = nextYear,
            month = nextMonth,
            inMonth = false,
            isToday = (nextYear == tY && nextMonth == tM && d == tD),
            dayOfWeekMaskBit = calendarDayToMaskBit(c.get(Calendar.DAY_OF_WEEK)),
        )
    }
    return list
}

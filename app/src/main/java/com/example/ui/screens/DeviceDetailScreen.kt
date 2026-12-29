package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DataUsage
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults.SecondaryIndicator
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.vector.ImageVector
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.model.AccessStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.AppUsageItem
import com.example.data.model.DeviceType
import com.example.data.model.DeviceUiModel
import com.example.data.model.DnsProvider
import com.example.data.model.Formatters
import com.example.data.model.QuotaPeriodType
import com.example.data.model.ScheduleRule
import com.example.data.model.TrackedApp
import com.example.data.model.UsagePeriod
import com.example.ui.components.AppBreakdownBars
import com.example.ui.components.BlockOptionsBottomSheet
import com.example.ui.components.CountdownTimerText
import com.example.ui.components.DeviceTypeBadge
import com.example.ui.components.EmptyStateView
import com.example.ui.components.GlowCard
import com.example.ui.components.PeriodSegmentedControl
import com.example.ui.components.QuotaProgressBar
import com.example.ui.components.RadialUsageGauge
import com.example.ui.components.StatusPill
import com.example.ui.components.deviceStatusColor
import com.example.ui.components.deviceStatusContainer
import com.example.ui.components.deviceStatusIcon
import com.example.ui.theme.MonoCodeSmall
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.NetShieldThemeExt
import kotlinx.coroutines.flow.StateFlow

@Composable
fun DeviceDetailScreen(
    device: DeviceUiModel?,
    appMode: AppMode,
    dnsProvider: DnsProvider,
    selectedPeriod: UsagePeriod,
    countdownNowMs: StateFlow<Long>,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onSelectPeriod: (UsagePeriod) -> Unit,
    onUpdateProfile: (String, DeviceType) -> Unit,
    onBlockPermanent: () -> Unit,
    onBlockTimed: (Int) -> Unit,
    onBlockPeriod: (Long, Long) -> Unit,
    onRestore: () -> Unit,
    onToggleAppBlock: (TrackedApp, Boolean) -> Unit,
    onAddSchedule: (Int, Int, Int, String) -> Unit,
    onToggleSchedule: (ScheduleRule, Boolean) -> Unit,
    onDeleteSchedule: (Long) -> Unit,
    onUpdateQuotas: (Double?, Double?, Double?) -> Unit,
    onIncreaseQuota: (QuotaPeriodType, Double) -> Unit,
    onResetUsage: (QuotaPeriodType) -> Unit,
    onSimulateUsage: (Double) -> Unit,
    modifier: Modifier = Modifier,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val isAr = lang == AppLanguage.ARABIC
    if (device == null) {
        Column(modifier = modifier.fillMaxSize().padding(16.dp)) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = strings.back)
            }
            EmptyStateView(
                title = strings.detailNotFound,
                subtitle = if (isAr) "ارجع لقائمة الأجهزة واختر جهازاً آخر." else "Return to devices list and choose another device.",
            )
        }
        return
    }

    val statusColors = NetShieldThemeExt.status
    val accent = deviceStatusColor(device)
    val container = deviceStatusContainer(device)

    val tabs = remember(lang) {
        listOf(
            (if (isAr) "التطبيقات" else "Apps") to Icons.Rounded.Apps,
            strings.navSchedules to Icons.Rounded.Schedule,
            (if (isAr) "الحصة" else "Quotas") to Icons.Rounded.DataUsage,
        )
    }
    val tabPagerState = rememberPagerState(initialPage = 0, pageCount = { tabs.size })
    val fastFlingBehavior = PagerDefaults.flingBehavior(
        state = tabPagerState,
        pagerSnapDistance = PagerSnapDistance.atMost(1),
        snapPositionalThreshold = 0.16f,
        snapAnimationSpec = spring(
            stiffness = 750f,
            dampingRatio = Spring.DampingRatioNoBouncy,
        ),
    )
    val coroutineScope = rememberCoroutineScope()

    var showBlockSheet by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var showAddScheduleDialog by remember { mutableStateOf(false) }
    var showQuotaDialog by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxSize()) {
        // Top App Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("device_detail_back")) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = strings.back,
                        tint = MaterialTheme.colorScheme.onBackground,
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.displayName,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Text(
                        text = device.originalName,
                        style = MonoCodeSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            val isDark = NetShieldThemeExt.tokens.isDark
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onToggleTheme,
                    modifier = Modifier.testTag("device_detail_theme_toggle"),
                ) {
                    Icon(
                        imageVector = if (isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                        contentDescription = strings.toggleThemeCd,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
                IconButton(
                    onClick = { showEditDialog = true },
                    modifier = Modifier.testTag("edit_device_profile_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = strings.detailEditDialogTitle,
                        tint = MaterialTheme.colorScheme.secondary,
                    )
                }
            }
        }

        val tokens = NetShieldThemeExt.tokens
        // Tabs synced with HorizontalPager (isolated recomposition scope)
        DeviceDetailTabBar(
            tabs = tabs,
            selectedTabProvider = { tabPagerState.targetPage },
            isWireframe = tokens.isWireframe,
            onSelectTab = { idx ->
                coroutineScope.launch {
                    if (tabPagerState.currentPage != idx || tabPagerState.isScrollInProgress) {
                        tabPagerState.scrollToPage(idx)
                    }
                }
            },
        )

        // Compact pinned Device Status & Control Header Card
        Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
            GlowCard(
                borderColor = if (device.isQuotaLocked) statusColors.danger.copy(alpha = 0.65f) else accent.copy(alpha = 0.35f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    DeviceTypeBadge(deviceType = device.deviceType, accentColor = accent, size = 50.dp)
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        StatusPill(
                            text = device.accessStatus.label(lang),
                            color = accent,
                            containerColor = container,
                            icon = deviceStatusIcon(device.accessStatus),
                        )
                        Text(
                            text = "IP: ${device.ipAddress}  •  ${device.band.label(lang)}",
                            style = MonoCodeSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Text(
                            text = "MAC: ${device.mac}",
                            style = MonoCodeSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                if (device.isQuotaLocked) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = statusColors.dangerContainer,
                        border = BorderStroke(1.dp, statusColors.danger.copy(alpha = 0.55f)),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = statusColors.danger, modifier = Modifier.size(18.dp))
                            Text(
                                text = if (isAr) {
                                    "مقفول تلقائياً لتجاوز 100% من الحصة ال${device.lockedReasonPeriod?.labelAr ?: "محددة"} حتى تعيد تشغيله أو تزيد الحصة."
                                } else {
                                    "Auto-locked after exceeding 100% of the ${device.lockedReasonPeriod?.labelEn ?: "configured"} quota until you restore or raise it."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                } else if ((device.accessStatus == AccessStatus.BLOCKED_TIMED || device.accessStatus == AccessStatus.BLOCKED_PERIOD) &&
                    device.blockUntilEpochMs != null
                ) {
                    Spacer(modifier = Modifier.height(10.dp))
                    CountdownTimerText(
                        blockUntilEpochMs = device.blockUntilEpochMs,
                        nowFlow = countdownNowMs,
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (device.isBlocked) {
                        Button(
                            onClick = onRestore,
                            modifier = Modifier.weight(1f).height(48.dp).testTag("detail_restore_button"),
                            shape = RoundedCornerShape(tokens.buttonCornerRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (tokens.isWireframe) MaterialTheme.colorScheme.primary else statusColors.safe,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.devicesRestoreNet, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    } else {
                        Button(
                            onClick = { showBlockSheet = true },
                            modifier = Modifier.weight(1f).height(48.dp).testTag("detail_block_button"),
                            shape = RoundedCornerShape(tokens.buttonCornerRadius),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = statusColors.danger,
                                contentColor = MaterialTheme.colorScheme.onError,
                            ),
                        ) {
                            Icon(Icons.Rounded.Block, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strings.blockNow, fontWeight = FontWeight.Bold, maxLines = 1)
                        }
                    }
                }
            }
        }

        // Swipeable HorizontalPager for the 3 device tabs
        HorizontalPager(
            state = tabPagerState,
            beyondViewportPageCount = 1,
            flingBehavior = fastFlingBehavior,
            modifier = Modifier.fillMaxSize().testTag("device_detail_pager"),
        ) { page ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 2.dp, bottom = 32.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                when (page) {
                0 -> {
                    item {
                        PeriodSegmentedControl(
                            selected = selectedPeriod,
                            onSelect = onSelectPeriod,
                        )
                    }
                    item {
                        val periodUsage = device.usedMb(selectedPeriod)
                        val periodDuration = device.durationMin(selectedPeriod)
                        val periodQuota = device.quotaMb(selectedPeriod)
                        GlowCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                RadialUsageGauge(
                                    usedMb = periodUsage,
                                    quotaMb = periodQuota,
                                    label = selectedPeriod.label(lang),
                                    size = 132.dp,
                                )
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = if (isAr) "مدة الاستخدام خلال الفترة" else "Active Usage Time",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    Text(
                                        text = Formatters.formatDurationMinutes(periodDuration, lang),
                                        style = MonoMetricMedium.copy(fontSize = MonoMetricMedium.fontSize * 1.25f),
                                        color = MaterialTheme.colorScheme.secondary,
                                    )
                                    Text(
                                        text = if (dnsProvider == DnsProvider.NONE) {
                                            if (isAr) "تفاصيل التطبيقات عبر وضع المعاينة" else "App details via preview mode"
                                        } else {
                                            "DNS: ${dnsProvider.label(lang)}"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                        }
                    }

                    // Breakdown Chart
                    val breakdownPairs = device.appUsages
                        .filter { it.usedMb(selectedPeriod) > 0.0 }
                        .sortedByDescending { it.usedMb(selectedPeriod) }
                        .map { it.app to it.usedMb(selectedPeriod) }
                    if (breakdownPairs.isNotEmpty()) {
                        item {
                            GlowCard {
                                Text(
                                    text = strings.analyticsTopApps,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                AppBreakdownBars(items = breakdownPairs)
                            }
                        }
                    }

                    // Per-app blocking switches
                    item {
                        Text(
                            text = strings.detailAppsTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                    }

                    val blockableUsages = device.appUsages
                        .filter { it.app != TrackedApp.BROWSING }
                        .sortedByDescending { it.usedMb(selectedPeriod) }

                    items(blockableUsages, key = { "app_${it.app.id}" }) { item ->
                        AppControlRow(
                            item = item,
                            period = selectedPeriod,
                            onToggle = { blocked -> onToggleAppBlock(item.app, blocked) },
                        )
                    }
                }

                1 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = strings.detailSchedulesTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground,
                                modifier = Modifier.weight(1f),
                            )
                            Button(
                                onClick = { showAddScheduleDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("add_schedule_button"),
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(strings.add)
                            }
                        }
                    }

                    if (device.schedules.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = strings.detailNoSchedules,
                                subtitle = if (isAr) "الإنترنت متاح طوال اليوم. أضف موعداً لتحديد ساعات تشغيل الإنترنت لهذا الجهاز." else "Add a schedule to restrict when this device can access the network.",
                                icon = Icons.Rounded.Schedule,
                            )
                        }
                    } else {
                        items(device.schedules, key = { "sch_${it.id}" }) { rule ->
                            ScheduleRuleCard(
                                rule = rule,
                                onToggle = { enabled -> onToggleSchedule(rule, enabled) },
                                onDelete = { onDeleteSchedule(rule.id) },
                            )
                        }
                    }
                }

                2 -> {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.detailQuotasTitle,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                )
                                Text(
                                    text = if (isAr) "عند تجاوز 100% يُفصل الجهاز ولا يعود إلا يدوياً منك." else "Alerts at 80% and auto-locks at 100%.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            OutlinedButton(
                                onClick = { showQuotaDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("edit_quotas_button"),
                            ) {
                                Text(strings.edit)
                            }
                        }
                    }

                    item {
                        QuotaCard(
                            title = strings.detailDailyLimitGb,
                            usedMb = device.dailyUsedMb,
                            quotaMb = device.dailyQuotaMb,
                            onAdd500 = { onIncreaseQuota(QuotaPeriodType.DAILY, 512.0) },
                            onAdd1Gb = { onIncreaseQuota(QuotaPeriodType.DAILY, 1024.0) },
                            onReset = { onResetUsage(QuotaPeriodType.DAILY) },
                        )
                    }
                    item {
                        QuotaCard(
                            title = strings.detailWeeklyLimitGb,
                            usedMb = device.weeklyUsedMb,
                            quotaMb = device.weeklyQuotaMb,
                            onAdd500 = { onIncreaseQuota(QuotaPeriodType.WEEKLY, 1024.0) },
                            onAdd1Gb = { onIncreaseQuota(QuotaPeriodType.WEEKLY, 5120.0) },
                            onReset = { onResetUsage(QuotaPeriodType.WEEKLY) },
                            quickLabelA = "+1 GB",
                            quickLabelB = "+5 GB",
                        )
                    }
                    item {
                        QuotaCard(
                            title = strings.detailMonthlyLimitGb,
                            usedMb = device.monthlyUsedMb,
                            quotaMb = device.monthlyQuotaMb,
                            onAdd500 = { onIncreaseQuota(QuotaPeriodType.MONTHLY, 5120.0) },
                            onAdd1Gb = { onIncreaseQuota(QuotaPeriodType.MONTHLY, 10240.0) },
                            onReset = { onResetUsage(QuotaPeriodType.MONTHLY) },
                            quickLabelA = "+5 GB",
                            quickLabelB = "+10 GB",
                        )
                    }

                    // Preview mode simulator card to experience 80% warning & 100% auto-lock immediately!
                    if (appMode == AppMode.PREVIEW) {
                        item {
                            GlowCard(
                                borderColor = statusColors.cyan.copy(alpha = 0.4f),
                                backgroundColor = statusColors.cyanContainer.copy(alpha = 0.45f),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Icon(Icons.Rounded.Speed, contentDescription = null, tint = statusColors.cyan)
                                    Text(
                                        text = if (isAr) "محاكاة استهلاك (وضع المعاينة)" else "Usage Simulator (Preview)",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = statusColors.cyan,
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (isAr) "جرّب إضافة استهلاك وهمي لاختبار تنبيه 80% والفصل التلقائي عند 100%." else "Add simulated traffic to test 80% warning and 100% auto-lock.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    OutlinedButton(
                                        onClick = { onSimulateUsage(512.0) },
                                        modifier = Modifier.weight(1f).testTag("simulate_usage_500"),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text("+512 MB")
                                    }
                                    Button(
                                        onClick = { onSimulateUsage(1024.0) },
                                        modifier = Modifier.weight(1f).testTag("simulate_usage_1gb"),
                                        shape = RoundedCornerShape(12.dp),
                                    ) {
                                        Text("+1 GB")
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    }

    if (showBlockSheet) {
        BlockOptionsBottomSheet(
            deviceName = device.displayName,
            onDismiss = { showBlockSheet = false },
            onBlockPermanent = {
                onBlockPermanent()
                showBlockSheet = false
            },
            onBlockTimed = { mins ->
                onBlockTimed(mins)
                showBlockSheet = false
            },
            onBlockPeriod = { start, end ->
                onBlockPeriod(start, end)
                showBlockSheet = false
            },
        )
    }

    if (showEditDialog) {
        EditDeviceProfileDialog(
            initialName = device.displayName,
            initialType = device.deviceType,
            onDismiss = { showEditDialog = false },
            onSave = { name, type ->
                onUpdateProfile(name, type)
                showEditDialog = false
            },
        )
    }

    if (showAddScheduleDialog) {
        AddScheduleDialog(
            onDismiss = { showAddScheduleDialog = false },
            onSave = { mask, startMin, endMin, label ->
                onAddSchedule(mask, startMin, endMin, label)
                showAddScheduleDialog = false
            },
        )
    }

    if (showQuotaDialog) {
        EditQuotasDialog(
            dailyMb = device.dailyQuotaMb,
            weeklyMb = device.weeklyQuotaMb,
            monthlyMb = device.monthlyQuotaMb,
            onDismiss = { showQuotaDialog = false },
            onSave = { d, w, m ->
                onUpdateQuotas(d, w, m)
                showQuotaDialog = false
            },
        )
    }
}

@Composable
private fun AppControlRow(
    item: AppUsageItem,
    period: UsagePeriod,
    onToggle: (Boolean) -> Unit,
) {
    val statusColors = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val appLabel = item.app.label(lang)
    val tileShape = RoundedCornerShape(if (tokens.isWireframe) tokens.iconTileCornerRadius else 12.dp)
    GlowCard(
        borderColor = if (item.isBlocked) statusColors.danger.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outline,
        cornerRadius = if (tokens.isWireframe) tokens.cardCornerRadius else 16.dp,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(tileShape)
                    .background(
                        if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer
                        else item.app.color.copy(alpha = 0.16f)
                    )
                    .border(
                        1.dp,
                        if (tokens.isWireframe) MaterialTheme.colorScheme.outline
                        else item.app.color.copy(alpha = 0.4f),
                        tileShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = appLabel.take(1),
                    style = MaterialTheme.typography.titleMedium,
                    color = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else item.app.color,
                    fontWeight = FontWeight.Bold,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appLabel,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${Formatters.formatData(item.usedMb(period))} • ${Formatters.formatDurationMinutes(item.durationMin(period), lang)}",
                    style = tokens.codeSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (item.isBlocked) strings.wfDetailAppBlocked else strings.wfDetailAppAllowed,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isBlocked) statusColors.danger else statusColors.safe,
                    fontWeight = FontWeight.Bold,
                )
                Switch(
                    checked = !item.isBlocked,
                    onCheckedChange = { allowed -> onToggle(!allowed) },
                    modifier = Modifier.testTag("app_switch_${item.app.id}"),
                    colors = if (tokens.isWireframe) {
                        SwitchDefaults.colors(
                            checkedThumbColor = MaterialTheme.colorScheme.onPrimary,
                            checkedTrackColor = MaterialTheme.colorScheme.primary,
                            uncheckedThumbColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            uncheckedTrackColor = MaterialTheme.colorScheme.secondaryContainer,
                            uncheckedBorderColor = MaterialTheme.colorScheme.outline,
                        )
                    } else {
                        SwitchDefaults.colors(
                            checkedThumbColor = statusColors.safe,
                            checkedTrackColor = statusColors.safeContainer,
                            uncheckedThumbColor = statusColors.danger,
                            uncheckedTrackColor = statusColors.dangerContainer,
                        )
                    },
                )
            }
        }
    }
}

@Composable
private fun ScheduleRuleCard(
    rule: ScheduleRule,
    onToggle: (Boolean) -> Unit,
    onDelete: () -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    GlowCard(cornerRadius = 16.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = rule.label,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = "${Formatters.formatClockMinutes(rule.startMinutes, lang)}  —  ${Formatters.formatClockMinutes(rule.endMinutes, lang)}",
                    style = MonoCodeSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                    text = Formatters.formatDaysMask(rule.daysMask, lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Switch(
                    checked = rule.isEnabled,
                    onCheckedChange = onToggle,
                )
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteOutline,
                        contentDescription = strings.delete,
                        tint = NetShieldThemeExt.status.danger,
                    )
                }
            }
        }
    }
}

@Composable
private fun QuotaCard(
    title: String,
    usedMb: Double,
    quotaMb: Double?,
    onAdd500: () -> Unit,
    onAdd1Gb: () -> Unit,
    onReset: () -> Unit,
    quickLabelA: String = "+512 MB",
    quickLabelB: String = "+1 GB",
) {
    val statusColors = NetShieldThemeExt.status
    val strings = NetShieldThemeExt.strings
    GlowCard(cornerRadius = 18.dp) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = quotaMb?.let { Formatters.formatData(it) } ?: strings.unlimited,
                style = MonoCodeSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.secondary,
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        if (quotaMb != null && quotaMb > 0.0) {
            QuotaProgressBar(usedMb = usedMb, quotaMb = quotaMb)
        } else {
            Text(
                text = Formatters.formatData(usedMb),
                style = MonoCodeSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            OutlinedButton(
                onClick = onAdd500,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
            ) {
                Text(quickLabelA, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = onAdd1Gb,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
            ) {
                Text(quickLabelB, style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
            }
            OutlinedButton(
                onClick = onReset,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, statusColors.warning.copy(alpha = 0.5f)),
                contentPadding = PaddingValues(horizontal = 4.dp, vertical = 10.dp),
            ) {
                Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = statusColors.warning, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(2.dp))
                Text(strings.reset, style = MaterialTheme.typography.labelMedium, color = statusColors.warning, maxLines = 1, softWrap = false)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EditDeviceProfileDialog(
    initialName: String,
    initialType: DeviceType,
    onDismiss: () -> Unit,
    onSave: (String, DeviceType) -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var name by remember { mutableStateOf(initialName) }
    var type by remember { mutableStateOf(initialType) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(strings.detailEditDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.detailCustomNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(strings.detailDeviceTypeLabel, style = MaterialTheme.typography.labelLarge)
                Row(
                    modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    DeviceType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = { type = t },
                            label = { Text(t.label(lang)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary,
                            ),
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(name.ifBlank { initialName }, type) }) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddScheduleDialog(
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int, String) -> Unit,
) {
    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    var label by remember(lang) { mutableStateOf(strings.detailScheduleDefaultLabel) }
    var daysMask by remember { mutableIntStateOf(0b1111111) }
    var startHour by remember { mutableIntStateOf(14) }
    var endHour by remember { mutableIntStateOf(22) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(strings.detailAddScheduleTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = label,
                    onValueChange = { label = it },
                    label = { Text(strings.detailScheduleNameLabel) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(strings.detailWeekdaysLabel, style = MaterialTheme.typography.labelLarge)
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Formatters.dayLabelsShort(lang).forEachIndexed { idx, day ->
                        val selected = (daysMask and (1 shl idx)) != 0
                        FilterChip(
                            selected = selected,
                            onClick = {
                                daysMask = if (selected) daysMask and (1 shl idx).inv() else daysMask or (1 shl idx)
                            },
                            label = { Text(day, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.secondary,
                            ),
                        )
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeStepperRow(
                        label = strings.detailFromTime,
                        formattedTime = Formatters.formatClockMinutes(startHour * 60, lang),
                        onMinus = { startHour = (startHour + 23) % 24 },
                        onPlus = { startHour = (startHour + 1) % 24 },
                    )
                    TimeStepperRow(
                        label = strings.detailToTime,
                        formattedTime = Formatters.formatClockMinutes(endHour * 60, lang),
                        onMinus = { endHour = (endHour + 23) % 24 },
                        onPlus = { endHour = (endHour + 1) % 24 },
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(daysMask, startHour * 60, endHour * 60, label) }) { Text(strings.add) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun TimeStepperRow(
    label: String,
    formattedTime: String,
    onMinus: () -> Unit,
    onPlus: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TextButton(onClick = onMinus) { Text("-", style = MaterialTheme.typography.titleMedium) }
                Text(formattedTime, style = MonoCodeSmall.copy(fontWeight = FontWeight.Bold), color = MaterialTheme.colorScheme.secondary)
                TextButton(onClick = onPlus) { Text("+", style = MaterialTheme.typography.titleMedium) }
            }
        }
    }
}

@Composable
private fun EditQuotasDialog(
    dailyMb: Double?,
    weeklyMb: Double?,
    monthlyMb: Double?,
    onDismiss: () -> Unit,
    onSave: (Double?, Double?, Double?) -> Unit,
) {
    val strings = NetShieldThemeExt.strings
    var dailyGb by remember { mutableStateOf(dailyMb?.let { (it / 1024.0).toString().take(5) }.orEmpty()) }
    var weeklyGb by remember { mutableStateOf(weeklyMb?.let { (it / 1024.0).toString().take(5) }.orEmpty()) }
    var monthlyGb by remember { mutableStateOf(monthlyMb?.let { (it / 1024.0).toString().take(5) }.orEmpty()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text(strings.detailEditQuotasDialogTitle) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = strings.detailLeaveBlankUnlimited,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                OutlinedTextField(
                    value = dailyGb,
                    onValueChange = { dailyGb = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.detailDailyLimitGb) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = weeklyGb,
                    onValueChange = { weeklyGb = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.detailWeeklyLimitGb) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = monthlyGb,
                    onValueChange = { monthlyGb = it.filter { c -> c.isDigit() || c == '.' } },
                    label = { Text(strings.detailMonthlyLimitGb) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val d = dailyGb.toDoubleOrNull()?.let { it * 1024.0 }
                    val w = weeklyGb.toDoubleOrNull()?.let { it * 1024.0 }
                    val m = monthlyGb.toDoubleOrNull()?.let { it * 1024.0 }
                    onSave(d, w, m)
                }
            ) { Text(strings.save) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        },
    )
}

@Composable
private fun DeviceDetailTabBar(
    tabs: List<Pair<String, ImageVector>>,
    selectedTabProvider: () -> Int,
    isWireframe: Boolean,
    onSelectTab: (Int) -> Unit,
) {
    val selectedTab by remember(selectedTabProvider) {
        derivedStateOf { selectedTabProvider() }
    }
    TabRow(
        selectedTabIndex = selectedTab,
        containerColor = MaterialTheme.colorScheme.background,
        contentColor = if (isWireframe) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.secondary,
        indicator = { tabPositions ->
            if (selectedTab in tabPositions.indices) {
                SecondaryIndicator(
                    modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                    color = if (isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                    height = if (isWireframe) 2.dp else 3.dp,
                )
            }
        },
    ) {
        tabs.forEachIndexed { idx, (label, icon) ->
            val selected = selectedTab == idx
            Tab(
                selected = selected,
                onClick = { onSelectTab(idx) },
                modifier = Modifier.testTag("device_detail_tab_$idx"),
                text = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            maxLines = 1,
                        )
                    }
                },
            )
        }
    }
}


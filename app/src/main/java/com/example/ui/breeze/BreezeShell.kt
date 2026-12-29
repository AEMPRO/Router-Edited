package com.example.ui.breeze

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * 5-tab Breeze shell with dynamic RTL/LTR direction, unified sticky header,
 * 5 bottom tabs, Light/Dark toggle, and 8 accent presets.
 */
@Composable
fun BreezeShell(
    viewModel: NetShieldViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeDevice by viewModel.activeDevice.collectAsStateWithLifecycle()
    val palette = rememberBreezePalette(uiState.settings.breezeAccent)
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { BreezeTab.entries.size })
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var detailMac by rememberSaveable { mutableStateOf<String?>(null) }
    var showStatusDialog by remember { mutableStateOf(false) }
    var showAlertsDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collectLatest { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    LaunchedEffect(detailMac) {
        viewModel.setActiveDevice(detailMac)
    }

    BackHandler(enabled = detailMac != null) {
        detailMac = null
    }

    val toggleTheme: () -> Unit = remember(viewModel, palette.isDark) {
        {
            viewModel.setThemeMode(if (palette.isDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
        }
    }

    val fastFlingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        pagerSnapDistance = PagerSnapDistance.atMost(1),
        snapPositionalThreshold = 0.16f,
        snapAnimationSpec = spring(
            stiffness = 750f,
            dampingRatio = Spring.DampingRatioNoBouncy,
        ),
    )

    fun selectTab(index: Int) {
        detailMac = null
        if (pagerState.currentPage != index || pagerState.isScrollInProgress) {
            scope.launch {
                pagerState.scrollToPage(index)
            }
        }
    }

    val lang = NetShieldThemeExt.language
    val strings = NetShieldThemeExt.strings
    val currentTabTitle = if (detailMac != null) {
        if (lang == AppLanguage.ARABIC) "تفاصيل الجهاز" else "Device Details"
    } else {
        BreezeTab.entries.getOrNull(pagerState.targetPage)?.label(lang) ?: strings.navDevices
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(palette.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Scaffold(
            containerColor = palette.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = palette.surface,
                            contentColor = palette.ink,
                        )
                    }
                },
                topBar = {
                    BreezeTopBar(
                        title = currentTabTitle,
                        subtitle = uiState.connectionStatus.gatewayIp.ifBlank { uiState.connectionStatus.routerModel },
                        showBack = detailMac != null,
                        onBack = { detailMac = null },
                        isRouterConnected = uiState.connectionStatus.isConnected,
                        unreadAlertsCount = uiState.unreadAlertsCount,
                        onToggleTheme = toggleTheme,
                        onStatusClick = { showStatusDialog = true },
                        onAlertsClick = { showAlertsDialog = true },
                        palette = palette,
                    )
                },
                bottomBar = {
                    BreezeBottomNavBar(
                        selectedTabProvider = {
                            if (detailMac != null) BreezeTab.DEVICES.index else pagerState.targetPage
                        },
                        onSelectTab = ::selectTab,
                        palette = palette,
                    )
                },
            ) { innerPadding ->
                val currentMac = detailMac
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (currentMac != null) {
                        BreezeDeviceDetailScreen(
                            device = activeDevice,
                            palette = palette,
                            onNavigateToSchedules = { selectTab(BreezeTab.SCHEDULES.index) },
                            onUpdateProfile = { name, type -> viewModel.updateDeviceProfile(currentMac, name, type) },
                            onBlockPermanent = { viewModel.blockDevicePermanent(currentMac) },
                            onBlockTimed = { mins -> viewModel.blockDeviceTimed(currentMac, mins) },
                            onRestore = { viewModel.restoreDevice(currentMac) },
                            onUpdateQuotas = { d, w, m -> viewModel.updateQuotas(currentMac, d, w, m) },
                            onToggleAppBlock = { app, blocked -> viewModel.toggleAppBlock(currentMac, app, blocked) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    } else {
                        HorizontalPager(
                            state = pagerState,
                            beyondViewportPageCount = 1,
                            flingBehavior = fastFlingBehavior,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("breeze_main_pager"),
                        ) { page ->
                            when (page) {
                                BreezeTab.DEVICES.index -> BreezeDevicesScreen(
                                    uiState = uiState,
                                    palette = palette,
                                    onScanNetwork = viewModel::refreshAll,
                                    onOpenDevice = { mac -> detailMac = mac },
                                    onOpenSettings = { selectTab(BreezeTab.SETTINGS.index) },
                                )
                                BreezeTab.SCHEDULES.index -> BreezeSchedulesScreen(
                                    uiState = uiState,
                                    palette = palette,
                                    onAddSchedule = viewModel::addSchedule,
                                    onToggleSchedule = viewModel::toggleSchedule,
                                    onDeleteSchedule = viewModel::deleteSchedule,
                                )
                                BreezeTab.USAGE.index -> BreezeUsageScreen(
                                    uiState = uiState,
                                    palette = palette,
                                    onSelectPeriod = viewModel::selectPeriod,
                                    onViewAllDevices = { selectTab(BreezeTab.DEVICES.index) },
                                    onOpenDevice = { mac -> detailMac = mac },
                                )
                                BreezeTab.PROFILE.index -> BreezeProfileScreen(
                                    uiState = uiState,
                                    palette = palette,
                                    onToggleAppBlock = viewModel::toggleAppBlock,
                                    onUpdateProfile = viewModel::updateDeviceProfile,
                                    onUpdateQuotas = viewModel::updateQuotas,
                                    onOpenAlerts = { showAlertsDialog = true },
                                    onOpenSchedules = { selectTab(BreezeTab.SCHEDULES.index) },
                                )
                                BreezeTab.SETTINGS.index -> BreezeSettingsScreen(
                                    settings = uiState.settings,
                                    devicesCount = uiState.devices.size,
                                    feedback = uiState.testFeedback,
                                    palette = palette,
                                    onSaveSettings = viewModel::saveSettings,
                                    onSelectLanguage = viewModel::setLanguage,
                                    onSelectDesignStyle = viewModel::setDesignStyle,
                                    onSelectThemeMode = viewModel::setThemeMode,
                                    onSelectAccent = viewModel::setBreezeAccent,
                                    onTestRouter = viewModel::testRouterConnection,
                                    onTestDns = viewModel::testDnsConnection,
                                    onOpenStatus = { showStatusDialog = true },
                                    onExportLogs = viewModel::refreshAll,
                                )
                            }
                        }
                    }
                }
            }
        }

    if (showStatusDialog) {
        BreezeStatusDialog(
            status = uiState.connectionStatus,
            onlineCount = uiState.onlineCount,
            blockedCount = uiState.blockedCount,
            palette = palette,
            onRefresh = viewModel::refreshAll,
            onDismiss = { showStatusDialog = false },
        )
    }

    if (showAlertsDialog) {
        BreezeAlertsDialog(
            alerts = uiState.alerts,
            palette = palette,
            onMarkAllRead = viewModel::markAllAlertsRead,
            onDismiss = { showAlertsDialog = false },
        )
    }
}

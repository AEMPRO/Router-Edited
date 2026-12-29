package com.example.ui.wireframe

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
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
import com.example.data.model.AppThemeMode
import com.example.ui.viewmodel.NetShieldViewModel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

/**
 * Exact 5-tab Wireframe shell supporting RTL (Arabic) and LTR (English) directions
 * with high-sensitivity, low-latency HorizontalPager navigation.
 */
@Composable
fun WireframeShell(
    viewModel: NetShieldViewModel,
    modifier: Modifier = Modifier,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeDevice by viewModel.activeDevice.collectAsStateWithLifecycle()
    val wf = rememberWfPalette()
    val pagerState = rememberPagerState(initialPage = 0, pageCount = { WfTab.entries.size })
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

    val toggleTheme: () -> Unit = remember(viewModel, wf.isDark) {
        {
            viewModel.setThemeMode(if (wf.isDark) AppThemeMode.LIGHT else AppThemeMode.DARK)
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

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(wf.background),
        contentAlignment = Alignment.TopCenter,
    ) {
            Scaffold(
                containerColor = wf.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                modifier = Modifier.widthIn(max = 600.dp).fillMaxSize(),
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = wf.card,
                            contentColor = wf.foreground,
                        )
                    }
                },
                bottomBar = {
                    WfBottomNavBar(
                        selectedTabProvider = { pagerState.targetPage },
                        onSelectTab = ::selectTab,
                    )
                },
            ) { innerPadding ->
                val currentMac = detailMac
                if (currentMac != null) {
                    WireframeDeviceDetailScreen(
                        device = activeDevice,
                        unreadAlertsCount = uiState.unreadAlertsCount,
                        onBack = { detailMac = null },
                        onToggleTheme = toggleTheme,
                        onStatusClick = { showStatusDialog = true },
                        onAlertsClick = { showAlertsDialog = true },
                        onUpdateProfile = { name, type -> viewModel.updateDeviceProfile(currentMac, name, type) },
                        onBlockPermanent = { viewModel.blockDevicePermanent(currentMac) },
                        onBlockTimed = { mins -> viewModel.blockDeviceTimed(currentMac, mins) },
                        onRestore = { viewModel.restoreDevice(currentMac) },
                        onToggleAppBlock = { app, blocked -> viewModel.toggleAppBlock(currentMac, app, blocked) },
                        modifier = Modifier.fillMaxSize().padding(innerPadding),
                    )
                } else {
                    HorizontalPager(
                        state = pagerState,
                        beyondViewportPageCount = 1,
                        flingBehavior = fastFlingBehavior,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .testTag("wf_main_pager"),
                    ) { page ->
                        when (page) {
                            WfTab.DEVICES.index -> WireframeDevicesScreen(
                                uiState = uiState,
                                onOpenDevice = { mac -> detailMac = mac },
                                onScanNetwork = viewModel::refreshAll,
                                onOpenSettings = { selectTab(WfTab.SETTINGS.index) },
                                onToggleTheme = toggleTheme,
                                onStatusClick = { showStatusDialog = true },
                                onAlertsClick = { showAlertsDialog = true },
                            )
                            WfTab.SCHEDULES.index -> WireframeSchedulesScreen(
                                uiState = uiState,
                                onToggleTheme = toggleTheme,
                                onStatusClick = { showStatusDialog = true },
                                onAlertsClick = { showAlertsDialog = true },
                                onAddSchedule = viewModel::addSchedule,
                                onToggleSchedule = viewModel::toggleSchedule,
                                onDeleteSchedule = viewModel::deleteSchedule,
                            )
                            WfTab.USAGE.index -> WireframeUsageScreen(
                                uiState = uiState,
                                onSelectPeriod = viewModel::selectPeriod,
                                onOpenDevice = { mac -> detailMac = mac },
                                onToggleTheme = toggleTheme,
                                onStatusClick = { showStatusDialog = true },
                                onAlertsClick = { showAlertsDialog = true },
                            )
                            WfTab.PROFILE.index -> WireframeProfileScreen(
                                uiState = uiState,
                                onToggleAppBlock = viewModel::toggleAppBlock,
                                onUpdateProfile = viewModel::updateDeviceProfile,
                                onToggleTheme = toggleTheme,
                                onStatusClick = { showStatusDialog = true },
                                onAlertsClick = { showAlertsDialog = true },
                            )
                            WfTab.SETTINGS.index -> WireframeSettingsScreen(
                                settings = uiState.settings,
                                devicesCount = uiState.devices.size,
                                unreadAlertsCount = uiState.unreadAlertsCount,
                                feedback = uiState.testFeedback,
                                onSaveSettings = viewModel::saveSettings,
                                onSelectLanguage = viewModel::setLanguage,
                                onSelectDesignStyle = viewModel::setDesignStyle,
                                onSelectThemeMode = viewModel::setThemeMode,
                                onTestRouter = viewModel::testRouterConnection,
                                onTestDns = viewModel::testDnsConnection,
                                onToggleTheme = toggleTheme,
                                onStatusClick = { showStatusDialog = true },
                                onAlertsClick = { showAlertsDialog = true },
                            )
                        }
                    }
                }
            }
        }

        if (showStatusDialog) {
            WfStatusDialog(
                status = uiState.connectionStatus,
                onlineCount = uiState.onlineCount,
                blockedCount = uiState.blockedCount,
                onRefresh = viewModel::refreshAll,
                onDismiss = { showStatusDialog = false },
            )
        }

        if (showAlertsDialog) {
            WfAlertsDialog(
                alerts = uiState.alerts,
                onMarkAllRead = viewModel::markAllAlertsRead,
                onDismiss = { showAlertsDialog = false },
            )
        }
}

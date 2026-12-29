package com.example

import android.graphics.Color as AndroidColor
import android.net.Uri
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerSnapDistance
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Devices
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.model.AppDesignStyle
import com.example.data.model.AppMode
import com.example.data.model.AppThemeMode
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DeviceDetailScreen
import com.example.ui.screens.DevicesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.NetShieldTheme
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.viewmodel.NetShieldViewModel
import com.example.ui.breeze.BreezeShell
import com.example.ui.wireframe.WireframeShell
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

object Routes {
    const val MAIN_TABS = "main_tabs"
    const val DEVICE_DETAIL = "device_detail/{mac}"

    fun deviceDetail(mac: String): String = "device_detail/${Uri.encode(mac)}"
}

private data class TopNavItem(
    val pageIndex: Int,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(AndroidColor.TRANSPARENT),
        )
        val app = application as NetShieldApp
        setContent {
            val vm: NetShieldViewModel = viewModel(
                factory = NetShieldViewModel.Factory(app.repository),
            )
            val uiState by vm.uiState.collectAsStateWithLifecycle()
            NetShieldTheme(
                designStyle = uiState.settings.designStyle,
                themeMode = uiState.settings.themeMode,
                breezeAccent = uiState.settings.breezeAccent,
                language = uiState.settings.language,
            ) {
                val isDark = NetShieldThemeExt.tokens.isDark
                LaunchedEffect(isDark) {
                    val barStyle = if (isDark) {
                        SystemBarStyle.dark(AndroidColor.TRANSPARENT)
                    } else {
                        SystemBarStyle.light(AndroidColor.TRANSPARENT, AndroidColor.TRANSPARENT)
                    }
                    enableEdgeToEdge(
                        statusBarStyle = barStyle,
                        navigationBarStyle = barStyle,
                    )
                }
                NetShieldRoot(viewModel = vm)
            }
        }
    }
}

@Composable
private fun NetShieldRoot(viewModel: NetShieldViewModel) {
    var showSplash by rememberSaveable { mutableStateOf(true) }

    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val activeDevice by viewModel.activeDevice.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()
    val strings = NetShieldThemeExt.strings

    val navItems = remember(strings) {
        listOf(
            TopNavItem(0, strings.navHome, Icons.Rounded.Home, Icons.Outlined.Home, "nav_home"),
            TopNavItem(1, strings.navDevices, Icons.Rounded.Devices, Icons.Outlined.Devices, "nav_devices"),
            TopNavItem(2, strings.navAnalytics, Icons.Rounded.Analytics, Icons.Outlined.Analytics, "nav_analytics"),
            TopNavItem(3, strings.navSettings, Icons.Rounded.Settings, Icons.Outlined.Settings, "nav_settings"),
        )
    }

    val pagerState = rememberPagerState(initialPage = 0, pageCount = { navItems.size })
    val fastFlingBehavior = PagerDefaults.flingBehavior(
        state = pagerState,
        pagerSnapDistance = PagerSnapDistance.atMost(1),
        snapPositionalThreshold = 0.16f,
        snapAnimationSpec = spring(
            stiffness = 750f,
            dampingRatio = Spring.DampingRatioNoBouncy,
        ),
    )

    LaunchedEffect(viewModel) {
        viewModel.snackbarEvents.collectLatest { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val showTopLevelChrome = currentRoute == null || currentRoute == Routes.MAIN_TABS

    fun selectTab(index: Int) {
        if (currentRoute != Routes.MAIN_TABS) {
            navController.popBackStack(Routes.MAIN_TABS, inclusive = false)
        }
        coroutineScope.launch {
            if (pagerState.currentPage != index || pagerState.isScrollInProgress) {
                pagerState.scrollToPage(index)
            }
        }
    }

    if (uiState.settings.designStyle == AppDesignStyle.WIREFRAME) {
        Box(modifier = Modifier.fillMaxSize()) {
            WireframeShell(viewModel = viewModel)
            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut(animationSpec = tween(durationMillis = 260)),
            ) {
                SplashScreen(onFinished = { showSplash = false })
            }
        }
        return
    }

    if (uiState.settings.designStyle == AppDesignStyle.BREEZE) {
        Box(modifier = Modifier.fillMaxSize()) {
            BreezeShell(viewModel = viewModel)
            AnimatedVisibility(
                visible = showSplash,
                exit = fadeOut(animationSpec = tween(durationMillis = 260)),
            ) {
                SplashScreen(onFinished = { showSplash = false })
            }
        }
        return
    }

    val tokens = NetShieldThemeExt.tokens
    val onToggleTheme: () -> Unit = remember(viewModel, tokens.isDark) {
        {
            viewModel.setThemeMode(
                if (tokens.isDark) AppThemeMode.LIGHT else AppThemeMode.DARK,
            )
        }
    }
    val primaryGlow = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
    val cyanGlow = MaterialTheme.colorScheme.secondary.copy(alpha = 0.08f)
    val baseBg = MaterialTheme.colorScheme.background

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .background(baseBg)
                .then(
                    if (tokens.useAmbientGlow) {
                        Modifier.drawWithCache {
                            val topGlow = Brush.radialGradient(
                                colors = listOf(primaryGlow, Color.Transparent),
                                center = Offset(size.width * 0.85f, 0f),
                                radius = size.maxDimension * 0.55f,
                            )
                            val sideGlow = Brush.radialGradient(
                                colors = listOf(cyanGlow, Color.Transparent),
                                center = Offset(size.width * 0.1f, size.height * 0.45f),
                                radius = size.maxDimension * 0.4f,
                            )
                            val topCenter = Offset(size.width * 0.85f, 0f)
                            val sideCenter = Offset(size.width * 0.1f, size.height * 0.45f)
                            val topRadius = size.maxDimension * 0.55f
                            val sideRadius = size.maxDimension * 0.4f
                            onDrawBehind {
                                drawCircle(brush = topGlow, radius = topRadius, center = topCenter)
                                drawCircle(brush = sideGlow, radius = sideRadius, center = sideCenter)
                            }
                        }
                    } else {
                        Modifier
                    }
                ),
        ) {
            val isExpanded = maxWidth >= 720.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = {
                    SnackbarHost(snackbarHostState) { data ->
                        Snackbar(
                            snackbarData = data,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            contentColor = MaterialTheme.colorScheme.onSurface,
                            actionColor = MaterialTheme.colorScheme.secondary,
                        )
                    }
                },
                bottomBar = {
                    if (showTopLevelChrome && !isExpanded) {
                        NetShieldBottomNavBar(
                            navItems = navItems,
                            selectedTabProvider = { pagerState.targetPage },
                            unreadAlertsCount = uiState.unreadAlertsCount,
                            hasTopBorder = tokens.navBarHasTopBorder,
                            isWireframe = tokens.isWireframe,
                            onSelectTab = ::selectTab,
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (showTopLevelChrome && isExpanded) {
                        NetShieldSideNavRail(
                            navItems = navItems,
                            selectedTabProvider = { pagerState.targetPage },
                            unreadAlertsCount = uiState.unreadAlertsCount,
                            hasBorder = tokens.navBarHasTopBorder,
                            isWireframe = tokens.isWireframe,
                            onSelectTab = ::selectTab,
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.MAIN_TABS,
                            modifier = Modifier.widthIn(max = 840.dp).fillMaxSize(),
                        ) {
                            composable(Routes.MAIN_TABS) {
                                HorizontalPager(
                                    state = pagerState,
                                    beyondViewportPageCount = 1,
                                    flingBehavior = fastFlingBehavior,
                                    modifier = Modifier.fillMaxSize().testTag("main_tabs_pager"),
                                ) { page ->
                                    when (page) {
                                        0 -> DashboardScreen(
                                            uiState = uiState,
                                            onSelectPeriod = viewModel::selectPeriod,
                                            onToggleMode = {
                                                val next = if (uiState.settings.mode == AppMode.PREVIEW) AppMode.LIVE else AppMode.PREVIEW
                                                viewModel.switchMode(next)
                                            },
                                            onToggleTheme = onToggleTheme,
                                            onRefresh = viewModel::refreshAll,
                                            onPauseAll = viewModel::pauseAllActiveDevices,
                                            onOpenDevices = { selectTab(1) },
                                            onOpenSettings = { selectTab(3) },
                                            onOpenDevice = { mac -> navController.navigate(Routes.deviceDetail(mac)) },
                                            onRestoreDevice = viewModel::restoreDevice,
                                        )
                                        1 -> DevicesScreen(
                                            uiState = uiState,
                                            countdownNowMs = viewModel.countdownNowMs,
                                            onSelectPeriod = viewModel::selectPeriod,
                                            onSelectFilter = viewModel::selectDeviceFilter,
                                            onSearchChange = viewModel::updateSearchQuery,
                                            onOpenDevice = { mac -> navController.navigate(Routes.deviceDetail(mac)) },
                                            onBlockPermanent = viewModel::blockDevicePermanent,
                                            onBlockTimed = viewModel::blockDeviceTimed,
                                            onBlockPeriod = viewModel::blockDevicePeriod,
                                            onRestoreDevice = viewModel::restoreDevice,
                                            onRefresh = viewModel::refreshAll,
                                            onOpenSettings = { selectTab(3) },
                                            onToggleTheme = onToggleTheme,
                                        )
                                        2 -> AnalyticsScreen(
                                            uiState = uiState,
                                            countdownNowMs = viewModel.countdownNowMs,
                                            onSelectPeriod = viewModel::selectPeriod,
                                            onMarkAllRead = viewModel::markAllAlertsRead,
                                            onOpenDevice = { mac -> navController.navigate(Routes.deviceDetail(mac)) },
                                            onToggleTheme = onToggleTheme,
                                        )
                                        3 -> SettingsScreen(
                                            settings = uiState.settings,
                                            feedback = uiState.testFeedback,
                                            onSaveSettings = viewModel::saveSettings,
                                            onSelectLanguage = viewModel::setLanguage,
                                            onSelectDesignStyle = viewModel::setDesignStyle,
                                            onSelectThemeMode = viewModel::setThemeMode,
                                            onToggleTheme = onToggleTheme,
                                            onTestRouter = viewModel::testRouterConnection,
                                            onTestDns = viewModel::testDnsConnection,
                                            onDetectGateway = viewModel::detectGatewayIp,
                                        )
                                    }
                                }
                            }

                            composable(
                                route = Routes.DEVICE_DETAIL,
                                arguments = listOf(navArgument("mac") { type = NavType.StringType }),
                            ) { entry ->
                                val rawMac = entry.arguments?.getString("mac").orEmpty()
                                val mac = Uri.decode(rawMac)
                                LaunchedEffect(mac) {
                                    viewModel.setActiveDevice(mac)
                                }
                                DeviceDetailScreen(
                                    device = activeDevice,
                                    appMode = uiState.settings.mode,
                                    dnsProvider = uiState.settings.dnsProvider,
                                    selectedPeriod = uiState.selectedPeriod,
                                    countdownNowMs = viewModel.countdownNowMs,
                                    onBack = { navController.popBackStack() },
                                    onToggleTheme = onToggleTheme,
                                    onSelectPeriod = viewModel::selectPeriod,
                                    onUpdateProfile = { name, type -> viewModel.updateDeviceProfile(mac, name, type) },
                                    onBlockPermanent = { viewModel.blockDevicePermanent(mac) },
                                    onBlockTimed = { mins -> viewModel.blockDeviceTimed(mac, mins) },
                                    onBlockPeriod = { s, e -> viewModel.blockDevicePeriod(mac, s, e) },
                                    onRestore = { viewModel.restoreDevice(mac) },
                                    onToggleAppBlock = { app, blocked -> viewModel.toggleAppBlock(mac, app, blocked) },
                                    onAddSchedule = { mask, s, e, label -> viewModel.addSchedule(mac, mask, s, e, label) },
                                    onToggleSchedule = viewModel::toggleSchedule,
                                    onDeleteSchedule = viewModel::deleteSchedule,
                                    onUpdateQuotas = { d, w, m -> viewModel.updateQuotas(mac, d, w, m) },
                                    onIncreaseQuota = { p, mb -> viewModel.increaseQuota(mac, p, mb) },
                                    onResetUsage = { p -> viewModel.resetUsage(mac, p) },
                                    onSimulateUsage = { mb -> viewModel.simulateUsage(mac, mb) },
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut(animationSpec = tween(durationMillis = 360)),
        ) {
            SplashScreen(onFinished = { showSplash = false })
        }
    }
}

@Composable
private fun NetShieldBottomNavBar(
    navItems: List<TopNavItem>,
    selectedTabProvider: () -> Int,
    unreadAlertsCount: Int,
    hasTopBorder: Boolean,
    isWireframe: Boolean,
    onSelectTab: (Int) -> Unit,
) {
    val selectedTab by remember(selectedTabProvider) {
        derivedStateOf { selectedTabProvider() }
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        if (hasTopBorder) {
            HorizontalDivider(
                thickness = 1.dp,
                color = MaterialTheme.colorScheme.outline,
            )
        }
        NavigationBar(
            containerColor = if (isWireframe) {
                MaterialTheme.colorScheme.background
            } else {
                MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
            },
            tonalElevation = 0.dp,
        ) {
            navItems.forEach { item ->
                val selected = selectedTab == item.pageIndex
                NavigationBarItem(
                    selected = selected,
                    onClick = { onSelectTab(item.pageIndex) },
                    modifier = Modifier.testTag(item.tag),
                    icon = {
                        if (item.pageIndex == 2 && unreadAlertsCount > 0) {
                            BadgedBox(
                                badge = {
                                    Badge(containerColor = MaterialTheme.colorScheme.error) {
                                        Text(unreadAlertsCount.coerceAtMost(9).toString())
                                    }
                                },
                            ) {
                                Icon(
                                    imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                )
                            }
                        } else {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                            )
                        }
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            maxLines = 1,
                        )
                    },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = if (isWireframe) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.secondary,
                        selectedTextColor = if (isWireframe) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.secondary,
                        indicatorColor = if (isWireframe) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }
    }
}

@Composable
private fun NetShieldSideNavRail(
    navItems: List<TopNavItem>,
    selectedTabProvider: () -> Int,
    unreadAlertsCount: Int,
    hasBorder: Boolean,
    isWireframe: Boolean,
    onSelectTab: (Int) -> Unit,
) {
    val selectedTab by remember(selectedTabProvider) {
        derivedStateOf { selectedTabProvider() }
    }
    NavigationRail(
        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
        modifier = Modifier.statusBarsPadding().navigationBarsPadding(),
    ) {
        navItems.forEach { item ->
            val selected = selectedTab == item.pageIndex
            NavigationRailItem(
                selected = selected,
                onClick = { onSelectTab(item.pageIndex) },
                icon = {
                    if (item.pageIndex == 2 && unreadAlertsCount > 0) {
                        BadgedBox(
                            badge = {
                                Badge(containerColor = MaterialTheme.colorScheme.error) {
                                    Text(unreadAlertsCount.coerceAtMost(9).toString())
                                }
                            },
                        ) {
                            Icon(
                                imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.label,
                            )
                        }
                    } else {
                        Icon(
                            imageVector = if (selected) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                        )
                    }
                },
                label = { Text(item.label, maxLines = 1) },
                colors = NavigationRailItemDefaults.colors(
                    selectedIconColor = if (isWireframe) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.secondary,
                    selectedTextColor = if (isWireframe) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.secondary,
                    indicatorColor = if (isWireframe) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.primaryContainer,
                ),
            )
        }
    }
    if (hasBorder) {
        VerticalDivider(
            thickness = 1.dp,
            color = MaterialTheme.colorScheme.outline,
            modifier = Modifier.fillMaxHeight(),
        )
    }
}

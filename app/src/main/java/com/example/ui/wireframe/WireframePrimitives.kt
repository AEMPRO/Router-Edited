package com.example.ui.wireframe

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Computer
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Games
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Memory
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Tablet
import androidx.compose.material.icons.outlined.TrendingDown
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.outlined.Tv
import androidx.compose.material.icons.outlined.Wifi
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.DeviceType
import com.example.ui.theme.NetShieldThemeExt
import com.example.ui.theme.wireframeFontFamily

/**
 * Exact neutral monochrome opacity ramp mirroring CSS `--wu-w*` tokens in the attached
 * vercel-ui wireframe HTML files.
 */
@Immutable
data class WfPalette(
    val background: Color,
    val foreground: Color,
    val card: Color,
    val primary: Color,
    val onPrimary: Color,
    val secondary: Color,
    val muted: Color,
    val mutedForeground: Color,
    val accent: Color,
    val destructive: Color,
    val border: Color,
    val input: Color,
    val isDark: Boolean,
) {
    val w5: Color get() = mutedForeground.copy(alpha = 0.05f)
    val w10: Color get() = mutedForeground.copy(alpha = 0.10f)
    val w15: Color get() = mutedForeground.copy(alpha = 0.15f)
    val w20: Color get() = mutedForeground.copy(alpha = 0.20f)
    val w30: Color get() = mutedForeground.copy(alpha = 0.30f)
    val w60: Color get() = mutedForeground.copy(alpha = 0.60f)
}

@Composable
fun rememberWfPalette(): WfPalette {
    val cs = MaterialTheme.colorScheme
    val isDark = NetShieldThemeExt.tokens.isDark
    return remember(cs, isDark) {
        WfPalette(
            background = cs.background,
            foreground = cs.onBackground,
            card = cs.surface,
            primary = cs.primary,
            onPrimary = cs.onPrimary,
            secondary = cs.surfaceVariant,
            muted = cs.surfaceVariant,
            mutedForeground = cs.onSurfaceVariant,
            accent = cs.surfaceVariant,
            destructive = cs.error,
            border = cs.outline,
            input = cs.outlineVariant,
            isDark = isDark,
        )
    }
}

val WfH1: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.Bold,
            fontSize = 28.sp,
            lineHeight = if (isAr) 38.sp else 32.sp,
            letterSpacing = if (isAr) 0.sp else (-0.56).sp,
        )
    }

val WfH2: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = if (isAr) 31.sp else 27.sp,
            letterSpacing = if (isAr) 0.sp else (-0.33).sp,
        )
    }

val WfH4: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = if (isAr) 24.sp else 22.sp,
        )
    }

val WfCardTitle: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = if (isAr) 24.sp else 20.sp,
        )
    }

val WfBodySm: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.Normal,
            fontSize = 14.sp,
            lineHeight = if (isAr) 22.sp else 20.sp,
        )
    }

val WfLabelSm: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            lineHeight = if (isAr) 20.sp else 18.sp,
        )
    }

val WfXs: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = if (isAr) 18.sp else 16.sp,
        )
    }

val WfNum24: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.SemiBold,
            fontSize = 24.sp,
            lineHeight = 28.sp,
            letterSpacing = if (isAr) 0.sp else (-0.48).sp,
            fontFeatureSettings = "tnum",
        )
    }

val WfNum20: TextStyle
    @Composable
    get() {
        val lang = NetShieldThemeExt.language
        val isAr = lang == AppLanguage.ARABIC
        return TextStyle(
            fontFamily = wireframeFontFamily(lang),
            fontWeight = FontWeight.SemiBold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            letterSpacing = if (isAr) 0.sp else (-0.4).sp,
            fontFeatureSettings = "tnum",
        )
    }

enum class WfTab(val index: Int, val labelAr: String, val labelEn: String, val icon: ImageVector, val testTag: String) {
    DEVICES(0, "الأجهزة", "Devices", Icons.Outlined.Wifi, "wf_nav_devices"),
    SCHEDULES(1, "الجدولة", "Schedules", Icons.Outlined.CalendarMonth, "wf_nav_schedules"),
    USAGE(2, "الاستهلاك", "Usage", Icons.Outlined.BarChart, "wf_nav_usage"),
    PROFILE(3, "الحساب", "Profile", Icons.Outlined.Person, "wf_nav_profile"),
    SETTINGS(4, "الإعدادات", "Settings", Icons.Outlined.Settings, "wf_nav_settings");

    fun label(lang: AppLanguage): String = if (lang == AppLanguage.ARABIC) labelAr else labelEn
}

fun wfDeviceIcon(type: DeviceType): ImageVector = when (type) {
    DeviceType.SMARTPHONE -> Icons.Outlined.Smartphone
    DeviceType.LAPTOP -> Icons.Outlined.Computer
    DeviceType.SMART_TV -> Icons.Outlined.Tv
    DeviceType.TABLET -> Icons.Outlined.Tablet
    DeviceType.GAMING -> Icons.Outlined.Games
    DeviceType.IOT -> Icons.Outlined.Memory
}

/** Top header for the 5 primary wireframe tabs (`__header`). */
@Composable
fun WfTopHeader(
    title: String,
    unreadAlertsCount: Int,
    onToggleTheme: () -> Unit,
    onStatusClick: () -> Unit,
    onAlertsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    val strings = NetShieldThemeExt.strings
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(wf.background)
            .padding(start = 16.dp, end = 4.dp, top = 16.dp, bottom = 12.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = title,
            style = WfH1,
            color = wf.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            WfGhostIconButton(
                icon = if (wf.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = strings.toggleThemeCd,
                onClick = onToggleTheme,
                tag = "wf_header_theme_toggle",
            )
            WfGhostIconButton(
                icon = Icons.Outlined.Wifi,
                contentDescription = strings.bzHeaderRouterStatusCd,
                onClick = onStatusClick,
                tag = "wf_header_status",
            )
            Box(contentAlignment = Alignment.Center) {
                WfGhostIconButton(
                    icon = Icons.Outlined.Notifications,
                    contentDescription = strings.bzHeaderAlertsCd,
                    onClick = onAlertsClick,
                    tag = "wf_header_alerts",
                )
                if (unreadAlertsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 10.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(wf.destructive),
                    )
                }
            }
        }
    }
}

/** Sub-screen header for Device Details with bottom 1.dp hairline border (`arrow_back_ios_new`). */
@Composable
fun WfBackHeader(
    title: String,
    unreadAlertsCount: Int,
    onBack: () -> Unit,
    onToggleTheme: () -> Unit,
    onStatusClick: () -> Unit,
    onAlertsClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    val strings = NetShieldThemeExt.strings
    Column(modifier = modifier.fillMaxWidth().background(wf.background)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 56.dp)
                .padding(horizontal = 4.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            WfGhostIconButton(
                icon = Icons.AutoMirrored.Outlined.KeyboardArrowLeft,
                contentDescription = strings.back,
                onClick = onBack,
                tag = "wf_detail_back",
            )
            Text(
                text = title,
                style = WfH4,
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(horizontal = 4.dp),
            )
            WfGhostIconButton(
                icon = if (wf.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                contentDescription = strings.toggleThemeCd,
                onClick = onToggleTheme,
                tag = "wf_detail_theme_toggle",
            )
            WfGhostIconButton(
                icon = Icons.Outlined.Wifi,
                contentDescription = strings.bzHeaderRouterStatusCd,
                onClick = onStatusClick,
                tag = "wf_detail_status",
            )
            Box(contentAlignment = Alignment.Center) {
                WfGhostIconButton(
                    icon = Icons.Outlined.Notifications,
                    contentDescription = strings.bzHeaderAlertsCd,
                    onClick = onAlertsClick,
                    tag = "wf_detail_alerts",
                )
                if (unreadAlertsCount > 0) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .offset(x = (-10).dp, y = 10.dp)
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(wf.destructive),
                    )
                }
            }
        }
        HorizontalDivider(thickness = 1.dp, color = wf.border)
    }
}

@Composable
fun WfGhostIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String = "",
    tint: Color? = null,
) {
    val wf = rememberWfPalette()
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: wf.mutedForeground,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Exact 5-tab wireframe bottom navigation bar (`__nav`). */
@Composable
fun WfBottomNavBar(
    selectedTabProvider: () -> Int,
    onSelectTab: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    val lang = NetShieldThemeExt.language
    val selectedTabIndex by remember(selectedTabProvider) {
        derivedStateOf { selectedTabProvider() }
    }
    Column(modifier = modifier.fillMaxWidth().background(wf.background)) {
        HorizontalDivider(thickness = 1.dp, color = wf.border)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            WfTab.entries.forEach { tab ->
                val selected = selectedTabIndex == tab.index
                val tabLabel = tab.label(lang)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            role = Role.Tab,
                            onClick = { onSelectTab(tab.index) },
                        )
                        .testTag(tab.testTag)
                        .padding(vertical = 2.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .width(56.dp)
                            .height(32.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(if (selected) wf.accent else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tabLabel,
                            tint = if (selected) wf.foreground else wf.mutedForeground,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Text(
                        text = tabLabel,
                        style = WfXs.copy(
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Medium else FontWeight.Normal,
                        ),
                        color = if (selected) wf.foreground else wf.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

/** Exact flat bordered card (`wu-card`: 14dp radius, 1dp hairline border, zero elevation). */
@Composable
fun WfCard(
    modifier: Modifier = Modifier,
    contentPadding: Dp = 14.dp,
    verticalArrangement: Arrangement.Vertical = Arrangement.spacedBy(12.dp),
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val wf = rememberWfPalette()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clip(RoundedCornerShape(14.dp)).clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(14.dp),
        color = wf.card,
        border = BorderStroke(1.dp, wf.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = verticalArrangement,
            content = content,
        )
    }
}

/** Exact `.wu-btn--default` card-bordered button (supports `sm` and full-width `block`). */
@Composable
fun WfDefaultButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    tag: String = "",
) {
    val wf = rememberWfPalette()
    Surface(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .then(if (compact) Modifier else Modifier.fillMaxWidth())
            .clip(RoundedCornerShape(10.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        shape = RoundedCornerShape(10.dp),
        color = wf.card,
        border = BorderStroke(1.dp, wf.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Box(
            modifier = Modifier
                .defaultMinSize(minHeight = if (compact) 36.dp else 44.dp)
                .padding(horizontal = 16.dp, vertical = if (compact) 6.dp else 10.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                style = WfBodySm.copy(fontWeight = FontWeight.SemiBold),
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/** Exact `.wu-tile--sm` 32x32 rounded-6dp muted icon tile. */
@Composable
fun WfIconTile(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
) {
    val wf = rememberWfPalette()
    Box(
        modifier = modifier
            .size(32.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(wf.muted),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = wf.foreground,
            modifier = Modifier.size(16.dp),
        )
    }
}

/** Exact `.wu-badge` pill (`secondary` or `outline`). */
@Composable
fun WfBadge(
    text: String,
    secondary: Boolean = false,
    leadingIcon: ImageVector? = null,
    iconTint: Color? = null,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = if (secondary) wf.secondary else Color.Transparent,
        border = if (secondary) null else BorderStroke(1.dp, wf.input),
        tonalElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = iconTint ?: wf.mutedForeground,
                    modifier = Modifier.size(12.dp),
                )
            }
            Text(
                text = text,
                style = WfXs.copy(fontWeight = FontWeight.Medium),
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

/**
 * Exact `.wu-switch` (32x18 pill track, 16dp muted thumb) centered inside a 48dp minimum touch
 * target for Android accessibility.
 */
@Composable
fun WfSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String = "Toggle",
    tag: String = "",
) {
    val wf = rememberWfPalette()
    val trackColor by animateColorAsState(
        targetValue = if (checked) wf.card else wf.input.copy(alpha = if (wf.isDark) 0.8f else 1f),
        animationSpec = tween(140),
        label = "wf_switch_track",
    )
    val thumbOffset by animateDpAsState(
        targetValue = if (checked) 14.dp else 0.dp,
        animationSpec = tween(140),
        label = "wf_switch_thumb",
    )
    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .size(width = 48.dp, height = 40.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .then(if (tag.isNotEmpty()) Modifier.testTag(tag) else Modifier),
        contentAlignment = Alignment.CenterEnd,
    ) {
        Box(
            modifier = Modifier
                .size(width = 32.dp, height = 18.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(trackColor)
                .then(
                    if (checked) {
                        Modifier.border(1.dp, wf.input, RoundedCornerShape(999.dp))
                    } else {
                        Modifier
                    }
                )
                .padding(1.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            Box(
                modifier = Modifier
                    .offset(x = thumbOffset)
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(wf.mutedForeground),
            )
        }
    }
}

/** Exact sparkline stat tile matching `statrow` in Devices, Usage, and Profile HTMLs. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WfStatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = Icons.Outlined.BarChart,
    compactNumber: Boolean = false,
    delta: String? = null,
    caption: String? = null,
    negative: Boolean = false,
    sparkPoints: List<Float> = listOf(0.26f, 0.46f, 0.38f, 0.66f, 0.54f, 0.82f, 0.74f),
) {
    val wf = rememberWfPalette()
    WfCard(
        modifier = modifier,
        contentPadding = 14.dp,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = label,
                style = WfLabelSm,
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = wf.mutedForeground,
                modifier = Modifier.size(16.dp),
            )
        }
        Text(
            text = value,
            style = if (compactNumber) WfNum20 else WfNum24,
            color = wf.foreground,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        if (delta != null || caption != null) {
            FlowRow(
                modifier = Modifier.padding(top = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                if (delta != null) {
                    WfBadge(
                        text = delta,
                        secondary = false,
                        leadingIcon = if (negative) Icons.Outlined.TrendingDown else Icons.Outlined.TrendingUp,
                        iconTint = if (negative) wf.destructive else wf.mutedForeground,
                    )
                }
                if (caption != null) {
                    Text(
                        text = caption,
                        style = WfXs,
                        color = wf.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        WfSparkline(
            points = sparkPoints,
            fillColor = wf.w10,
            strokeColor = wf.w60,
            modifier = Modifier.fillMaxWidth().height(24.dp),
        )
    }
}

@Composable
private fun WfSparkline(
    points: List<Float>,
    fillColor: Color,
    strokeColor: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (points.size < 2) return@Canvas
        val w = size.width
        val h = size.height
        val step = w / (points.size - 1)
        val linePath = Path()
        val fillPath = Path()
        points.forEachIndexed { i, v ->
            val x = i * step
            val y = h * (1f - v.coerceIn(0f, 1f))
            if (i == 0) {
                linePath.moveTo(x, y)
                fillPath.moveTo(x, h)
                fillPath.lineTo(x, y)
            } else {
                linePath.lineTo(x, y)
                fillPath.lineTo(x, y)
            }
        }
        fillPath.lineTo(w, h)
        fillPath.close()
        drawPath(fillPath, color = fillColor)
        drawPath(
            linePath,
            color = strokeColor,
            style = Stroke(width = 1.5.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
        )
    }
}

/** Outlined item row (`.wu-item.wu-item--outline`) used in Devices, Usage, and Profile. */
@Composable
fun WfOutlinedListItem(
    icon: ImageVector,
    title: String,
    modifier: Modifier = Modifier,
    badge: String? = null,
    subtitle: String? = null,
    meta: String? = null,
    alignTop: Boolean = true,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    val wf = rememberWfPalette()
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .then(
                if (onClick != null) {
                    Modifier.clip(RoundedCornerShape(8.dp)).clickable(onClick = onClick)
                } else {
                    Modifier
                }
            ),
        shape = RoundedCornerShape(8.dp),
        color = wf.card,
        border = BorderStroke(1.dp, wf.border),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = if (alignTop) Alignment.Top else Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            WfIconTile(icon = icon)
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = title,
                        style = WfBodySm.copy(fontWeight = FontWeight.Medium),
                        color = wf.foreground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (badge != null) {
                        WfBadge(text = badge, secondary = true)
                    }
                }
                if (subtitle != null) {
                    Text(
                        text = subtitle,
                        style = WfBodySm,
                        color = wf.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                if (meta != null) {
                    Text(
                        text = meta,
                        style = WfXs,
                        color = wf.mutedForeground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            if (trailing != null) {
                trailing()
            }
        }
    }
}

/** Compact filled select pill matching `.wu-input.wu-select.wu-input--filled` on chart cards. */
@Composable
fun WfSelectPill(
    label: String,
    options: List<String>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    var expanded by remember { mutableStateOf(false) }
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(role = Role.DropdownList) { expanded = true },
            shape = RoundedCornerShape(8.dp),
            color = wf.muted,
            border = BorderStroke(1.dp, wf.border),
        ) {
            Row(
                modifier = Modifier
                    .defaultMinSize(minHeight = 32.dp)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = label,
                    style = WfXs.copy(fontWeight = FontWeight.Medium),
                    color = wf.foreground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Icon(
                    imageVector = Icons.Outlined.KeyboardArrowDown,
                    contentDescription = null,
                    tint = wf.mutedForeground,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = wf.card,
        ) {
            options.forEachIndexed { idx, opt ->
                DropdownMenuItem(
                    text = { Text(opt, style = WfBodySm, color = wf.foreground) },
                    onClick = {
                        expanded = false
                        onSelect(idx)
                    },
                )
            }
        }
    }
}

/** Exact 160dp grouped 3-bar chart card matching `usage_40a8eece.html`. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WfGroupedBarChartCard(
    title: String,
    rangeLabel: String,
    rangeOptions: List<String>,
    onSelectRange: (Int) -> Unit,
    xLabels: List<String>,
    groups: List<Triple<Float, Float, Float>>,
    legend: Triple<String, String, String>,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    WfCard(
        modifier = modifier,
        contentPadding = 18.dp,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = WfCardTitle,
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 10.dp),
            )
            WfSelectPill(
                label = rangeLabel,
                options = rangeOptions,
                onSelect = onSelectRange,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                groups.forEach { (a, b, c) ->
                    Row(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.Bottom,
                    ) {
                        WfChartBar(a, wf.w20, wf.w30, Modifier.weight(1f))
                        WfChartBar(b, wf.w10, wf.w15, Modifier.weight(1f))
                        WfChartBar(c, wf.w5, wf.w10, Modifier.weight(1f))
                    }
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                xLabels.forEach { lbl ->
                    Text(text = lbl, style = WfXs, color = wf.foreground, maxLines = 1)
                }
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WfLegendItem(legend.first, wf.w20, wf.w30)
            WfLegendItem(legend.second, wf.w10, wf.w15)
            WfLegendItem(legend.third, wf.w5, wf.w10)
        }
    }
}

@Composable
private fun WfChartBar(
    fraction: Float,
    fill: Color,
    border: Color,
    modifier: Modifier = Modifier,
) {
    val safe = fraction.coerceIn(0.06f, 1f)
    val shape = RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp)
    Box(
        modifier = modifier
            .fillMaxHeight(safe)
            .clip(shape)
            .background(fill)
            .border(1.dp, border, shape),
    )
}

@Composable
private fun WfLegendItem(
    label: String,
    fill: Color,
    border: Color?,
) {
    val wf = rememberWfPalette()
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(fill)
                .then(
                    if (border != null) Modifier.border(1.dp, border, RoundedCornerShape(2.dp))
                    else Modifier
                ),
        )
        Text(text = label, style = WfXs, color = wf.foreground, maxLines = 1)
    }
}

/** Exact 160dp 3-line area chart card matching `device-details_4d5de04c.html`. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WfMultiLineChartCard(
    title: String,
    rangeLabel: String,
    rangeOptions: List<String>,
    onSelectRange: (Int) -> Unit,
    xLabels: List<String>,
    seriesTop: List<Float>,
    seriesMid: List<Float>,
    seriesLow: List<Float>,
    legend: Triple<String, String, String>,
    modifier: Modifier = Modifier,
) {
    val wf = rememberWfPalette()
    WfCard(
        modifier = modifier,
        contentPadding = 18.dp,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = title,
                style = WfCardTitle,
                color = wf.foreground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f).padding(end = 10.dp),
            )
            WfSelectPill(
                label = rangeLabel,
                options = rangeOptions,
                onSelect = onSelectRange,
            )
        }
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(160.dp)) {
                val w = size.width
                val h = size.height
                val gridYs = listOf(0f, h * 0.33f, h * 0.66f, h - 1f)
                gridYs.forEach { gy ->
                    drawLine(
                        color = wf.border,
                        start = Offset(0f, gy),
                        end = Offset(w, gy),
                        strokeWidth = 1.dp.toPx(),
                    )
                }

                fun drawSeries(values: List<Float>, stroke: Color, fillTop: Color? = null) {
                    if (values.size < 2) return
                    val step = w / (values.size - 1)
                    val path = Path()
                    val area = Path()
                    values.forEachIndexed { idx, v ->
                        val x = idx * step
                        val y = h * (1f - v.coerceIn(0f, 1f))
                        if (idx == 0) {
                            path.moveTo(x, y)
                            area.moveTo(x, h)
                            area.lineTo(x, y)
                        } else {
                            path.lineTo(x, y)
                            area.lineTo(x, y)
                        }
                    }
                    if (fillTop != null) {
                        area.lineTo(w, h)
                        area.close()
                        drawPath(area, color = fillTop)
                    }
                    drawPath(
                        path,
                        color = stroke,
                        style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                    )
                }

                drawSeries(seriesLow, stroke = wf.w20)
                drawSeries(seriesMid, stroke = wf.w30)
                drawSeries(seriesTop, stroke = wf.w60, fillTop = wf.w10)
            }
            Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                xLabels.forEach { lbl ->
                    Text(text = lbl, style = WfXs, color = wf.foreground, maxLines = 1)
                }
            }
        }
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            WfLegendItem(legend.first, wf.w60, null)
            WfLegendItem(legend.second, wf.w30, null)
            WfLegendItem(legend.third, wf.w20, null)
        }
    }
}

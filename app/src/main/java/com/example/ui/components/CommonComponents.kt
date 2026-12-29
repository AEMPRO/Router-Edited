package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Block
import androidx.compose.material.icons.rounded.DevicesOther
import androidx.compose.material.icons.rounded.Laptop
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Smartphone
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.TabletMac
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.AccessStatus
import com.example.data.model.AppLanguage
import com.example.data.model.AppMode
import com.example.data.model.DeviceType
import com.example.data.model.DeviceUiModel
import com.example.data.model.Formatters
import com.example.data.model.UsagePeriod
import com.example.ui.theme.NetShieldThemeExt

fun deviceTypeIcon(type: DeviceType): ImageVector = when (type) {
    DeviceType.SMARTPHONE -> Icons.Rounded.Smartphone
    DeviceType.LAPTOP -> Icons.Rounded.Laptop
    DeviceType.SMART_TV -> Icons.Rounded.Tv
    DeviceType.TABLET -> Icons.Rounded.TabletMac
    DeviceType.GAMING -> Icons.Rounded.SportsEsports
    DeviceType.IOT -> Icons.Rounded.Sensors
}

@Composable
fun deviceStatusColor(device: DeviceUiModel): Color {
    val status = NetShieldThemeExt.status
    return when {
        device.isQuotaLocked -> status.danger
        device.accessStatus == AccessStatus.BLOCKED_PERMANENT -> status.danger
        device.accessStatus == AccessStatus.BLOCKED_TIMED -> status.warning
        device.accessStatus == AccessStatus.BLOCKED_PERIOD -> status.warning
        device.accessStatus == AccessStatus.OUTSIDE_SCHEDULE -> status.warning
        device.isWarning80 -> status.warning
        device.isOnline -> status.safe
        else -> status.mutedText
    }
}

@Composable
fun deviceStatusContainer(device: DeviceUiModel): Color {
    val status = NetShieldThemeExt.status
    return when {
        device.isQuotaLocked || device.accessStatus == AccessStatus.BLOCKED_PERMANENT -> status.dangerContainer
        device.accessStatus != AccessStatus.ACTIVE || device.isWarning80 -> status.warningContainer
        device.isOnline -> status.safeContainer
        else -> MaterialTheme.colorScheme.surfaceContainerHigh
    }
}

fun deviceStatusIcon(status: AccessStatus): ImageVector = when (status) {
    AccessStatus.ACTIVE -> Icons.Rounded.Wifi
    AccessStatus.BLOCKED_PERMANENT -> Icons.Rounded.Block
    AccessStatus.BLOCKED_TIMED -> Icons.Rounded.Timer
    AccessStatus.BLOCKED_PERIOD -> Icons.Rounded.Schedule
    AccessStatus.QUOTA_LOCKED -> Icons.Rounded.Lock
    AccessStatus.OUTSIDE_SCHEDULE -> Icons.Rounded.Schedule
}

@Composable
fun GlowCard(
    modifier: Modifier = Modifier,
    borderColor: Color = MaterialTheme.colorScheme.outline,
    backgroundColor: Color = MaterialTheme.colorScheme.surface,
    cornerRadius: Dp? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = NetShieldThemeExt.tokens
    val resolvedRadius = cornerRadius?.let {
        if (tokens.isWireframe) minOf(it, tokens.cardCornerRadius) else it
    } ?: tokens.cardCornerRadius
    val shape = RoundedCornerShape(resolvedRadius)
    Surface(
        modifier = modifier
            .then(
                if (onClick != null) Modifier.clip(shape).clickable(onClick = onClick) else Modifier
            ),
        shape = shape,
        color = backgroundColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = tokens.cardTonalElevation,
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content,
        )
    }
}

@Composable
fun StatusPill(
    text: String,
    color: Color,
    containerColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier,
) {
    val isWireframe = NetShieldThemeExt.tokens.isWireframe
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (isWireframe) MaterialTheme.colorScheme.surface else containerColor)
            .border(
                1.dp,
                if (isWireframe) MaterialTheme.colorScheme.outline else color.copy(alpha = 0.35f),
                RoundedCornerShape(50),
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(13.dp),
            )
        } else {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color),
            )
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ModeChip(
    mode: AppMode,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = NetShieldThemeExt.status
    val lang = NetShieldThemeExt.language
    val isWireframe = NetShieldThemeExt.tokens.isWireframe
    val isLive = mode == AppMode.LIVE
    val color = if (isLive) status.safe else status.cyan
    val container = if (isLive) status.safeContainer else status.cyanContainer
    Surface(
        modifier = modifier
            .testTag("mode_chip_button")
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        color = if (isWireframe) MaterialTheme.colorScheme.surface else container,
        shape = RoundedCornerShape(50),
        border = BorderStroke(
            1.dp,
            if (isWireframe) MaterialTheme.colorScheme.outline else color.copy(alpha = 0.5f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color),
            )
            Text(
                text = mode.label(lang),
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun PeriodSegmentedControl(
    selected: UsagePeriod,
    onSelect: (UsagePeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val outerRadius = if (tokens.isWireframe) 10.dp else 14.dp
    val innerRadius = if (tokens.isWireframe) 7.dp else 10.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(outerRadius))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(outerRadius))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        UsagePeriod.entries.forEach { period ->
            val isSelected = period == selected
            val bg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                label = "period_bg",
            )
            val fg by animateColorAsState(
                targetValue = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                label = "period_fg",
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(44.dp)
                    .testTag("period_tab_${period.name.lowercase()}")
                    .clip(RoundedCornerShape(innerRadius))
                    .background(bg)
                    .clickable { onSelect(period) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = period.label(lang),
                    style = MaterialTheme.typography.labelLarge,
                    color = fg,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
fun DeviceTypeBadge(
    deviceType: DeviceType,
    accentColor: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier,
) {
    val tokens = NetShieldThemeExt.tokens
    val lang = NetShieldThemeExt.language
    val tileShape = RoundedCornerShape(tokens.iconTileCornerRadius)
    Box(
        modifier = modifier
            .size(size)
            .clip(tileShape)
            .background(
                if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer
                else accentColor.copy(alpha = 0.14f)
            )
            .border(
                1.dp,
                if (tokens.isWireframe) MaterialTheme.colorScheme.outline
                else accentColor.copy(alpha = 0.35f),
                tileShape,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = deviceTypeIcon(deviceType),
            contentDescription = deviceType.label(lang),
            tint = if (tokens.isWireframe) MaterialTheme.colorScheme.onSurface else accentColor,
            modifier = Modifier.size(size * 0.52f),
        )
    }
}

@Composable
fun QuotaProgressBar(
    usedMb: Double,
    quotaMb: Double,
    modifier: Modifier = Modifier,
    showLabels: Boolean = true,
) {
    val status = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val rawRatio = (usedMb / quotaMb.coerceAtLeast(1.0)).toFloat().coerceAtLeast(0f)
    val animatedRatio by animateFloatAsState(
        targetValue = rawRatio.coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "quota_ratio",
    )
    val barColor = when {
        rawRatio >= 1f -> status.danger
        rawRatio >= 0.8f -> status.warning
        else -> if (tokens.isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    }
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (tokens.isWireframe) 6.dp else 8.dp)
                .clip(RoundedCornerShape(50))
                .background(
                    if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer
                    else MaterialTheme.colorScheme.surfaceContainerHighest
                ),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedRatio)
                    .height(if (tokens.isWireframe) 6.dp else 8.dp)
                    .clip(RoundedCornerShape(50))
                    .background(
                        if (tokens.isWireframe) {
                            Brush.horizontalGradient(listOf(barColor, barColor))
                        } else {
                            Brush.horizontalGradient(
                                colors = if (rawRatio < 0.8f) {
                                    listOf(MaterialTheme.colorScheme.primary, status.cyan)
                                } else {
                                    listOf(barColor.copy(alpha = 0.85f), barColor)
                                }
                            )
                        }
                    ),
            )
            // Subtle 80% warning tick marker
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(if (tokens.isWireframe) 6.dp else 8.dp),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Box(
                    modifier = Modifier
                        .width(2.dp)
                        .height(if (tokens.isWireframe) 6.dp else 8.dp)
                        .background(status.warning.copy(alpha = 0.85f)),
                )
            }
        }
        if (showLabels) {
            Spacer(modifier = Modifier.height(5.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "${Formatters.formatData(usedMb)} / ${Formatters.formatData(quotaMb)}",
                    style = tokens.codeSmallStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                val pct = (rawRatio * 100).toInt()
                Text(
                    text = "$pct%",
                    style = tokens.codeSmallStyle.copy(fontWeight = FontWeight.Bold),
                    color = barColor,
                )
            }
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        if (actionText != null && onAction != null) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.secondary,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAction)
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            )
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    icon: ImageVector = Icons.Rounded.DevicesOther,
    modifier: Modifier = Modifier,
) {
    GlowCard(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
fun AlertBanner(
    title: String,
    subtitle: String,
    isCritical: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val status = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val accent = if (isCritical) status.danger else status.warning
    val bg = if (tokens.isWireframe) MaterialTheme.colorScheme.surface else if (isCritical) status.dangerContainer else status.warningContainer
    val corner = if (tokens.isWireframe) tokens.cardSmallCornerRadius else 16.dp
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(corner))
            .background(bg)
            .border(1.dp, accent.copy(alpha = if (tokens.isWireframe) 0.45f else 0.5f), RoundedCornerShape(corner))
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Icon(
            imageVector = if (isCritical) Icons.Rounded.Lock else Icons.Rounded.WarningAmber,
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(24.dp),
        )
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Surface(
            shape = RoundedCornerShape(if (tokens.isWireframe) tokens.controlCornerRadius else 10.dp),
            color = if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer else accent.copy(alpha = 0.2f),
            border = BorderStroke(1.dp, accent.copy(alpha = 0.6f)),
            modifier = Modifier
                .clip(RoundedCornerShape(if (tokens.isWireframe) tokens.controlCornerRadius else 10.dp))
                .clickable(onClick = onAction),
        ) {
            Text(
                text = actionLabel,
                style = MaterialTheme.typography.labelMedium,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                softWrap = false,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
    }
}

/**
 * Isolated 1-second countdown leaf composable. Collecting countdownNowMs here ensures
 * timer ticks ONLY recompose this tiny text row instead of the entire screen/list.
 */
@Composable
fun CountdownTimerText(
    blockUntilEpochMs: Long,
    nowFlow: StateFlow<Long>,
    prefix: String? = null,
    modifier: Modifier = Modifier,
) {
    val nowMs by nowFlow.collectAsStateWithLifecycle()
    val lang = NetShieldThemeExt.language
    val resolvedPrefix = prefix ?: if (lang == AppLanguage.ARABIC) "يعود الإنترنت خلال: " else "Reconnects in: "
    val remaining = blockUntilEpochMs - nowMs
    if (remaining > 0L) {
        val warningColor = NetShieldThemeExt.status.warning
        val codeStyle = NetShieldThemeExt.tokens.codeSmallStyle
        Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Timer,
                contentDescription = null,
                tint = warningColor,
                modifier = Modifier.size(15.dp),
            )
            Text(
                text = "$resolvedPrefix${Formatters.formatCountdown(remaining)}",
                style = codeStyle.copy(fontWeight = FontWeight.Bold),
                color = warningColor,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun RelativeTimeText(
    timestampEpochMs: Long,
    nowFlow: StateFlow<Long>,
    modifier: Modifier = Modifier,
) {
    val nowMs by nowFlow.collectAsStateWithLifecycle()
    val lang = NetShieldThemeExt.language
    Text(
        text = Formatters.formatRelativeTime(timestampEpochMs, nowMs, lang),
        style = MaterialTheme.typography.labelSmall,
        color = NetShieldThemeExt.status.mutedText,
        maxLines = 1,
        modifier = modifier,
    )
}


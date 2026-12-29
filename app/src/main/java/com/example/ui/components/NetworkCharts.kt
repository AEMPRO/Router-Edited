package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.DeviceType
import com.example.data.model.Formatters
import com.example.data.model.HistoryPoint
import com.example.data.model.TrackedApp
import com.example.ui.theme.ChartBrowsing
import com.example.ui.theme.ChartFacebook
import com.example.ui.theme.ChartGaming
import com.example.ui.theme.ChartInstagram
import com.example.ui.theme.ChartSnapchat
import com.example.ui.theme.ChartTikTok
import com.example.ui.theme.MonoCodeSmall
import com.example.ui.theme.MonoMetricMedium
import com.example.ui.theme.NetShieldThemeExt

@Composable
fun RadialUsageGauge(
    usedMb: Double,
    quotaMb: Double?,
    label: String,
    size: Dp = 148.dp,
    modifier: Modifier = Modifier,
) {
    val status = NetShieldThemeExt.status
    val tokens = NetShieldThemeExt.tokens
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    val trackColor = if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainerHighest

    val rawRatio = if (quotaMb != null && quotaMb > 0.0) {
        (usedMb / quotaMb).toFloat().coerceAtLeast(0f)
    } else {
        0.55f
    }
    val sweepTarget = rawRatio.coerceIn(0f, 1f) * 260f
    val animatedSweep by animateFloatAsState(
        targetValue = sweepTarget,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "gauge_sweep",
    )

    val arcColors = remember(quotaMb, rawRatio >= 1f, rawRatio >= 0.8f, primary, secondary, status, tokens.isWireframe) {
        when {
            quotaMb != null && rawRatio >= 1f -> listOf(status.danger, status.danger.copy(alpha = if (tokens.isWireframe) 1f else 0.78f))
            quotaMb != null && rawRatio >= 0.8f -> if (tokens.isWireframe) listOf(primary, primary) else listOf(status.warning, status.danger.copy(alpha = 0.88f))
            else -> if (tokens.isWireframe) listOf(primary, primary) else listOf(primary, secondary)
        }
    }

    val arcBrush = remember(arcColors) { Brush.sweepGradient(colors = arcColors) }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(8.dp)) {
            val strokeWidth = 11.dp.toPx()
            val arcSize = Size(this.size.width - strokeWidth, this.size.height - strokeWidth)
            val topLeft = Offset(strokeWidth / 2f, strokeWidth / 2f)
            val arcStyle = Stroke(width = strokeWidth, cap = StrokeCap.Round)

            drawArc(
                color = trackColor,
                startAngle = 140f,
                sweepAngle = 260f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = arcStyle,
            )
            if (animatedSweep > 0f) {
                drawArc(
                    brush = arcBrush,
                    startAngle = 140f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = arcStyle,
                )
            }
        }
        Column(
            modifier = Modifier.padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = Formatters.formatData(usedMb),
                style = tokens.metricMediumStyle.copy(
                    fontSize = if (size < 138.dp) 15.sp else 18.sp,
                    fontWeight = FontWeight.Bold,
                ),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
                textAlign = TextAlign.Center,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            if (quotaMb != null && quotaMb > 0.0) {
                val pct = (rawRatio * 100).toInt()
                Text(
                    text = "$pct%",
                    style = tokens.codeSmallStyle.copy(fontWeight = FontWeight.Bold),
                    color = when {
                        rawRatio >= 1f -> status.danger
                        rawRatio >= 0.8f -> status.warning
                        else -> if (tokens.isWireframe) MaterialTheme.colorScheme.primary else secondary
                    },
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun ConsumptionLineChart(
    points: List<HistoryPoint>,
    modifier: Modifier = Modifier,
) {
    if (points.isEmpty()) return
    val tokens = NetShieldThemeExt.tokens
    val lineColor = if (tokens.isWireframe) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
    val primaryColor = MaterialTheme.colorScheme.primary
    val fillTop = primaryColor.copy(alpha = if (tokens.isWireframe) 0.14f else 0.28f)
    val gridColor = if (tokens.isWireframe) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant
    val dotCenterColor = MaterialTheme.colorScheme.background
    val strokeWidthDp = if (tokens.isWireframe) 2.dp else 3.dp

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(164.dp)
                .padding(horizontal = 8.dp, vertical = 12.dp)
                .drawWithCache {
                    val maxVal = (points.maxOfOrNull { it.totalMb } ?: 1.0).coerceAtLeast(1.0)
                    val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width

                    val coords = points.mapIndexed { idx, p ->
                        val x = idx * stepX
                        val y = size.height - ((p.totalMb / maxVal).toFloat() * size.height * 0.86f)
                        Offset(x, y)
                    }

                    val linePath = Path().apply {
                        coords.forEachIndexed { idx, pt ->
                            if (idx == 0) moveTo(pt.x, pt.y)
                            else {
                                val prev = coords[idx - 1]
                                val midX = (prev.x + pt.x) / 2f
                                cubicTo(midX, prev.y, midX, pt.y, pt.x, pt.y)
                            }
                        }
                    }

                    val fillPath = Path().apply {
                        addPath(linePath)
                        lineTo(coords.last().x, size.height)
                        lineTo(coords.first().x, size.height)
                        close()
                    }

                    val fillBrush = Brush.verticalGradient(
                        colors = listOf(fillTop, Color.Transparent),
                        startY = 0f,
                        endY = size.height,
                    )
                    val lineBrush = Brush.horizontalGradient(
                        colors = listOf(primaryColor, lineColor),
                    )
                    val lineStroke = Stroke(width = strokeWidthDp.toPx(), cap = StrokeCap.Round)
                    val gridStroke = 1.dp.toPx()
                    val outerRadius = 5.5.dp.toPx()
                    val innerRadius = 3.5.dp.toPx()

                    onDrawBehind {
                        for (i in 0..3) {
                            val y = size.height * (i / 3f)
                            drawLine(
                                color = gridColor,
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = gridStroke,
                            )
                        }
                        drawPath(path = fillPath, brush = fillBrush)
                        drawPath(path = linePath, brush = lineBrush, style = lineStroke)
                        for (pt in coords) {
                            drawCircle(color = dotCenterColor, radius = outerRadius, center = pt)
                            drawCircle(color = lineColor, radius = innerRadius, center = pt)
                        }
                    }
                },
        )
        Spacer(modifier = Modifier.height(6.dp))
        val lang = NetShieldThemeExt.language
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            points.forEach { pt ->
                Text(
                    text = Formatters.translateHistoryLabel(pt.label, lang),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    softWrap = false,
                )
            }
        }
    }
}

@Composable
fun AppBreakdownBars(
    items: List<Pair<TrackedApp, Double>>,
    modifier: Modifier = Modifier,
) {
    val tokens = NetShieldThemeExt.tokens
    val total = remember(items) { items.sumOf { it.second }.coerceAtLeast(1.0) }
    val swatchShape = if (tokens.useSquareChartLegend) RoundedCornerShape(2.dp) else CircleShape
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        items.forEachIndexed { idx, (app, mb) ->
            val ratio = (mb / total).toFloat().coerceIn(0f, 1f)
            val barColor = if (tokens.isMonochromeCharts && tokens.chartRamp.isNotEmpty()) {
                tokens.chartRamp[idx % tokens.chartRamp.size]
            } else {
                app.color
            }
            val animated by animateFloatAsState(
                targetValue = ratio,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "app_bar_${app.id}",
            )
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(if (tokens.useSquareChartLegend) 8.dp else 10.dp)
                                .clip(swatchShape)
                                .background(barColor),
                        )
                        Text(
                            text = app.label(NetShieldThemeExt.language),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "${Formatters.formatData(mb)} (${(ratio * 100).toInt()}%)",
                        style = tokens.codeSmallStyle,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(if (tokens.isWireframe) 6.dp else 8.dp)
                        .clip(RoundedCornerShape(if (tokens.isWireframe) 3.dp else 50.dp))
                        .background(
                            if (tokens.isWireframe) MaterialTheme.colorScheme.secondaryContainer
                            else MaterialTheme.colorScheme.surfaceContainerHighest
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animated)
                            .height(if (tokens.isWireframe) 6.dp else 8.dp)
                            .clip(RoundedCornerShape(if (tokens.isWireframe) 3.dp else 50.dp))
                            .background(barColor),
                    )
                }
            }
        }
    }
}

@Composable
fun DeviceTypeDonutChart(
    items: List<Pair<DeviceType, Double>>,
    modifier: Modifier = Modifier,
) {
    val tokens = NetShieldThemeExt.tokens
    val total = remember(items) { items.sumOf { it.second }.coerceAtLeast(1.0) }
    val palette = remember(tokens.isMonochromeCharts, tokens.chartRamp) {
        if (tokens.isMonochromeCharts && tokens.chartRamp.size >= 6) {
            mapOf(
                DeviceType.SMART_TV to tokens.chartRamp[0],
                DeviceType.SMARTPHONE to tokens.chartRamp[1],
                DeviceType.GAMING to tokens.chartRamp[2],
                DeviceType.LAPTOP to tokens.chartRamp[3],
                DeviceType.TABLET to tokens.chartRamp[4],
                DeviceType.IOT to tokens.chartRamp[5],
            )
        } else {
            mapOf(
                DeviceType.SMART_TV to ChartTikTok,
                DeviceType.SMARTPHONE to ChartFacebook,
                DeviceType.GAMING to ChartGaming,
                DeviceType.LAPTOP to ChartBrowsing,
                DeviceType.TABLET to ChartInstagram,
                DeviceType.IOT to ChartSnapchat,
            )
        }
    }
    val swatchShape = if (tokens.useSquareChartLegend) RoundedCornerShape(2.dp) else CircleShape

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Box(modifier = Modifier.size(124.dp), contentAlignment = Alignment.Center) {
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp)
                    .drawWithCache {
                        val stroke = 14.dp.toPx()
                        val arcSize = Size(size.width - stroke, size.height - stroke)
                        val topLeft = Offset(stroke / 2f, stroke / 2f)
                        val arcStyle = Stroke(width = stroke, cap = StrokeCap.Butt)
                        val segments = ArrayList<Triple<Color, Float, Float>>(items.size)
                        var startAngle = -90f
                        for ((type, value) in items) {
                            val sweep = ((value / total) * 360.0).toFloat()
                            segments.add(
                                Triple(
                                    palette[type] ?: ChartFacebook,
                                    startAngle,
                                    (sweep - 2.5f).coerceAtLeast(1f),
                                )
                            )
                            startAngle += sweep
                        }
                        onDrawBehind {
                            for ((color, start, sweep) in segments) {
                                drawArc(
                                    color = color,
                                    startAngle = start,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = arcStyle,
                                )
                            }
                        }
                    },
            ) {}
            Text(
                text = Formatters.formatData(total),
                style = tokens.codeSmallStyle.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                softWrap = false,
            )
        }
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            items.forEach { (type, value) ->
                val color = palette[type] ?: ChartFacebook
                val pct = ((value / total) * 100).toInt()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(swatchShape)
                                .background(color),
                        )
                        Text(
                            text = type.label(NetShieldThemeExt.language),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = "$pct%",
                        style = tokens.codeSmallStyle.copy(fontWeight = FontWeight.Bold),
                        color = if (tokens.isMonochromeCharts) MaterialTheme.colorScheme.onSurface else color,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

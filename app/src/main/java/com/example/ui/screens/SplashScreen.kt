package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.ui.theme.NetShieldThemeExt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Minimalist dark splash screen matching the requested layout:
 * centered app logo + name lockup, and bottom "from / ∞ amebro" brand mark.
 */
@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val logoAlpha = remember { Animatable(0f) }
    val logoScale = remember { Animatable(0.92f) }
    val brandAlpha = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(1f, animationSpec = spring(dampingRatio = 0.72f, stiffness = Spring.StiffnessMediumLow))
        }
        launch {
            delay(180L)
            brandAlpha.animateTo(1f, animationSpec = tween(durationMillis = 450, easing = FastOutSlowInEasing))
        }
        delay(1350L)
        onFinished()
    }

    val splashBg = Color(0xFF09131D)
    val amebroBlue = Color(0xFF2162D6)
    val fromSlate = Color(0xFF6B7F99)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(splashBg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .testTag("splash_screen"),
    ) {
        // Center lockup: App Logo + App Name side-by-side (clean minimalist style)
        Row(
            modifier = Modifier
                .align(Alignment.Center)
                .alpha(logoAlpha.value)
                .scale(logoScale.value)
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val strings = NetShieldThemeExt.strings
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.ic_netshield_icon_1798552478108)
            } else {
                null
            }
            AsyncImage(
                model = R.drawable.ic_netshield_icon_1798552478108,
                contentDescription = strings.appTitle,
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp)),
            )
            Text(
                text = strings.appTitle,
                style = MaterialTheme.typography.displaySmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                ),
                color = Color(0xFFEEF5FF),
                maxLines = 1,
            )
        }

        // Bottom lockup: "from" above "∞ amebro" (explicit LTR so mark never flips in Arabic RTL)
        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(bottom = 44.dp)
                    .alpha(brandAlpha.value),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "from",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Normal,
                        letterSpacing = 0.4.sp,
                    ),
                    color = fromSlate,
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    AmebroInfinityMark(
                        color = amebroBlue,
                        modifier = Modifier.size(width = 30.dp, height = 18.dp),
                    )
                    Text(
                        text = "amebro",
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = 21.sp,
                            fontWeight = FontWeight.SemiBold,
                            letterSpacing = (-0.2).sp,
                        ),
                        color = amebroBlue,
                    )
                }
            }
        }
    }
}

@Composable
private fun AmebroInfinityMark(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val midY = h * 0.5f
        val strokeWidth = h * 0.21f

        val path = Path().apply {
            // Smooth continuous infinity loop matching the attached amebro logo mark
            moveTo(w * 0.5f, midY)
            cubicTo(
                w * 0.36f, h * 0.08f,
                w * 0.07f, h * 0.08f,
                w * 0.07f, midY,
            )
            cubicTo(
                w * 0.07f, h * 0.92f,
                w * 0.36f, h * 0.92f,
                w * 0.5f, midY,
            )
            cubicTo(
                w * 0.64f, h * 0.08f,
                w * 0.93f, h * 0.08f,
                w * 0.93f, midY,
            )
            cubicTo(
                w * 0.93f, h * 0.92f,
                w * 0.64f, h * 0.92f,
                w * 0.5f, midY,
            )
            close()
        }

        drawPath(
            path = path,
            color = color,
            style = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round,
                join = StrokeJoin.Round,
            ),
        )
    }
}

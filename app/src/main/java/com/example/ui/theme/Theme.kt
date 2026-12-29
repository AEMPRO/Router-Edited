package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.model.AppDesignStyle
import com.example.data.model.AppLanguage
import com.example.data.model.AppThemeMode
import com.example.data.model.BreezeAccent

data class BreezeAccentColors(
    val lightPrimary: Color,
    val lightOnPrimary: Color,
    val lightPrimarySoft: Color,
    val lightOnPrimarySoft: Color,
    val darkPrimary: Color,
    val darkOnPrimary: Color,
    val darkPrimarySoft: Color,
    val darkOnPrimarySoft: Color,
    val darkPrimaryText: Color,
)

fun breezeAccentColors(accent: BreezeAccent): BreezeAccentColors = when (accent) {
    BreezeAccent.ORANGE -> BreezeAccentColors(
        lightPrimary = Color(0xFFF44C26),
        lightOnPrimary = Color(0xFF212121),
        lightPrimarySoft = Color(0xFFFFEEEA),
        lightOnPrimarySoft = Color(0xFFC32C00),
        darkPrimary = Color(0xFFF44C26),
        darkOnPrimary = Color(0xFF212121),
        darkPrimarySoft = Color(0xFF4A241B),
        darkOnPrimarySoft = Color(0xFFFFC9BB),
        darkPrimaryText = Color(0xFFF44C26),
    )
    BreezeAccent.AMBER -> BreezeAccentColors(
        lightPrimary = Color(0xFFFFC900),
        lightOnPrimary = Color(0xFF181A1C),
        lightPrimarySoft = Color(0xFFFFF6CC),
        lightOnPrimarySoft = Color(0xFF7A5600),
        darkPrimary = Color(0xFFFFC900),
        darkOnPrimary = Color(0xFF181A1C),
        darkPrimarySoft = Color(0xFF3D3000),
        darkOnPrimarySoft = Color(0xFFFFE680),
        darkPrimaryText = Color(0xFFFFC900),
    )
    BreezeAccent.GREEN -> BreezeAccentColors(
        lightPrimary = Color(0xFF10B956),
        lightOnPrimary = Color(0xFF111214),
        lightPrimarySoft = Color(0xFFE3F9EC),
        lightOnPrimarySoft = Color(0xFF0A6B32),
        darkPrimary = Color(0xFF10B956),
        darkOnPrimary = Color(0xFF111214),
        darkPrimarySoft = Color(0xFF0D3820),
        darkOnPrimarySoft = Color(0xFF7CEBAA),
        darkPrimaryText = Color(0xFF34D375),
    )
    BreezeAccent.BLUE -> BreezeAccentColors(
        lightPrimary = Color(0xFF1677F2),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimarySoft = Color(0xFFE6F0FE),
        lightOnPrimarySoft = Color(0xFF0B4EA8),
        darkPrimary = Color(0xFF3B8FF7),
        darkOnPrimary = Color(0xFFFFFFFF),
        darkPrimarySoft = Color(0xFF142E52),
        darkOnPrimarySoft = Color(0xFFA6CCFF),
        darkPrimaryText = Color(0xFF5CA4FA),
    )
    BreezeAccent.NAVY -> BreezeAccentColors(
        lightPrimary = Color(0xFF003893),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimarySoft = Color(0xFFE5ECF8),
        lightOnPrimarySoft = Color(0xFF002B73),
        darkPrimary = Color(0xFF4E80D9),
        darkOnPrimary = Color(0xFFFFFFFF),
        darkPrimarySoft = Color(0xFF122342),
        darkOnPrimarySoft = Color(0xFFADC8FA),
        darkPrimaryText = Color(0xFF6B99E8),
    )
    BreezeAccent.PURPLE -> BreezeAccentColors(
        lightPrimary = Color(0xFF7C4DFF),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimarySoft = Color(0xFFEFEAFF),
        lightOnPrimarySoft = Color(0xFF4B1EC4),
        darkPrimary = Color(0xFF9B75FF),
        darkOnPrimary = Color(0xFF111214),
        darkPrimarySoft = Color(0xFF2B1C54),
        darkOnPrimarySoft = Color(0xFFD1C2FF),
        darkPrimaryText = Color(0xFFA685FF),
    )
    BreezeAccent.PINK -> BreezeAccentColors(
        lightPrimary = Color(0xFFF01E6E),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimarySoft = Color(0xFFFDE7F0),
        lightOnPrimarySoft = Color(0xFFA30D47),
        darkPrimary = Color(0xFFF74D8D),
        darkOnPrimary = Color(0xFF111214),
        darkPrimarySoft = Color(0xFF4A1429),
        darkOnPrimarySoft = Color(0xFFFFB3CF),
        darkPrimaryText = Color(0xFFFF669E),
    )
    BreezeAccent.CHARCOAL -> BreezeAccentColors(
        lightPrimary = Color(0xFF111214),
        lightOnPrimary = Color(0xFFFFFFFF),
        lightPrimarySoft = Color(0xFFECEEF0),
        lightOnPrimarySoft = Color(0xFF181A1C),
        darkPrimary = Color(0xFFE7E8EB),
        darkOnPrimary = Color(0xFF111214),
        darkPrimarySoft = Color(0xFF2C2E33),
        darkOnPrimarySoft = Color(0xFFF5F6F8),
        darkPrimaryText = Color(0xFFE7E8EB),
    )
}

private fun breezeLightColorScheme(accent: BreezeAccent) = breezeAccentColors(accent).let { a ->
    lightColorScheme(
        primary = a.lightPrimary,
        onPrimary = a.lightOnPrimary,
        primaryContainer = a.lightPrimarySoft,
        onPrimaryContainer = a.lightOnPrimarySoft,
        secondary = BreezeLightSecondary,
        onSecondary = BreezeLightOnSecondary,
        secondaryContainer = BreezeLightSecondarySoft,
        onSecondaryContainer = BreezeLightOnSecondarySoft,
        tertiary = BreezeLightTertiary,
        onTertiary = BreezeLightOnTertiary,
        tertiaryContainer = BreezeLightTertiarySoft,
        onTertiaryContainer = BreezeLightOnTertiarySoft,
        background = BreezeLightBackground,
        onBackground = BreezeLightInk,
        surface = BreezeLightSurface,
        onSurface = BreezeLightInk,
        surfaceVariant = BreezeLightSurface2,
        onSurfaceVariant = BreezeLightInk2,
        surfaceContainerLowest = BreezeLightBackground,
        surfaceContainerLow = BreezeLightSurface2,
        surfaceContainer = BreezeLightSurface2,
        surfaceContainerHigh = BreezeLightSurface2,
        surfaceContainerHighest = BreezeLightLine,
        error = BreezeLightDanger,
        onError = BreezeLightOnDanger,
        errorContainer = BreezeLightDanger.copy(alpha = 0.12f),
        onErrorContainer = BreezeLightDanger,
        outline = BreezeLightLine,
        outlineVariant = BreezeLightLine,
    )
}

private fun breezeDarkColorScheme(accent: BreezeAccent) = breezeAccentColors(accent).let { a ->
    darkColorScheme(
        primary = a.darkPrimary,
        onPrimary = a.darkOnPrimary,
        primaryContainer = a.darkPrimarySoft,
        onPrimaryContainer = a.darkOnPrimarySoft,
        secondary = BreezeDarkSecondary,
        onSecondary = BreezeDarkOnSecondary,
        secondaryContainer = BreezeDarkSecondarySoft,
        onSecondaryContainer = BreezeDarkOnSecondarySoft,
        tertiary = BreezeDarkTertiary,
        onTertiary = BreezeDarkOnTertiary,
        tertiaryContainer = BreezeDarkTertiarySoft,
        onTertiaryContainer = BreezeDarkOnTertiarySoft,
        background = BreezeDarkBackground,
        onBackground = BreezeDarkInk,
        surface = BreezeDarkSurface,
        onSurface = BreezeDarkInk,
        surfaceVariant = BreezeDarkSurface2,
        onSurfaceVariant = BreezeDarkInk2,
        surfaceContainerLowest = BreezeDarkBackground,
        surfaceContainerLow = BreezeDarkSurface,
        surfaceContainer = BreezeDarkSurface2,
        surfaceContainerHigh = BreezeDarkSurface2,
        surfaceContainerHighest = BreezeDarkLine,
        error = BreezeDarkDanger,
        onError = BreezeDarkOnDanger,
        errorContainer = BreezeDarkDanger.copy(alpha = 0.16f),
        onErrorContainer = BreezeDarkDanger,
        outline = BreezeDarkLine,
        outlineVariant = BreezeDarkLine,
    )
}

private val NetShieldDarkColorScheme = darkColorScheme(
    primary = ElectricBlue,
    onPrimary = NavyBackground,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = IceWhite,
    secondary = CyanAccent,
    onSecondary = NavyBackground,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanAccent,
    tertiary = SafeGreen,
    onTertiary = NavyBackground,
    tertiaryContainer = SafeGreenContainer,
    onTertiaryContainer = SafeGreen,
    background = NavyBackground,
    onBackground = IceWhite,
    surface = NavySurface,
    onSurface = IceWhite,
    surfaceVariant = NavySurfaceVariant,
    onSurfaceVariant = SlateText,
    surfaceContainerLowest = NavySurfaceLowest,
    surfaceContainerLow = NavySurface,
    surfaceContainer = NavySurfaceVariant,
    surfaceContainerHigh = NavySurfaceHigh,
    surfaceContainerHighest = Color(0xFF223656),
    error = DangerCoral,
    onError = IceWhite,
    errorContainer = DangerCoralContainer,
    onErrorContainer = DangerCoral,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF162742),
)

private val NetShieldLightColorScheme = lightColorScheme(
    primary = ElectricBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD9ECFF),
    onPrimaryContainer = Color(0xFF0A2E57),
    secondary = Color(0xFF008396),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD3F4FA),
    onSecondaryContainer = Color(0xFF04444F),
    tertiary = Color(0xFF0F8C5F),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD6F7E9),
    onTertiaryContainer = Color(0xFF07462F),
    background = Color(0xFFF4F7FC),
    onBackground = Color(0xFF0B1628),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B1628),
    surfaceVariant = Color(0xFFE7EFF9),
    onSurfaceVariant = Color(0xFF495F7D),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFE),
    surfaceContainer = Color(0xFFEDF3FA),
    surfaceContainerHigh = Color(0xFFE2EBF6),
    surfaceContainerHighest = Color(0xFFD6E2F1),
    error = Color(0xFFD92D42),
    onError = Color.White,
    errorContainer = Color(0xFFFDE4E7),
    onErrorContainer = Color(0xFF7A0D1B),
    outline = Color(0xFFC9D7E8),
    outlineVariant = Color(0xFFDAE4F1),
)

private val WireframeLightColorScheme = lightColorScheme(
    primary = WfLightPrimary,
    onPrimary = WfLightOnPrimary,
    primaryContainer = WfLightSecondary,
    onPrimaryContainer = WfLightForeground,
    secondary = WfLightForeground,
    onSecondary = WfLightBackground,
    secondaryContainer = WfLightSecondary,
    onSecondaryContainer = WfLightForeground,
    tertiary = WfLightPrimary,
    onTertiary = WfLightOnPrimary,
    tertiaryContainer = WfLightSecondary,
    onTertiaryContainer = WfLightForeground,
    background = WfLightBackground,
    onBackground = WfLightForeground,
    surface = WfLightCard,
    onSurface = WfLightForeground,
    surfaceVariant = WfLightSecondary,
    onSurfaceVariant = WfLightMutedForeground,
    surfaceContainerLowest = WfLightBackground,
    surfaceContainerLow = WfLightSidebar,
    surfaceContainer = WfLightSecondary,
    surfaceContainerHigh = WfLightSurfaceHigh,
    surfaceContainerHighest = WfLightSurfaceHighest,
    error = WfLightDestructive,
    onError = WfLightBackground,
    errorContainer = WfLightDestructiveContainer,
    onErrorContainer = WfLightDestructive,
    outline = WfLightBorder,
    outlineVariant = WfLightBorderVariant,
)

private val WireframeDarkColorScheme = darkColorScheme(
    primary = WfDarkPrimary,
    onPrimary = WfDarkOnPrimary,
    primaryContainer = WfDarkSecondary,
    onPrimaryContainer = WfDarkForeground,
    secondary = WfDarkForeground,
    onSecondary = WfDarkBackground,
    secondaryContainer = WfDarkSecondary,
    onSecondaryContainer = WfDarkForeground,
    tertiary = WfDarkPrimary,
    onTertiary = WfDarkOnPrimary,
    tertiaryContainer = WfDarkSecondary,
    onTertiaryContainer = WfDarkForeground,
    background = WfDarkBackground,
    onBackground = WfDarkForeground,
    surface = WfDarkCard,
    onSurface = WfDarkForeground,
    surfaceVariant = WfDarkSecondary,
    onSurfaceVariant = WfDarkMutedForeground,
    surfaceContainerLowest = WfDarkBackground,
    surfaceContainerLow = WfDarkSidebar,
    surfaceContainer = WfDarkSecondary,
    surfaceContainerHigh = WfDarkSurfaceHigh,
    surfaceContainerHighest = WfDarkSurfaceHighest,
    error = WfDarkDestructive,
    onError = WfDarkBackground,
    errorContainer = WfDarkDestructiveContainer,
    onErrorContainer = WfDarkDestructive,
    outline = WfDarkBorder,
    outlineVariant = WfDarkBorderVariant,
)

@Immutable
data class NetShieldStatusColors(
    val safe: Color = SafeGreen,
    val safeContainer: Color = SafeGreenContainer,
    val warning: Color = WarningAmber,
    val warningContainer: Color = WarningAmberContainer,
    val danger: Color = DangerCoral,
    val dangerContainer: Color = DangerCoralContainer,
    val cyan: Color = CyanAccent,
    val cyanContainer: Color = CyanContainer,
    val borderGlow: Color = HairlineGlow,
    val mutedText: Color = MutedText,
)

@Immutable
data class NetShieldDesignTokens(
    val style: AppDesignStyle = AppDesignStyle.DEFAULT,
    val isDark: Boolean = true,
    val useAmbientGlow: Boolean = true,
    val cardCornerRadius: Dp = 20.dp,
    val cardSmallCornerRadius: Dp = 16.dp,
    val controlCornerRadius: Dp = 12.dp,
    val iconTileCornerRadius: Dp = 14.dp,
    val buttonCornerRadius: Dp = 14.dp,
    val cardTonalElevation: Dp = 1.dp,
    val navBarHasTopBorder: Boolean = false,
    val useSquareChartLegend: Boolean = false,
    val isMonochromeCharts: Boolean = false,
    val chartRamp: List<Color> = emptyList(),
    val heroScrimColors: List<Color> = listOf(
        Color(0x2E070D19),
        Color(0x99071226),
        Color(0xE8070D19),
    ),
    val metricMediumStyle: TextStyle = MonoMetricMedium,
    val codeSmallStyle: TextStyle = MonoCodeSmall,
) {
    val isWireframe: Boolean get() = style == AppDesignStyle.WIREFRAME
    val isBreeze: Boolean get() = style == AppDesignStyle.BREEZE
}

val LocalStatusColors = staticCompositionLocalOf { NetShieldStatusColors() }
val LocalDesignTokens = staticCompositionLocalOf { NetShieldDesignTokens() }
val LocalAppLanguage = staticCompositionLocalOf { AppLanguage.ARABIC }
val LocalAppStrings = staticCompositionLocalOf<AppStrings> { ArabicStrings }

val NetShieldShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

val WireframeShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(10.dp),
    extraLarge = RoundedCornerShape(14.dp),
)

val BreezeShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(20.dp),
)

@Composable
fun NetShieldTheme(
    designStyle: AppDesignStyle = AppDesignStyle.DEFAULT,
    themeMode: AppThemeMode = AppThemeMode.DARK,
    breezeAccent: BreezeAccent = BreezeAccent.ORANGE,
    language: AppLanguage = AppLanguage.ARABIC,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val effectiveDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> systemDark
    }

    val colorScheme = when (designStyle) {
        AppDesignStyle.DEFAULT -> if (effectiveDark) NetShieldDarkColorScheme else NetShieldLightColorScheme
        AppDesignStyle.WIREFRAME -> if (effectiveDark) WireframeDarkColorScheme else WireframeLightColorScheme
        AppDesignStyle.BREEZE -> if (effectiveDark) breezeDarkColorScheme(breezeAccent) else breezeLightColorScheme(breezeAccent)
    }

    val statusColors = remember(designStyle, effectiveDark) {
        when (designStyle) {
            AppDesignStyle.DEFAULT -> if (effectiveDark) {
                NetShieldStatusColors()
            } else {
                NetShieldStatusColors(
                    safe = Color(0xFF0F8C5F),
                    safeContainer = Color(0xFFD6F7E9),
                    warning = Color(0xFFB87000),
                    warningContainer = Color(0xFFFFF0D4),
                    danger = Color(0xFFD92D42),
                    dangerContainer = Color(0xFFFDE4E7),
                    cyan = Color(0xFF008396),
                    cyanContainer = Color(0xFFD3F4FA),
                    borderGlow = Color(0x400F6AC7),
                    mutedText = Color(0xFF5D728F),
                )
            }
            AppDesignStyle.WIREFRAME -> if (effectiveDark) {
                NetShieldStatusColors(
                    safe = WfDarkForeground,
                    safeContainer = WfDarkSecondary,
                    warning = WfDarkMutedForeground,
                    warningContainer = WfDarkSecondary,
                    danger = WfDarkDestructive,
                    dangerContainer = WfDarkDestructiveContainer,
                    cyan = WfDarkPrimary,
                    cyanContainer = WfDarkSecondary,
                    borderGlow = WfDarkBorder,
                    mutedText = WfDarkMutedForeground,
                )
            } else {
                NetShieldStatusColors(
                    safe = WfLightPrimary,
                    safeContainer = WfLightSecondary,
                    warning = WfLightMutedForeground,
                    warningContainer = WfLightSecondary,
                    danger = WfLightDestructive,
                    dangerContainer = WfLightDestructiveContainer,
                    cyan = WfLightForeground,
                    cyanContainer = WfLightSecondary,
                    borderGlow = WfLightBorder,
                    mutedText = WfLightMutedForeground,
                )
            }
            AppDesignStyle.BREEZE -> if (effectiveDark) {
                NetShieldStatusColors(
                    safe = BreezeDarkSuccess,
                    safeContainer = BreezeDarkTertiarySoft,
                    warning = BreezeDarkWarning,
                    warningContainer = BreezeDarkWarning.copy(alpha = 0.16f),
                    danger = BreezeDarkDanger,
                    dangerContainer = BreezeDarkDanger.copy(alpha = 0.16f),
                    cyan = BreezeDarkTertiary,
                    cyanContainer = BreezeDarkTertiarySoft,
                    borderGlow = BreezeDarkLine,
                    mutedText = BreezeDarkInk2,
                )
            } else {
                NetShieldStatusColors(
                    safe = BreezeLightSuccess,
                    safeContainer = BreezeLightTertiarySoft,
                    warning = BreezeLightWarning,
                    warningContainer = BreezeLightWarning.copy(alpha = 0.14f),
                    danger = BreezeLightDanger,
                    dangerContainer = BreezeLightDanger.copy(alpha = 0.12f),
                    cyan = BreezeLightTertiary,
                    cyanContainer = BreezeLightTertiarySoft,
                    borderGlow = BreezeLightLine,
                    mutedText = BreezeLightInk2,
                )
            }
        }
    }

    val designTokens = remember(designStyle, effectiveDark, language) {
        when (designStyle) {
            AppDesignStyle.DEFAULT -> if (effectiveDark) {
                NetShieldDesignTokens()
            } else {
                NetShieldDesignTokens(
                    isDark = false,
                    useAmbientGlow = true,
                    cardTonalElevation = 0.dp,
                    heroScrimColors = listOf(
                        Color(0xA6FFFFFF),
                        Color(0xD6F4F7FC),
                        Color(0xF5FFFFFF),
                    ),
                )
            }
            AppDesignStyle.WIREFRAME -> NetShieldDesignTokens(
                style = AppDesignStyle.WIREFRAME,
                isDark = effectiveDark,
                useAmbientGlow = false,
                cardCornerRadius = 14.dp,
                cardSmallCornerRadius = 10.dp,
                controlCornerRadius = 8.dp,
                iconTileCornerRadius = 6.dp,
                buttonCornerRadius = 8.dp,
                cardTonalElevation = 0.dp,
                navBarHasTopBorder = true,
                useSquareChartLegend = true,
                isMonochromeCharts = true,
                chartRamp = if (effectiveDark) WfChartRampDark else WfChartRampLight,
                heroScrimColors = if (effectiveDark) {
                    listOf(
                        WfDarkBackground.copy(alpha = 0.35f),
                        WfDarkCard.copy(alpha = 0.80f),
                        WfDarkBackground.copy(alpha = 0.94f),
                    )
                } else {
                    listOf(
                        WfLightBackground.copy(alpha = 0.55f),
                        WfLightBackground.copy(alpha = 0.86f),
                        WfLightBackground.copy(alpha = 0.96f),
                    )
                },
                metricMediumStyle = wireframeMetricMedium(language),
                codeSmallStyle = wireframeCodeSmall(language),
            )
            AppDesignStyle.BREEZE -> NetShieldDesignTokens(
                style = AppDesignStyle.BREEZE,
                isDark = effectiveDark,
                useAmbientGlow = false,
                cardCornerRadius = 16.dp,
                cardSmallCornerRadius = 12.dp,
                controlCornerRadius = 12.dp,
                iconTileCornerRadius = 12.dp,
                buttonCornerRadius = 999.dp,
                cardTonalElevation = 0.dp,
                navBarHasTopBorder = true,
                useSquareChartLegend = false,
                isMonochromeCharts = false,
            )
        }
    }

    val typography = remember(designStyle, language) {
        when (designStyle) {
            AppDesignStyle.DEFAULT -> netShieldTypography(language)
            AppDesignStyle.WIREFRAME -> wireframeTypography(language)
            AppDesignStyle.BREEZE -> breezeTypography(language)
        }
    }

    val shapes = when (designStyle) {
        AppDesignStyle.DEFAULT -> NetShieldShapes
        AppDesignStyle.WIREFRAME -> WireframeShapes
        AppDesignStyle.BREEZE -> BreezeShapes
    }

    val layoutDirection = if (language == AppLanguage.ARABIC) LayoutDirection.Rtl else LayoutDirection.Ltr
    val appStrings = remember(language) { appStringsFor(language) }

    CompositionLocalProvider(
        LocalLayoutDirection provides layoutDirection,
        LocalStatusColors provides statusColors,
        LocalDesignTokens provides designTokens,
        LocalAppLanguage provides language,
        LocalAppStrings provides appStrings,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}

object NetShieldThemeExt {
    val status: NetShieldStatusColors
        @Composable get() = LocalStatusColors.current

    val tokens: NetShieldDesignTokens
        @Composable get() = LocalDesignTokens.current

    val language: AppLanguage
        @Composable get() = LocalAppLanguage.current

    val strings: AppStrings
        @Composable get() = LocalAppStrings.current
}

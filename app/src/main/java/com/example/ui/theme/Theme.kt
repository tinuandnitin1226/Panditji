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
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class JyotishExtendedColors(
    val auspicious: Color,
    val auspiciousContainer: Color,
    val moderate: Color,
    val moderateContainer: Color,
    val caution: Color,
    val cautionContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val subtleOutline: Color,
    val goldAccent: Color,
    val goldSoftContainer: Color,
    val heroScrimStart: Color,
    val heroScrimEnd: Color,
    val heroTextPrimary: Color,
    val heroTextSecondary: Color,
    val heroGold: Color,
    val isDark: Boolean
)

private val DarkExtendedColors = JyotishExtendedColors(
    auspicious = JadeDark,
    auspiciousContainer = JadeContainerDark,
    moderate = AmberDark,
    moderateContainer = AmberContainerDark,
    caution = VermilionDark,
    cautionContainer = VermilionContainerDark,
    info = CelestialBlueDark,
    infoContainer = CelestialBlueContainerDark,
    subtleOutline = MidnightOutlineSubtle,
    goldAccent = ChampagneGold,
    goldSoftContainer = GoldContainerDark,
    heroScrimStart = HeroScrimStart,
    heroScrimEnd = HeroScrimEnd,
    heroTextPrimary = HeroTextPrimary,
    heroTextSecondary = HeroTextSecondary,
    heroGold = HeroAccentGold,
    isDark = true
)

private val LightExtendedColors = JyotishExtendedColors(
    auspicious = JadeLight,
    auspiciousContainer = JadeContainerLight,
    moderate = AmberLight,
    moderateContainer = AmberContainerLight,
    caution = VermilionLight,
    cautionContainer = VermilionContainerLight,
    info = CelestialBlueLight,
    infoContainer = CelestialBlueContainerLight,
    subtleOutline = IvoryOutlineSubtle,
    goldAccent = BrassGold,
    goldSoftContainer = BrassGoldContainer,
    heroScrimStart = HeroScrimStart,
    heroScrimEnd = HeroScrimEnd,
    heroTextPrimary = HeroTextPrimary,
    heroTextSecondary = HeroTextSecondary,
    heroGold = HeroAccentGold,
    isDark = false
)

val LocalJyotishColors = staticCompositionLocalOf { DarkExtendedColors }

private val DarkColorScheme = darkColorScheme(
    primary = ChampagneGold,
    onPrimary = OnGoldDark,
    primaryContainer = GoldContainerDark,
    onPrimaryContainer = ChampagneGoldBright,
    secondary = CelestialBlueDark,
    onSecondary = MidnightBg,
    secondaryContainer = CelestialBlueContainerDark,
    onSecondaryContainer = CelestialBlueDark,
    tertiary = JadeDark,
    onTertiary = MidnightBg,
    tertiaryContainer = JadeContainerDark,
    onTertiaryContainer = JadeDark,
    background = MidnightBg,
    onBackground = ParchmentInk,
    surface = MidnightSurface,
    onSurface = ParchmentInk,
    surfaceVariant = MidnightSurfaceVariant,
    onSurfaceVariant = ParchmentMuted,
    surfaceContainerLowest = MidnightBg,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightSurfaceVariant,
    surfaceContainerHigh = MidnightSurfaceHigh,
    surfaceContainerHighest = Color(0xFF2D3659),
    outline = MidnightOutline,
    outlineVariant = MidnightOutlineSubtle,
    error = VermilionDark,
    onError = MidnightBg,
    errorContainer = VermilionContainerDark,
    onErrorContainer = VermilionDark
)

private val LightColorScheme = lightColorScheme(
    primary = BrassGold,
    onPrimary = OnBrassLight,
    primaryContainer = BrassGoldContainer,
    onPrimaryContainer = IndigoInk,
    secondary = CelestialBlueLight,
    onSecondary = OnBrassLight,
    secondaryContainer = CelestialBlueContainerLight,
    onSecondaryContainer = CelestialBlueLight,
    tertiary = JadeLight,
    onTertiary = OnBrassLight,
    tertiaryContainer = JadeContainerLight,
    onTertiaryContainer = JadeLight,
    background = IvoryBg,
    onBackground = IndigoInk,
    surface = IvorySurface,
    onSurface = IndigoInk,
    surfaceVariant = IvorySurfaceVariant,
    onSurfaceVariant = IndigoMuted,
    surfaceContainerLowest = IvorySurface,
    surfaceContainerLow = Color(0xFFF6F0E4),
    surfaceContainer = IvorySurfaceVariant,
    surfaceContainerHigh = IvorySurfaceHigh,
    surfaceContainerHighest = Color(0xFFE0D2BA),
    outline = IvoryOutline,
    outlineVariant = IvoryOutlineSubtle,
    error = VermilionLight,
    onError = OnBrassLight,
    errorContainer = VermilionContainerLight,
    onErrorContainer = VermilionLight
)

val CareerJyotishShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CareerJyotishTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalJyotishColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = CareerJyotishTypography,
            shapes = CareerJyotishShapes,
            content = content
        )
    }
}

object JyotishTheme {
    val colors: JyotishExtendedColors
        @Composable get() = LocalJyotishColors.current
}

package com.example.ui.theme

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
data class RzExtendedColors(
    val metallicBorder: Color,
    val metallicSheen: Color,
    val verifiedGreen: Color,
    val cautionAmber: Color,
    val telemetryCyan: Color,
    val cardElevated: Color,
    val subtleText: Color
)

val LocalRzColors = staticCompositionLocalOf {
    RzExtendedColors(
        metallicBorder = MetallicBorder,
        metallicSheen = MetallicSheen,
        verifiedGreen = TacticalEmerald,
        cautionAmber = TacticalAmber,
        telemetryCyan = SteelCyan,
        cardElevated = GraphiteElevated,
        subtleText = TextSlate
    )
}

private val RzDarkColorScheme = darkColorScheme(
    primary = NeonCrimson,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainerDark,
    onPrimaryContainer = CrimsonOnContainerDark,
    secondary = SteelCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = GunmetalCard,
    onSecondaryContainer = TextTitanium,
    tertiary = TacticalAmber,
    onTertiary = ObsidianBg,
    background = ObsidianBg,
    onBackground = TextTitanium,
    surface = CharcoalSurface,
    onSurface = TextTitanium,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = TextSlate,
    outline = MetallicBorder,
    outlineVariant = GunmetalCard,
    error = CrimsonSoft,
    onError = ObsidianBg
)

private val RzLightColorScheme = lightColorScheme(
    primary = CrimsonPrimaryLight,
    onPrimary = Color.White,
    primaryContainer = CrimsonContainerLight,
    onPrimaryContainer = CrimsonPrimaryLight,
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = LightElevatedSurface,
    onSecondaryContainer = TextInk,
    tertiary = Color(0xFFD97706),
    onTertiary = Color.White,
    background = LightStudioBg,
    onBackground = TextInk,
    surface = LightCardSurface,
    onSurface = TextInk,
    surfaceVariant = LightElevatedSurface,
    onSurfaceVariant = TextInkSecondary,
    outline = LightBorder,
    outlineVariant = LightElevatedSurface,
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val RzShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun RzSensiTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) RzDarkColorScheme else RzLightColorScheme
    val extendedColors = if (darkTheme) {
        RzExtendedColors(
            metallicBorder = MetallicBorder,
            metallicSheen = MetallicSheen,
            verifiedGreen = TacticalEmerald,
            cautionAmber = TacticalAmber,
            telemetryCyan = SteelCyan,
            cardElevated = GraphiteElevated,
            subtleText = TextSlate
        )
    } else {
        RzExtendedColors(
            metallicBorder = LightBorder,
            metallicSheen = Color(0xFF94A3B8),
            verifiedGreen = Color(0xFF16A34A),
            cautionAmber = Color(0xFFD97706),
            telemetryCyan = Color(0xFF0284C7),
            cardElevated = LightElevatedSurface,
            subtleText = TextInkSecondary
        )
    }

    CompositionLocalProvider(LocalRzColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = RzTypography,
            shapes = RzShapes,
            content = content
        )
    }
}

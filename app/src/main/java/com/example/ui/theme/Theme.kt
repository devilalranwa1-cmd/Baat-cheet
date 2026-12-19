package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorShiftHighest = androidx.compose.ui.graphics.Color(0xFF332647)

private val BaatCheetColorScheme = darkColorScheme(
    primary = RoseCoral,
    onPrimary = PureWhite,
    primaryContainer = RoseCoralSoft,
    onPrimaryContainer = SoftMistText,
    secondary = ElectricViolet,
    onSecondary = PureWhite,
    secondaryContainer = ElectricVioletSoft,
    onSecondaryContainer = SoftMistText,
    tertiary = SunsetGold,
    onTertiary = DarkInk,
    tertiaryContainer = SunsetGoldContainer,
    onTertiaryContainer = SunsetGoldBright,
    background = DeepPlumCanvas,
    onBackground = SoftMistText,
    surface = DeepPlumCanvas,
    onSurface = SoftMistText,
    surfaceVariant = ElevatedPlumCard,
    onSurfaceVariant = MutedLavenderText,
    surfaceContainerLowest = DeepPlumCanvas,
    surfaceContainerLow = ElevatedPlumCard,
    surfaceContainer = ElevatedPlumCard,
    surfaceContainerHigh = ElevatedPlumHigh,
    surfaceContainerHighest = ColorShiftHighest,
    outline = SubtlePlumOutline,
    outlineVariant = SubtlePlumOutline,
    error = DangerRed,
    onError = PureWhite,
    errorContainer = DangerRedSoft,
    onErrorContainer = SoftMistText
)

val BaatCheetShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun BaatCheetTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BaatCheetColorScheme,
        typography = BaatCheetTypography,
        shapes = BaatCheetShapes,
        content = content
    )
}

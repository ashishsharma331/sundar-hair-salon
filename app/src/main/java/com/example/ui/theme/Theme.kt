package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SundarLightColorScheme = lightColorScheme(
    primary = ObsidianBlack,
    onPrimary = LightGold,
    primaryContainer = WarmGold,
    onPrimaryContainer = ObsidianBlack,
    secondary = DeepGold,
    onSecondary = PureWhite,
    secondaryContainer = WarmSand,
    onSecondaryContainer = ObsidianBlack,
    tertiary = WhatsAppGreen,
    onTertiary = ObsidianBlack,
    background = CrispCream,
    onBackground = ObsidianBlack,
    surface = PureWhite,
    onSurface = ObsidianBlack,
    surfaceVariant = WarmSand,
    onSurfaceVariant = MutedGray,
    outline = SoftBorder,
    error = CrimsonError,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonError,
)

private val SundarDarkColorScheme = darkColorScheme(
    primary = WarmGold,
    onPrimary = ObsidianBlack,
    primaryContainer = CharcoalSurface,
    onPrimaryContainer = LightGold,
    secondary = LightGold,
    onSecondary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = CrispCream,
    surface = CharcoalSurface,
    onSurface = CrispCream,
    surfaceVariant = ElevatedDark,
    onSurfaceVariant = LightGold,
    outline = DarkBorder,
    error = CrimsonError,
    onError = PureWhite,
)

val SundarShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun SundarSalonTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) SundarDarkColorScheme else SundarLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = SundarTypography,
        shapes = SundarShapes,
        content = content,
    )
}

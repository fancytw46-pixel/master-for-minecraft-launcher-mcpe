package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CraftMasterDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmeraldDark,
    primaryContainer = EmeraldContainer,
    onPrimaryContainer = EmeraldBright,
    secondary = DiamondCyan,
    onSecondary = OnEmeraldDark,
    secondaryContainer = DiamondContainer,
    onSecondaryContainer = DiamondCyan,
    tertiary = EnchantAmber,
    onTertiary = OnEmeraldDark,
    tertiaryContainer = EnchantContainer,
    onTertiaryContainer = EnchantAmber,
    error = RedstoneCrimson,
    onError = TextPrimary,
    errorContainer = RedstoneContainer,
    onErrorContainer = RedstoneCrimson,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianSurface,
    surfaceContainer = ObsidianSurfaceElevated,
    surfaceContainerHigh = ObsidianSurfaceHigh,
    surfaceContainerHighest = ObsidianOutline,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutlineSubtle,
)

private val CraftMasterShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun CraftMasterTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = CraftMasterDarkColorScheme,
        typography = Typography,
        shapes = CraftMasterShapes,
        content = content,
    )
}

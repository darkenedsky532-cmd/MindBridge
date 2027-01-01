package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val MindBridgeLightColorScheme = lightColorScheme(
    primary = SkyPrimary,
    onPrimary = PureWhite,
    primaryContainer = SkyContainer,
    onPrimaryContainer = OnSkyContainer,
    secondary = MintSecondary,
    onSecondary = PureWhite,
    secondaryContainer = MintContainer,
    onSecondaryContainer = OnMintContainer,
    tertiary = CalmTealTertiary,
    onTertiary = PureWhite,
    tertiaryContainer = CalmTealContainer,
    onTertiaryContainer = OnCalmTealContainer,
    background = SoftCloudBg,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftMistSurface,
    onSurfaceVariant = InkSecondary,
    outline = CardOutline,
    outlineVariant = SoftSurfaceVariant,
    error = SoftCoral,
    onError = PureWhite,
    errorContainer = SoftCoralContainer,
    onErrorContainer = InkPrimary
)

private val MindBridgeDarkColorScheme = darkColorScheme(
    primary = SkyPrimaryLight,
    onPrimary = DarkBg,
    primaryContainer = SkyPrimaryDark,
    onPrimaryContainer = SkyContainer,
    secondary = MintContainer,
    onSecondary = OnMintContainer,
    secondaryContainer = OnMintContainer,
    onSecondaryContainer = MintContainer,
    tertiary = CalmTealContainer,
    onTertiary = OnCalmTealContainer,
    background = DarkBg,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkInkSecondary,
    outline = DarkOutline,
    outlineVariant = DarkSurfaceVariant,
    error = SoftCoralContainer,
    onError = InkPrimary,
    errorContainer = SoftCoral,
    onErrorContainer = PureWhite
)

val MindBridgeShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun MindBridgeTheme(
    darkTheme: Boolean = false, // Calm light theme by default for a bright, welcoming feel
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme && isSystemInDarkTheme()) {
        MindBridgeDarkColorScheme
    } else {
        MindBridgeLightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = MindBridgeTypography,
        shapes = MindBridgeShapes,
        content = content
    )
}

package com.dailyshare.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

// Every surface/container role is set explicitly so Material 3 components
// (Card, NavigationBar, TextField, Dialog...) never fall back to the default purple tints.
private val LightColors = lightColorScheme(
    primary = ActionBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0F1FE),
    onPrimaryContainer = Color(0xFF00376B),
    secondary = LightInk,
    onSecondary = Color.White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightInk,
    tertiary = StoryPink,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFCE4EF),
    onTertiaryContainer = Color(0xFF5C0F33),
    background = LightBackground,
    onBackground = LightInk,
    surface = LightBackground,
    onSurface = LightInk,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightSecondaryText,
    surfaceTint = Color.Transparent,
    surfaceBright = LightBackground,
    surfaceDim = LightSurfaceVariant,
    surfaceContainerLowest = LightBackground,
    surfaceContainerLow = LightSurfaceSubtle,
    surfaceContainer = LightSurfaceSubtle,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = LightSurfaceVariant,
    inverseSurface = Color(0xFF262626),
    inverseOnSurface = Color.White,
    inversePrimary = ActionBlueDark,
    outline = LightOutline,
    outlineVariant = Color(0xFFEFEFEF),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFFDE7E9),
    onErrorContainer = Color(0xFF5F0A12),
    scrim = Color.Black
)

private val DarkColors = darkColorScheme(
    primary = ActionBlueDark,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF0B3A5C),
    onPrimaryContainer = Color(0xFFCFE8FD),
    secondary = DarkInk,
    onSecondary = Color.Black,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkInk,
    tertiary = StoryPink,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFF4A1530),
    onTertiaryContainer = Color(0xFFFCE4EF),
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkBackground,
    onSurface = DarkInk,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkSecondaryText,
    surfaceTint = Color.Transparent,
    surfaceBright = DarkSurfaceVariant,
    surfaceDim = DarkBackground,
    surfaceContainerLowest = DarkBackground,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceVariant,
    inverseSurface = DarkInk,
    inverseOnSurface = Color.Black,
    inversePrimary = ActionBlue,
    outline = DarkOutline,
    outlineVariant = Color(0xFF262626),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFF5F0A12),
    onErrorContainer = Color(0xFFFDE7E9),
    scrim = Color.Black
)

private val DailyShareShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(12.dp),
    large = RoundedCornerShape(16.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun DailyShareTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = DailyShareTypography,
        shapes = DailyShareShapes,
        content = content
    )
}

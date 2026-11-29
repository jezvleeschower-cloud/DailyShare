package com.dailyshare.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DailyShareColorScheme = lightColorScheme(
    primary = EspressoPrimary,
    onPrimary = EspressoOnPrimary,
    secondary = TaupeSecondary,
    onSecondary = EspressoOnPrimary,
    background = CreamBackground,
    onBackground = InkText,
    surface = WarmSurface,
    onSurface = InkText,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = TaupeSecondary,
    outline = OutlineWarm,
    error = AccentRed
)

@Composable
fun DailyShareTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DailyShareColorScheme,
        typography = DailyShareTypography,
        content = content
    )
}

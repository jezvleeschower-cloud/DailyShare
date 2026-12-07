package com.dailyshare.app.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// Brand action (Instagram-like blue)
val ActionBlue = Color(0xFF0095F6)
val ActionBlueDark = Color(0xFF0A84E8)
val ErrorRed = Color(0xFFED4956)

// Light neutrals
val LightBackground = Color(0xFFFFFFFF)
val LightSurfaceVariant = Color(0xFFEFEFEF)
val LightSurfaceSubtle = Color(0xFFFAFAFA)
val LightInk = Color(0xFF000000)
val LightSecondaryText = Color(0xFF737373)
val LightOutline = Color(0xFFDBDBDB)

// Dark neutrals
val DarkBackground = Color(0xFF000000)
val DarkSurface = Color(0xFF121212)
val DarkSurfaceVariant = Color(0xFF262626)
val DarkInk = Color(0xFFF5F5F5)
val DarkSecondaryText = Color(0xFFA8A8A8)
val DarkOutline = Color(0xFF363636)

// Story ring gradient colors (yellow → orange → pink → purple → blue)
val StoryYellow = Color(0xFFFEDA75)
val StoryOrange = Color(0xFFFA7E1E)
val StoryPink = Color(0xFFD62976)
val StoryPurple = Color(0xFF962FBF)
val StoryBlue = Color(0xFF4F5BD5)

val StoryGradient: Brush = Brush.linearGradient(
    colors = listOf(StoryYellow, StoryOrange, StoryPink, StoryPurple, StoryBlue)
)

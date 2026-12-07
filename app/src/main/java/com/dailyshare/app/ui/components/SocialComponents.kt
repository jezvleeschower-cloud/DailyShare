package com.dailyshare.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.dailyshare.app.ui.theme.LogoTextStyle
import com.dailyshare.app.ui.theme.StoryGradient
import com.dailyshare.app.ui.theme.StoryOrange
import com.dailyshare.app.ui.theme.StoryPink
import com.dailyshare.app.ui.theme.StoryPurple

/** Initials ("Elena Rivera" → "ER") used inside avatars when there is no photo. */
fun initialsOf(name: String): String =
    name.trim()
        .split(Regex("\\s+"))
        .filter { it.isNotEmpty() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "?" }

private val avatarPalette = listOf(StoryPink, StoryPurple, StoryOrange, Color(0xFF4F5BD5), Color(0xFF2E9E6A))

/**
 * Circular avatar with the user's initials. With [showRing] it gets the
 * Instagram "story" gradient ring; [ringActive] = false shows a grey ring instead.
 */
@Composable
fun UserAvatar(
    name: String,
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    showRing: Boolean = false,
    ringActive: Boolean = true
) {
    val background = avatarPalette[(name.hashCode() and Int.MAX_VALUE) % avatarPalette.size]
    val content = @Composable {
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(background, background.copy(alpha = 0.75f)))),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initialsOf(name),
                color = Color.White,
                style = TextStyle(fontWeight = FontWeight.Bold, fontSize = (size.value * 0.38f).sp)
            )
        }
    }
    if (!showRing) {
        Box(modifier = modifier) { content() }
        return
    }
    val ringBrush = if (ringActive) StoryGradient else Brush.linearGradient(
        listOf(MaterialTheme.colorScheme.outline, MaterialTheme.colorScheme.outline)
    )
    Box(
        modifier = modifier
            .border(width = 2.dp, brush = ringBrush, shape = CircleShape)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) { content() }
}

/** "DailyShare" wordmark used in the main top bar and auth screens. */
@Composable
fun DailyShareLogo(modifier: Modifier = Modifier, fontSizeScale: Float = 1f) {
    Text(
        text = "DailyShare",
        style = LogoTextStyle.copy(
            fontSize = LogoTextStyle.fontSize * fontSizeScale,
            lineHeight = LogoTextStyle.lineHeight * fontSizeScale
        ),
        color = MaterialTheme.colorScheme.onBackground,
        modifier = modifier
    )
}

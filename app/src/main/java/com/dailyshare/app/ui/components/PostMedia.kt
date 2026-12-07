package com.dailyshare.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dailyshare.app.ui.theme.StoryPink
import com.dailyshare.app.ui.theme.StoryPurple

/** Square, swipeable Instagram-style photo carousel with "1/3" counter and dot indicators. */
@Composable
fun PhotoCarousel(urls: List<String>, contentDescription: String?, modifier: Modifier = Modifier) {
    if (urls.isEmpty()) return
    val pagerState = rememberPagerState(pageCount = { urls.size })
    Column(modifier = modifier) {
        Box(modifier = Modifier.fillMaxWidth()) {
            HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                AsyncImage(
                    model = urls[page],
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                )
            }
            if (urls.size > 1) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1}/${urls.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }
            }
        }
        if (urls.size > 1) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(urls.size) { index ->
                    Box(
                        modifier = Modifier
                            .padding(horizontal = 2.dp)
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(
                                if (index == pagerState.currentPage) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.outline
                            )
                    )
                }
            }
        }
    }
}

private val waveform = listOf(8, 14, 22, 12, 28, 18, 34, 20, 26, 14, 30, 22, 16, 26, 12, 20, 28, 16, 10, 18, 24, 12, 8, 14)

/**
 * Voice-note bar. [fullBleed] draws the big gradient card used when the post has no photos;
 * otherwise a compact strip that sits under the photo carousel.
 */
@Composable
fun AudioStrip(
    durationSeconds: Int,
    modifier: Modifier = Modifier,
    fullBleed: Boolean = false,
    isPlaying: Boolean = false,
    onPlayClick: (() -> Unit)? = null
) {
    val content = @Composable { tint: Color, barColor: Color, iconBg: Color, iconTint: Color ->
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = { onPlayClick?.invoke() },
                enabled = onPlayClick != null,
                shape = CircleShape,
                color = iconBg,
                modifier = Modifier.size(if (fullBleed) 52.dp else 40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Detener" else "Escuchar nota de voz",
                        tint = iconTint,
                        modifier = Modifier.size(if (fullBleed) 30.dp else 24.dp)
                    )
                }
            }
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                waveform.forEach { h ->
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height((if (fullBleed) h else h * 2 / 3).dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(barColor)
                    )
                }
            }
            Text(
                text = durationSeconds.formatDuration(),
                style = MaterialTheme.typography.labelLarge,
                color = tint
            )
        }
    }

    if (fullBleed) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(Brush.linearGradient(listOf(StoryPurple, StoryPink)))
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center
        ) {
            content(Color.White, Color.White.copy(alpha = 0.9f), Color.White, StoryPurple)
        }
    } else {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = MaterialTheme.colorScheme.surfaceVariant,
            modifier = modifier.fillMaxWidth()
        ) {
            Box(modifier = Modifier.padding(10.dp)) {
                content(
                    MaterialTheme.colorScheme.onSurfaceVariant,
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.primary,
                    MaterialTheme.colorScheme.onPrimary
                )
            }
        }
    }
}

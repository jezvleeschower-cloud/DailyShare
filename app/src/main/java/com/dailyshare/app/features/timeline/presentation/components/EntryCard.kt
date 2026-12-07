package com.dailyshare.app.features.timeline.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Alarm
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel
import com.dailyshare.app.ui.components.AudioStrip
import com.dailyshare.app.ui.components.PhotoCarousel
import com.dailyshare.app.ui.components.UserAvatar
import com.dailyshare.app.ui.components.formatEntryHour
import com.dailyshare.app.ui.components.formatEntryRelative

/** All photo URLs of an entry, falling back to the legacy single `mediaUrl`. */
fun TimelineEntry.photoUrls(): List<String> =
    mediaItems
        .filter { it.mediaType == "photo" }
        .mapNotNull { it.url?.takeIf(String::isNotBlank) }
        .ifEmpty {
            if (type == EntryType.PHOTO && !mediaUrl.isNullOrBlank()) listOf(mediaUrl) else emptyList()
        }

/** Instagram-style feed post: header, full-bleed media, caption and timestamp. */
@Composable
fun EntryCard(
    entry: TimelineEntry,
    authorName: String,
    onClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(bottom = 14.dp)
    ) {
        PostHeader(entry = entry, authorName = authorName)
        when (entry.type) {
            EntryType.REMINDER -> ReminderMedia(entry)
            else -> PostMedia(entry)
        }
        PostCaption(entry = entry, authorName = authorName)
    }
}

@Composable
private fun PostHeader(entry: TimelineEntry, authorName: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserAvatar(name = authorName, size = 32.dp, showRing = true)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = authorName,
                style = MaterialTheme.typography.titleSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val subtitle = entry.locationName?.takeIf { it.isNotBlank() }
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        VisibilityBadge(entry.visibility)
    }
}

@Composable
private fun VisibilityBadge(visibility: VisibilityLevel) {
    val shared = visibility == VisibilityLevel.FAMILY_SHARED
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = if (shared) Icons.Outlined.People else Icons.Outlined.Lock,
            contentDescription = null,
            modifier = Modifier.size(14.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = if (shared) "Familia" else "Solo yo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/** Duration of the entry's voice note, if any. */
fun TimelineEntry.audioDurationSeconds(): Int? =
    mediaItems.firstOrNull { it.mediaType == "audio" }?.durationSeconds ?: durationSeconds

fun TimelineEntry.hasAudio(): Boolean =
    type == EntryType.AUDIO || mediaItems.any { it.mediaType == "audio" }

/**
 * Photos (any entry type) as an Instagram carousel; a voice note is shown under the photos,
 * or as the big gradient card when the post has no photos.
 */
@Composable
private fun PostMedia(entry: TimelineEntry) {
    val urls = entry.photoUrls()
    val hasAudio = entry.hasAudio()
    when {
        urls.isNotEmpty() -> {
            PhotoCarousel(urls = urls, contentDescription = entry.title)
            if (hasAudio) {
                AudioStrip(
                    durationSeconds = entry.audioDurationSeconds() ?: 0,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }
        }
        hasAudio -> AudioStrip(durationSeconds = entry.audioDurationSeconds() ?: 0, fullBleed = true)
        entry.type == EntryType.PHOTO -> Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.PhotoCamera,
                contentDescription = entry.title,
                modifier = Modifier.size(48.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ReminderMedia(entry: TimelineEntry) {
    val enabled = entry.isReminderEnabled ?: true
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(40.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Alarm,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Recordatorio · ${formatEntryHour(entry.occurredAt)}", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (enabled) "Activo" else "Desactivado",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun PostCaption(entry: TimelineEntry, authorName: String) {
    Column(modifier = Modifier.padding(horizontal = 12.dp)) {
        Spacer(modifier = Modifier.height(10.dp))
        val caption = buildAnnotatedString {
            withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(authorName) }
            append("  ")
            withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(entry.title) }
            if (!entry.content.isNullOrBlank()) {
                append(" — ")
                append(entry.content)
            }
        }
        Text(
            text = caption,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (!entry.locationName.isNullOrBlank()) {
                Icon(
                    imageVector = Icons.Outlined.Place,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (entry.type == EntryType.TEXT) {
                Icon(
                    imageVector = Icons.Outlined.ChatBubbleOutline,
                    contentDescription = null,
                    modifier = Modifier.size(12.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = formatEntryRelative(entry.occurredAt).uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

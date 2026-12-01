package com.dailyshare.app.features.calendar.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import com.dailyshare.app.features.calendar.domain.entities.CalendarDay
import com.dailyshare.app.features.calendar.domain.entities.DaySummary
import com.dailyshare.app.features.calendar.presentation.viewmodels.CalendarViewModel
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DAY_LABELS = listOf("Do", "Lu", "Ma", "Mi", "Ju", "Vi", "Sá")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalendarScreen(
    onEntryClick: (String) -> Unit = {},
    viewModel: CalendarViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp, vertical = 16.dp)) {
        // Month navigation header
        MonthHeader(
            year = state.year,
            month = state.month,
            onPrev = { viewModel.navigateMonth(-1) },
            onNext = { viewModel.navigateMonth(1) }
        )
        Spacer(modifier = Modifier.height(12.dp))

        // Day-of-week labels
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
            DAY_LABELS.forEach { label ->
                Text(
                    text = label,
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        // Calendar grid
        if (state.isLoadingMonth) {
            Box(modifier = Modifier.fillMaxWidth().height(220.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            CalendarGrid(
                year = state.year,
                month = state.month,
                selectedDate = state.selectedDate,
                activityDays = state.activityDays,
                onDayClick = { viewModel.selectDay(it) }
            )
        }

        state.errorMessage?.let { err ->
            Spacer(modifier = Modifier.height(8.dp))
            Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
        }
    }

    // Bottom sheet for day summary
    if (state.isBottomSheetVisible) {
        ModalBottomSheet(
            onDismissRequest = viewModel::dismissBottomSheet,
            sheetState = sheetState
        ) {
            DaySummarySheet(
                date = state.selectedDate,
                summary = state.daySummary,
                isLoading = state.isLoadingDay,
                onEntryClick = { entryId ->
                    viewModel.dismissBottomSheet()
                    onEntryClick(entryId)
                }
            )
        }
    }
}

@Composable
private fun MonthHeader(year: Int, month: Int, onPrev: () -> Unit, onNext: () -> Unit) {
    val label = YearMonth.of(year, month)
        .format(DateTimeFormatter.ofPattern("MMMM yyyy", Locale.getDefault()))
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        IconButton(onClick = onPrev) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous month")
        }
        Text(text = label, style = MaterialTheme.typography.headlineSmall)
        IconButton(onClick = onNext) {
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next month")
        }
    }
}

@Composable
private fun CalendarGrid(
    year: Int,
    month: Int,
    selectedDate: String,
    activityDays: List<CalendarDay>,
    onDayClick: (String) -> Unit
) {
    val yearMonth = YearMonth.of(year, month)
    val firstDay = yearMonth.atDay(1)
    // Sunday=0 offset for the grid
    val startOffset = firstDay.dayOfWeek.value % 7
    val daysInMonth = yearMonth.lengthOfMonth()
    val activityMap = activityDays.associateBy { it.date }
    val today = LocalDate.now().toString()

    val cells = buildList {
        repeat(startOffset) { add(null) }
        (1..daysInMonth).forEach { day ->
            val date = "%04d-%02d-%02d".format(year, month, day)
            add(date)
        }
        // fill to complete last row
        while (size % 7 != 0) add(null)
    }

    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        cells.chunked(7).forEach { week ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                week.forEach { date ->
                    CalendarDayCell(
                        date = date,
                        isSelected = date == selectedDate,
                        isToday = date == today,
                        activity = date?.let { activityMap[it] },
                        onClick = { if (date != null) onDayClick(date) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CalendarDayCell(
    date: String?,
    isSelected: Boolean,
    isToday: Boolean,
    activity: CalendarDay?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val day = date?.substringAfterLast("-")?.trimStart('0') ?: ""
    val bgColor = when {
        isSelected -> MaterialTheme.colorScheme.primary
        isToday    -> MaterialTheme.colorScheme.primaryContainer
        else       -> MaterialTheme.colorScheme.background
    }
    val textColor = when {
        isSelected -> MaterialTheme.colorScheme.onPrimary
        isToday    -> MaterialTheme.colorScheme.onPrimaryContainer
        else       -> MaterialTheme.colorScheme.onBackground
    }

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .padding(2.dp)
            .clip(CircleShape)
            .background(bgColor)
            .clickable(enabled = date != null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (day.isNotEmpty()) {
                Text(
                    text = day,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (isSelected || isToday) FontWeight.Bold else FontWeight.Normal,
                    color = textColor
                )
                // Activity dots
                if (activity != null && activity.hasActivity) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        if (activity.hasPhoto)    ActivityDot(isSelected)
                        if (activity.hasAudio)    ActivityDot(isSelected)
                        if (activity.hasReminder) ActivityDot(isSelected)
                    }
                }
            }
        }
    }
}

@Composable
private fun ActivityDot(isOnSelected: Boolean) {
    Box(
        modifier = Modifier
            .size(4.dp)
            .clip(CircleShape)
            .background(
                if (isOnSelected) MaterialTheme.colorScheme.onPrimary
                else MaterialTheme.colorScheme.primary
            )
    )
}

@Composable
private fun DaySummarySheet(
    date: String,
    summary: DaySummary?,
    isLoading: Boolean,
    onEntryClick: (String) -> Unit
) {
    val formatted = runCatching {
        LocalDate.parse(date).format(
            DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())
        )
    }.getOrElse { date }

    Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
        Text(text = formatted, style = MaterialTheme.typography.titleLarge)

        if (isLoading) {
            Spacer(modifier = Modifier.height(24.dp))
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            Spacer(modifier = Modifier.height(24.dp))
            return@Column
        }

        if (summary == null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text("No hay actividad registrada para este día.", style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(24.dp))
            return@Column
        }

        // Count chips
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = buildString {
                if (summary.photosCount > 0) append("${summary.photosCount} foto${if (summary.photosCount > 1) "s" else ""}  ")
                if (summary.audioCount > 0) append("${summary.audioCount} audio  ")
                if (summary.notificationsCount > 0) append("${summary.notificationsCount} recordatorio${if (summary.notificationsCount > 1) "s" else ""}")
            }.trim().ifEmpty { "Sin entradas" },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // Photos
        if (summary.photos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            SummarySection(icon = { Icon(Icons.Default.PhotoCamera, contentDescription = null, modifier = Modifier.size(16.dp)) }, title = "Fotos")
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(summary.photos, key = { it.id }) { photo ->
                    AsyncImage(
                        model = photo.thumbnailUrl,
                        contentDescription = "Foto del día",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(72.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onEntryClick(photo.entryId) }
                    )
                }
            }
        }

        // Voice memos
        if (summary.voiceMemos.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            SummarySection(icon = { Icon(Icons.Default.GraphicEq, contentDescription = null, modifier = Modifier.size(16.dp)) }, title = "Notas de voz")
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            LazyColumn(modifier = Modifier.height((summary.voiceMemos.size * 36).coerceAtMost(144).dp)) {
                items(summary.voiceMemos) { memo ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onEntryClick(memo.entryId) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(memo.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        Spacer(modifier = Modifier.width(8.dp))
                        val min = memo.durationSeconds / 60
                        val sec = memo.durationSeconds % 60
                        Text("%02d:%02d".format(min, sec), style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }

        // Notifications
        if (summary.scheduledNotifications.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            SummarySection(icon = { Icon(Icons.Default.Notifications, contentDescription = null, modifier = Modifier.size(16.dp)) }, title = "Recordatorios")
            HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
            summary.scheduledNotifications.forEach { notif ->
                Row(modifier = Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(notif.title, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(notif.notifyTime.substring(0, 5), style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun SummarySection(icon: @Composable () -> Unit, title: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        icon()
        Text(text = title, style = MaterialTheme.typography.titleSmall)
    }
}

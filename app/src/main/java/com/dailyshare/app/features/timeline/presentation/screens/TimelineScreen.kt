package com.dailyshare.app.features.timeline.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.presentation.components.EntryCard
import com.dailyshare.app.features.timeline.presentation.viewmodels.TimelineViewModel
import com.dailyshare.app.ui.components.DailyShareLogo
import com.dailyshare.app.ui.components.UserAvatar
import com.dailyshare.app.ui.theme.StoryGradient
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val spanish = Locale("es", "MX")
private const val PAST_DAYS = 30L
private const val FUTURE_DAYS = 7L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TimelineScreen(
    onAddEntry: () -> Unit,
    onEntryClick: (String) -> Unit = {},
    onLoggedOut: () -> Unit = {},
    viewModel: TimelineViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        var firstResume = true
        val observer = LifecycleEventObserver { _, event ->
            // The ViewModel already loads on init; reload only when coming back
            // (e.g. after creating or deleting a post).
            if (event == Lifecycle.Event.ON_RESUME) {
                if (firstResume) firstResume = false else viewModel.loadEntries()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    if (showLogoutDialog) {
        LogoutDialog(
            onConfirm = {
                showLogoutDialog = false
                viewModel.logout(onComplete = onLoggedOut)
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        FeedTopBar(onAddEntry = onAddEntry, onLogoutClick = { showLogoutDialog = true })

        PullToRefreshBox(
            isRefreshing = state.isLoading && state.entries.isNotEmpty(),
            onRefresh = viewModel::loadEntries,
            modifier = Modifier.fillMaxSize()
        ) {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                item(key = "stories") {
                    DayStoriesRow(
                        userName = state.userName,
                        selectedDate = state.selectedDate,
                        onSelectDate = viewModel::selectDate,
                        onAddEntry = onAddEntry
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    DaySummary(selectedDate = state.selectedDate, count = state.entries.size)
                }

                if (state.errorMessage != null) {
                    item(key = "error") {
                        ErrorBanner(message = state.errorMessage.orEmpty(), onRetry = viewModel::loadEntries)
                    }
                }

                when {
                    state.isLoading && state.entries.isEmpty() -> item(key = "loading") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(48.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                    }

                    state.entries.isEmpty() && state.errorMessage == null -> item(key = "empty") {
                        EmptyFeed(onAddEntry = onAddEntry)
                    }

                    else -> items(state.entries, key = { it.id }) { entry: TimelineEntry ->
                        EntryCard(
                            entry = entry,
                            authorName = state.userName,
                            onClick = { onEntryClick(entry.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FeedTopBar(onAddEntry: () -> Unit, onLogoutClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 4.dp, top = 6.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        DailyShareLogo(modifier = Modifier.weight(1f))
        IconButton(onClick = onAddEntry) {
            Icon(Icons.Outlined.AddBox, contentDescription = "Nueva publicación", modifier = Modifier.size(26.dp))
        }
        IconButton(onClick = onLogoutClick) {
            Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = "Cerrar sesión", modifier = Modifier.size(24.dp))
        }
    }
}

/** Instagram "stories" tray: your avatar to post, then one bubble per day. */
@Composable
private fun DayStoriesRow(
    userName: String,
    selectedDate: String,
    onSelectDate: (String) -> Unit,
    onAddEntry: () -> Unit
) {
    val today = remember { LocalDate.now() }
    val selected = remember(selectedDate) {
        runCatching { LocalDate.parse(selectedDate) }.getOrDefault(today)
    }
    val days = remember(today) {
        (-PAST_DAYS..FUTURE_DAYS).map { today.plusDays(it) }
    }
    val listState = rememberLazyListState()

    // Keep the selected day visible (index + 1 because of the "Tu día" bubble).
    LaunchedEffect(selected) {
        val index = days.indexOf(selected)
        if (index >= 0) listState.animateScrollToItem((index + 1 - 2).coerceAtLeast(0))
    }

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "me") {
            StoryBubble(label = "Tu día", onClick = onAddEntry) {
                Box {
                    UserAvatar(name = userName, size = 62.dp, showRing = true, ringActive = false)
                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .border(2.dp, MaterialTheme.colorScheme.background, CircleShape)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Nueva publicación",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(3.dp)
                        )
                    }
                }
            }
        }
        items(days, key = { it.toString() }) { day ->
            DayBubble(
                day = day,
                isSelected = day == selected,
                isToday = day == today,
                onClick = { onSelectDate(day.toString()) }
            )
        }
    }
}

@Composable
private fun StoryBubble(label: String, onClick: () -> Unit, avatar: @Composable () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(76.dp)
            .clickable(onClick = onClick)
    ) {
        avatar()
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = label, style = MaterialTheme.typography.labelMedium, maxLines = 1)
    }
}

@Composable
private fun DayBubble(day: LocalDate, isSelected: Boolean, isToday: Boolean, onClick: () -> Unit) {
    val weekday = day.format(DateTimeFormatter.ofPattern("EEE", spanish))
        .removeSuffix(".")
        .replaceFirstChar { it.uppercase() }
    StoryBubble(label = if (isToday) "Hoy" else weekday, onClick = onClick) {
        Box(
            modifier = Modifier
                .size(72.dp)
                .then(
                    if (isSelected) Modifier.border(2.5.dp, StoryGradient, CircleShape)
                    else Modifier.border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                )
                .padding(5.dp)
                .background(
                    if (isSelected) MaterialTheme.colorScheme.onBackground
                    else MaterialTheme.colorScheme.surfaceVariant,
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = day.dayOfMonth.toString(),
                    style = MaterialTheme.typography.titleLarge,
                    color = if (isSelected) MaterialTheme.colorScheme.background
                    else MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = day.format(DateTimeFormatter.ofPattern("MMM", spanish)).removeSuffix(".").lowercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (isSelected) MaterialTheme.colorScheme.background.copy(alpha = 0.8f)
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun DaySummary(selectedDate: String, count: Int) {
    val date = runCatching { LocalDate.parse(selectedDate) }.getOrDefault(LocalDate.now())
    val label = date.format(DateTimeFormatter.ofPattern("EEEE d 'de' MMMM", spanish))
        .replaceFirstChar { it.uppercase() }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
        Text(
            text = if (count == 1) "1 publicación" else "$count publicaciones",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun ErrorBanner(message: String, onRetry: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.errorContainer,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(start = 14.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onRetry) { Text("Reintentar") }
        }
    }
}

@Composable
private fun EmptyFeed(onAddEntry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 32.dp, vertical = 48.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(88.dp)
                .border(2.dp, MaterialTheme.colorScheme.onBackground, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Outlined.PhotoCamera, contentDescription = null, modifier = Modifier.size(40.dp))
        }
        Spacer(modifier = Modifier.height(18.dp))
        Text("Aún no hay publicaciones", style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = "Comparte una foto, una nota de voz o un recordatorio de este día.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(18.dp))
        Button(onClick = onAddEntry, shape = MaterialTheme.shapes.small) {
            Text("Crear publicación", fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun LogoutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("¿Cerrar sesión?") },
        text = { Text("Se cerrará tu sesión actual en este dispositivo.") },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text("Cerrar sesión", color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}

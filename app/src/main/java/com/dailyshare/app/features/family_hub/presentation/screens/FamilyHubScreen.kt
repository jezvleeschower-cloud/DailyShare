package com.dailyshare.app.features.family_hub.presentation.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_hub.domain.entities.HubEntry
import com.dailyshare.app.features.family_hub.domain.entities.HubEntryType
import com.dailyshare.app.features.family_hub.domain.entities.HubTask
import com.dailyshare.app.features.family_hub.presentation.viewmodels.FamilyHubUiState
import com.dailyshare.app.features.family_hub.presentation.viewmodels.FamilyHubViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.dailyshare.app.ui.components.formatEntryRelative
import com.dailyshare.app.ui.components.UserAvatar
import com.dailyshare.app.ui.components.PhotoCarousel
import com.dailyshare.app.ui.components.AudioStrip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.Lifecycle
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.DisposableEffect
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.material.icons.outlined.AddBox
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.runtime.saveable.rememberSaveable

@Composable
fun FamilyHubScreen(
    onAddEntry: () -> Unit = {},
    onAddTask: () -> Unit = {},
    onOpenFamilyGroup: () -> Unit = {},
    onEntryClick: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    viewModel: FamilyHubViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showCreateMenu by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    // Reload when coming back from the editor so new family posts/tasks appear right away.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        var firstResume = true
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                if (firstResume) firstResume = false else viewModel.refresh()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            if (state is FamilyHubUiState.Success) {
                Box {
                    FloatingActionButton(
                        onClick = { showCreateMenu = true },
                        shape = CircleShape,
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "Crear para la familia")
                    }
                    DropdownMenu(expanded = showCreateMenu, onDismissRequest = { showCreateMenu = false }) {
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Publicación", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Foto, audio, texto o recordatorio",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            leadingIcon = { Icon(Icons.Outlined.AddBox, contentDescription = null) },
                            onClick = {
                                showCreateMenu = false
                                onAddEntry()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text("Tarea familiar", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        "Asigna un pendiente a alguien",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            },
                            leadingIcon = { Icon(Icons.Outlined.TaskAlt, contentDescription = null) },
                            onClick = {
                                showCreateMenu = false
                                onAddTask()
                            }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
        ) {
            onBack?.let { TextButton(onClick = it) { Text("Volver") } }

            when (val current = state) {
                FamilyHubUiState.Loading -> LoadingContent()
                is FamilyHubUiState.Error -> ErrorContent(
                    message = current.message,
                    onRetry = viewModel::retry,
                )
                is FamilyHubUiState.Success -> HubContent(
                    state = current,
                    onOpenFamilyGroup = onOpenFamilyGroup,
                    onEntryClick = onEntryClick,
                    onSelectMember = viewModel::onSelectMember,
                    onShiftDate = viewModel::onShiftDate,
                    onToggleTask = viewModel::onToggleTask,
                )
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HubContent(
    state: FamilyHubUiState.Success,
    onOpenFamilyGroup: () -> Unit,
    onEntryClick: (String) -> Unit,
    onSelectMember: (String?) -> Unit,
    onShiftDate: (Int) -> Unit,
    onToggleTask: (HubTask, Boolean) -> Unit,
) {
    val hub = state.hub
    val spanishLocale = Locale("es", "MX")
    val formattedDate = runCatching {
        val d = LocalDate.parse(state.date)
        val prefix = if (d == LocalDate.now()) "Hoy · " else ""
        prefix + d.format(DateTimeFormatter.ofPattern("d MMM", spanishLocale))
    }.getOrElse { state.date }
    var selectedSection by rememberSaveable { mutableStateOf(HubSection.POSTS) }

    LazyColumn(
        contentPadding = PaddingValues(top = 16.dp, bottom = 88.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Centro Familiar", style = MaterialTheme.typography.headlineMedium)
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = "Familia",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
                    IconButton(onClick = onOpenFamilyGroup, modifier = Modifier.size(38.dp)) {
                        Icon(Icons.Default.Settings, contentDescription = "Grupo Familiar", modifier = Modifier.size(18.dp))
                    }
                }
            }
        }

        item {
            MemberAvatarFilterRow(
                members = state.members,
                selectedMemberId = state.selectedMemberId,
                onSelect = onSelectMember,
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(formattedDate, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = { onShiftDate(-1) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Día anterior", modifier = Modifier.size(18.dp))
                    }
                    IconButton(onClick = { onShiftDate(1) }, modifier = Modifier.size(28.dp)) {
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Día siguiente", modifier = Modifier.size(18.dp))
                    }
                }
                Text(
                    text = "${hub.updatesCount} actualizaciones",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        stickyHeader(key = "hub_tabs") {
            HubSectionTabs(
                selected = selectedSection,
                postsCount = hub.entries.size,
                pendingCount = state.pendingTasks.size,
                onSelect = { selectedSection = it },
            )
        }

        when (selectedSection) {
            HubSection.POSTS -> {
                if (hub.entries.isEmpty()) {
                    item { EmptyHint("No hay publicaciones compartidas para este día.") }
                } else {
                    items(hub.entries, key = { it.id }) { entry ->
                        HubEntryCard(entry = entry, onClick = { onEntryClick(entry.id) })
                    }
                }
            }
            HubSection.TASKS -> {
                if (hub.tasks.isEmpty()) {
                    item { EmptyHint("No hay tareas para este día. Crea una con el botón +.") }
                } else {
                    if (state.pendingTasks.isEmpty()) {
                        item { EmptyHint("¡Todo listo! No quedan tareas pendientes.") }
                    }
                    items(state.pendingTasks, key = { it.id }) { task ->
                        TaskCard(task = task, onToggle = { onToggleTask(task, true) })
                    }
                    if (state.completedTasks.isNotEmpty()) {
                        item(key = "completed_header") {
                            Text(
                                text = "Completadas (${state.completedTasks.size})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(state.completedTasks, key = { it.id }) { task ->
                            TaskCard(task = task, onToggle = { onToggleTask(task, false) })
                        }
                    }
                }
            }
        }

        if (selectedSection == HubSection.POSTS && hub.privateHiddenNote) {
            item {
                Text(
                    text = "Las entradas privadas de otros miembros permanecen ocultas",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private enum class HubSection { POSTS, TASKS }

/** Instagram-profile-like switch between the family's posts and its to-do list. */
@Composable
private fun HubSectionTabs(
    selected: HubSection,
    postsCount: Int,
    pendingCount: Int,
    onSelect: (HubSection) -> Unit,
) {
    Column(modifier = Modifier.background(MaterialTheme.colorScheme.background)) {
        TabRow(
            selectedTabIndex = selected.ordinal,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
        ) {
            Tab(
                selected = selected == HubSection.POSTS,
                onClick = { onSelect(HubSection.POSTS) },
                icon = { Icon(Icons.Outlined.GridView, contentDescription = null) },
                text = { Text("Publicaciones ($postsCount)") },
            )
            Tab(
                selected = selected == HubSection.TASKS,
                onClick = { onSelect(HubSection.TASKS) },
                icon = {
                    BadgedBox(badge = { if (pendingCount > 0) Badge { Text("$pendingCount") } }) {
                        Icon(Icons.Outlined.TaskAlt, contentDescription = null)
                    }
                },
                text = { Text("Tareas pendientes") },
            )
        }
    }
}

@Composable
private fun EmptyHint(message: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(20.dp)
        )
    }
}

@Composable
private fun MemberAvatarFilterRow(
    members: List<FamilyMember>,
    selectedMemberId: String?,
    onSelect: (String?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            val selected = selectedMemberId == null
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(null) }
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape)
                        .padding(3.dp)
                        .clip(CircleShape)
                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.People,
                        contentDescription = "Todos",
                        tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text("Todos", style = MaterialTheme.typography.labelSmall, fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal)
            }
        }
        items(members, key = { it.userId }) { member ->
            val selected = selectedMemberId == member.userId
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.clickable { onSelect(member.userId) }
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .border(2.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline, CircleShape)
                        .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = member.displayName.take(1).uppercase(),
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = member.displayName,
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}

@Composable
private fun TaskCard(task: HubTask, onToggle: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.size(38.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = task.assignedTo.displayName.take(1).uppercase(),
                            style = MaterialTheme.typography.titleSmall
                        )
                    }
                }
                Column {
                    Text(task.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text(
                        text = "Asignada a ${task.assignedTo.displayName}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        if (task.isCompleted) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.surfaceVariant
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (task.isCompleted) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Completada",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HubEntryCard(entry: HubEntry, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.background)
    ) {
        // Header: author avatar, name, place and time
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            UserAvatar(name = entry.author.displayName, size = 32.dp, showRing = true)
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.author.displayName, style = MaterialTheme.typography.titleSmall)
                entry.location?.name?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, maxLines = 1)
                }
            }
            Icon(
                imageVector = if (entry.isPrivate) Icons.Default.Lock else Icons.Default.People,
                contentDescription = if (entry.isPrivate) "Solo yo" else "Familia",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
        }

        // Media: photos (also for audio posts) + voice note
        val photos = entry.photoUrls.ifEmpty {
            if (entry.type == HubEntryType.PHOTO) listOfNotNull(entry.mediaUrl) else emptyList()
        }
        when {
            photos.isNotEmpty() -> {
                PhotoCarousel(urls = photos, contentDescription = entry.title)
                if (entry.hasAudio) {
                    AudioStrip(
                        durationSeconds = entry.audioDurationSeconds ?: 0,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
            entry.hasAudio -> AudioStrip(durationSeconds = entry.audioDurationSeconds ?: 0, fullBleed = true)
            entry.type == HubEntryType.REMINDER -> Row(
                modifier = Modifier
                    .padding(horizontal = 12.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Default.Alarm, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Text("Recordatorio", style = MaterialTheme.typography.titleSmall)
            }
        }

        // Caption + time
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(entry.author.displayName) }
                    entry.title?.takeIf { it.isNotBlank() }?.let {
                        append("  ")
                        withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(it) }
                    }
                    entry.content?.takeIf { it.isNotBlank() }?.let {
                        append(" — ")
                        append(it)
                    }
                },
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
            entry.occurredAt?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = formatEntryRelative(it).uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun LoadingContent() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
private fun ErrorContent(message: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, style = MaterialTheme.typography.bodyMedium)
        Spacer(modifier = Modifier.height(10.dp))
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}

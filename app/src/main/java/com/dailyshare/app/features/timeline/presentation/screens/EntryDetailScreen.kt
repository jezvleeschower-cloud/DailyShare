package com.dailyshare.app.features.timeline.presentation.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.People
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel
import com.dailyshare.app.ui.components.formatDuration
import com.dailyshare.app.ui.components.formatEntryHour
import com.dailyshare.app.ui.components.formatEntryRelative
import com.dailyshare.app.features.timeline.presentation.components.photoUrls
import com.dailyshare.app.features.timeline.presentation.viewmodels.EntryDetailViewModel
import com.dailyshare.app.ui.components.PhotoCarousel
import com.dailyshare.app.ui.components.UserAvatar

@Composable
fun EntryDetailScreen(
    entryId: String,
    onBack: () -> Unit,
    viewModel: EntryDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val entry = state.entry

    LaunchedEffect(entryId) {
        viewModel.load(entryId)
    }

    var isEditing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    BackHandler(enabled = isEditing) { isEditing = false }

    if (showDeleteDialog && entry != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("¿Eliminar publicación?") },
            text = { Text("Esta acción no se puede deshacer.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteEntry(entry.id, onDone = onBack)
                }) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Cancelar") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        DetailTopBar(
            title = if (isEditing) "Editar publicación" else "Publicación",
            showMenu = entry != null && !isEditing,
            onBack = { if (isEditing) isEditing = false else onBack() },
            onEdit = { isEditing = true },
            onDelete = { showDeleteDialog = true }
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            if (state.errorMessage != null) {
                Text(
                    text = state.errorMessage.orEmpty(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                )
            }

            when {
                state.isLoading && entry == null -> Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(48.dp),
                    contentAlignment = Alignment.Center
                ) { CircularProgressIndicator() }

                entry == null -> Text(
                    text = "No se encontró la publicación.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(24.dp)
                )

                isEditing -> EditEntryForm(
                    entry = entry,
                    isSaving = state.isLoading,
                    onSave = { title, content, shared ->
                        val visibility = if (shared) "family_shared" else "only_me"
                        viewModel.updateEntry(entry.id, title, content.ifBlank { null }, visibility) {
                            isEditing = false
                        }
                    }
                )

                else -> PostContent(
                    entry = entry,
                    authorName = state.authorName,
                    isPlayingAudio = state.isPlayingAudio,
                    onToggleAudio = viewModel::toggleAudioPlayback
                )
            }
        }
    }
}

@Composable
private fun DetailTopBar(
    title: String,
    showMenu: Boolean,
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
        }
        Text(text = title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        if (showMenu) {
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Default.MoreVert, contentDescription = "Opciones")
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Editar") },
                        leadingIcon = { Icon(Icons.Outlined.Edit, contentDescription = null) },
                        onClick = {
                            menuOpen = false
                            onEdit()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text("Eliminar", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(Icons.Outlined.Delete, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                        },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PostContent(
    entry: TimelineEntry,
    authorName: String,
    isPlayingAudio: Boolean,
    onToggleAudio: (String?) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        UserAvatar(name = authorName, size = 34.dp, showRing = true)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(authorName, style = MaterialTheme.typography.titleSmall)
            entry.locationName?.takeIf { it.isNotBlank() }?.let {
                Text(it, style = MaterialTheme.typography.bodySmall)
            }
        }
        val shared = entry.visibility == VisibilityLevel.FAMILY_SHARED
        Icon(
            imageVector = if (shared) Icons.Outlined.People else Icons.Outlined.Lock,
            contentDescription = if (shared) "Compartido con la familia" else "Solo yo",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp)
        )
    }

    val photoUrls = entry.photoUrls()
    if (photoUrls.isNotEmpty()) {
        PhotoCarousel(urls = photoUrls, contentDescription = entry.title)
    }

    val audioItem = entry.mediaItems.firstOrNull { it.mediaType == "audio" && !it.url.isNullOrBlank() }
    val audioUrl = audioItem?.url ?: if (entry.type == EntryType.AUDIO) entry.mediaUrl else null
    if (!audioUrl.isNullOrBlank()) {
        val duration = audioItem?.durationSeconds ?: entry.durationSeconds ?: 0
        AudioPlayerRow(
            durationSeconds = duration,
            isPlaying = isPlayingAudio,
            onToggle = { onToggleAudio(audioUrl) }
        )
    }

    Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(authorName) }
                append("  ")
                withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(entry.title) }
            },
            style = MaterialTheme.typography.bodyLarge
        )
        if (!entry.content.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(text = entry.content, style = MaterialTheme.typography.bodyLarge)
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(
            text = "${formatEntryRelative(entry.occurredAt)} · ${formatEntryHour(entry.occurredAt)}".uppercase(),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AudioPlayerRow(durationSeconds: Int, isPlaying: Boolean, onToggle: () -> Unit) {
    Surface(
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                onClick = onToggle,
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Stop else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Detener" else "Escuchar",
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }
            Icon(Icons.Outlined.GraphicEq, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Text(
                text = "Nota de voz",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = durationSeconds.formatDuration(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EditEntryForm(
    entry: TimelineEntry,
    isSaving: Boolean,
    onSave: (title: String, content: String, shared: Boolean) -> Unit
) {
    var title by remember(entry.id) { mutableStateOf(entry.title) }
    var content by remember(entry.id) { mutableStateOf(entry.content.orEmpty()) }
    var shared by remember(entry.id) { mutableStateOf(entry.visibility == VisibilityLevel.FAMILY_SHARED) }

    Column(modifier = Modifier.padding(16.dp)) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Título") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            shape = MaterialTheme.shapes.medium
        )
        Spacer(modifier = Modifier.height(12.dp))
        OutlinedTextField(
            value = content,
            onValueChange = { content = it },
            label = { Text("Descripción") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 4,
            shape = MaterialTheme.shapes.medium
        )
        Spacer(modifier = Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Compartir con la familia", style = MaterialTheme.typography.titleSmall)
                Text(
                    text = if (shared) "Tu familia podrá verla" else "Solo tú podrás verla",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = shared, onCheckedChange = { shared = it })
        }
        Spacer(modifier = Modifier.height(20.dp))
        Button(
            onClick = { onSave(title, content, shared) },
            enabled = !isSaving && title.isNotBlank(),
            shape = MaterialTheme.shapes.small,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("Guardar cambios")
            }
        }
    }
}

package com.dailyshare.app.features.timeline.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel
import com.dailyshare.app.features.timeline.presentation.viewmodels.EntryDetailViewModel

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
    var editTitle by remember(entry?.id) { mutableStateOf(entry?.title.orEmpty()) }
    var editContent by remember(entry?.id) { mutableStateOf(entry?.content.orEmpty()) }
    var editShared by remember(entry?.id) {
        mutableStateOf(entry?.visibility == VisibilityLevel.FAMILY_SHARED)
    }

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
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                }
                Text("Detalle", style = MaterialTheme.typography.titleLarge)
            }
            if (entry != null) {
                Row {
                    IconButton(onClick = { isEditing = !isEditing }) {
                        Icon(Icons.Default.Edit, contentDescription = "Editar")
                    }
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar", tint = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }

        if (state.isLoading && entry == null) {
            Box(modifier = Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Column
        }

        if (state.errorMessage != null) {
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = state.errorMessage.orEmpty(),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        if (entry == null) {
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "No se encontró la publicación.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@Column
        }

        if (isEditing) {
            Spacer(modifier = Modifier.height(12.dp))
            OutlinedTextField(
                value = editTitle,
                onValueChange = { editTitle = it },
                label = { Text("Título") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = editContent,
                onValueChange = { editContent = it },
                label = { Text("Contenido") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Compartir con familia", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = editShared, onCheckedChange = { editShared = it })
            }
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = {
                    val vis = if (editShared) "family_shared" else "only_me"
                    viewModel.updateEntry(entry.id, editTitle, editContent.ifBlank { null }, vis) {
                        isEditing = false
                    }
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Guardar cambios")
            }
            return@Column
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = if (entry.visibility == VisibilityLevel.FAMILY_SHARED) "Familia" else "Solo yo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = entry.title, style = MaterialTheme.typography.headlineSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = entry.occurredAt.substringAfter("T").take(5),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        val photoUrls = entry.mediaItems
            .filter { it.mediaType == "photo" && !it.url.isNullOrBlank() }
            .mapNotNull { it.url }
            .ifEmpty {
                if (entry.type == EntryType.PHOTO && !entry.mediaUrl.isNullOrBlank()) listOf(entry.mediaUrl)
                else emptyList()
            }

        if (photoUrls.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            val pagerState = rememberPagerState(pageCount = { photoUrls.size })
            Box(modifier = Modifier.fillMaxWidth()) {
                HorizontalPager(state = pagerState, modifier = Modifier.fillMaxWidth()) { page ->
                    AsyncImage(
                        model = photoUrls[page],
                        contentDescription = entry.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(4f / 3f)
                            .clip(RoundedCornerShape(16.dp))
                    )
                }
                if (photoUrls.size > 1) {
                    Text(
                        text = "${pagerState.currentPage + 1}/${photoUrls.size}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.75f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        val audioItem = entry.mediaItems.firstOrNull { it.mediaType == "audio" && !it.url.isNullOrBlank() }
        val audioUrl = audioItem?.url ?: if (entry.type == EntryType.AUDIO) entry.mediaUrl else null
        if (!audioUrl.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.GraphicEq,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        val dur = audioItem?.durationSeconds ?: entry.durationSeconds ?: 0
                        Text(
                            text = "Nota de voz · %02d:%02d".format(dur / 60, dur % 60),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                    Button(onClick = { viewModel.toggleAudioPlayback(audioUrl) }) {
                        Icon(
                            imageVector = if (state.isPlayingAudio) Icons.Default.Stop else Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(if (state.isPlayingAudio) "Detener" else "Escuchar")
                    }
                }
            }
        }

        if (!entry.content.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = entry.content, style = MaterialTheme.typography.bodyLarge)
        }

        if (!entry.locationName.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "📍 ${entry.locationName}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

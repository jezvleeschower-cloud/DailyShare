package com.dailyshare.app.features.family_hub.presentation.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_hub.domain.entities.HubEntry
import com.dailyshare.app.features.family_hub.domain.entities.HubEntryType
import com.dailyshare.app.features.family_hub.domain.entities.HubTask
import com.dailyshare.app.features.family_hub.presentation.viewmodels.FamilyHubUiState
import com.dailyshare.app.features.family_hub.presentation.viewmodels.FamilyHubViewModel

@Composable
fun FamilyHubScreen(
    onAddTaskOrEntry: () -> Unit = {},
    onOpenFamilyGroup: () -> Unit = {},
    onEntryClick: (String) -> Unit = {},
    onBack: (() -> Unit)? = null,
    viewModel: FamilyHubViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            onBack?.let { TextButton(onClick = it) { Text("Back") } }

            when (val current = state) {
                FamilyHubUiState.Loading -> LoadingContent()
                is FamilyHubUiState.Error -> ErrorContent(
                    message = current.message,
                    onRetry = viewModel::retry,
                )
                is FamilyHubUiState.Success -> HubContent(
                    state = current,
                    onAddTaskOrEntry = onAddTaskOrEntry,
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

@Composable
private fun HubContent(
    state: FamilyHubUiState.Success,
    onAddTaskOrEntry: () -> Unit,
    onOpenFamilyGroup: () -> Unit,
    onEntryClick: (String) -> Unit,
    onSelectMember: (String?) -> Unit,
    onShiftDate: (Int) -> Unit,
    onToggleTask: (HubTask, Boolean) -> Unit,
) {
    val hub = state.hub

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Column {
                Text("Centro Familiar", style = MaterialTheme.typography.headlineMedium)
                DateNavigator(date = state.date, onShift = onShiftDate)
                Text(
                    text = "${hub.updatesCount} actualizaciones",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = onAddTaskOrEntry) { Text("+ Agregar") }
                    TextButton(onClick = onOpenFamilyGroup) { Text("Grupo Familiar") }
                }
            }
        }
        item {
            MemberFilterRow(
                members = state.members,
                selectedMemberId = state.selectedMemberId,
                onSelect = onSelectMember,
            )
        }
        if (hub.tasks.isNotEmpty()) {
            item { Text("Tareas", style = MaterialTheme.typography.titleMedium) }
            items(hub.tasks, key = { it.id }) { task ->
                TaskRow(task = task, onToggle = { onToggleTask(task, it) })
            }
        }
        item { Text("Actualizaciones compartidas", style = MaterialTheme.typography.titleMedium) }
        items(hub.entries, key = { it.id }) { entry ->
            EntryCard(entry = entry, onClick = { onEntryClick(entry.id) })
        }
        if (hub.privateHiddenNote) {
            item { Text("Entradas privadas ocultas", style = MaterialTheme.typography.bodySmall) }
        }
    }
}

@Composable
private fun DateNavigator(date: String, onShift: (Int) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        TextButton(onClick = { onShift(-1) }) { Text("‹") }
        Text(date, style = MaterialTheme.typography.titleMedium)
        TextButton(onClick = { onShift(1) }) { Text("›") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MemberFilterRow(
    members: List<FamilyMember>,
    selectedMemberId: String?,
    onSelect: (String?) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
            FilterChip(
                selected = selectedMemberId == null,
                onClick = { onSelect(null) },
                label = { Text("Todos") },
            )
        }
        items(members, key = { it.userId }) { member ->
            FilterChip(
                selected = selectedMemberId == member.userId,
                onClick = { onSelect(member.userId) },
                label = { Text(member.displayName) },
            )
        }
    }
}

@Composable
private fun TaskRow(task: HubTask, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = task.isCompleted, onCheckedChange = onToggle)
        Column {
            Text(task.title, style = MaterialTheme.typography.bodyLarge)
            Text(
                text = "Asignada a ${task.assignedTo.displayName}",
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun EntryCard(entry: HubEntry, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            if (entry.type == HubEntryType.PHOTO && entry.mediaUrl != null) {
                AsyncImage(
                    model = entry.mediaUrl,
                    contentDescription = entry.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                )
            }
            Text(entry.author.displayName, style = MaterialTheme.typography.titleSmall)
            entry.title?.let { Text(it, style = MaterialTheme.typography.bodyLarge) }
            entry.location?.name?.let {
                Text("📍 $it", style = MaterialTheme.typography.bodySmall)
            }
            val typeLabel = entry.type.name.lowercase().replaceFirstChar { it.uppercase() }
            Text(
                text = if (entry.isPrivate) "$typeLabel · Only Me" else typeLabel,
                style = MaterialTheme.typography.bodySmall,
            )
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
        Spacer(modifier = Modifier.height(8.dp))
        Button(onClick = onRetry) { Text("Retry") }
    }
}

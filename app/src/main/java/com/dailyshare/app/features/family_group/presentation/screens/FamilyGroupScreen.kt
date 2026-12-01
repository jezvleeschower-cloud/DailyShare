package com.dailyshare.app.features.family_group.presentation.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.presentation.viewmodels.FamilyGroupUiState
import com.dailyshare.app.features.family_group.presentation.viewmodels.FamilyGroupViewModel

@Composable
fun FamilyGroupScreen(
    onBack: () -> Unit,
    onOpenContact: () -> Unit = {},
    viewModel: FamilyGroupViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showInviteDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) { Text("Volver") }
                TextButton(onClick = onOpenContact) { Text("Contacto") }
            }
            Spacer(modifier = Modifier.height(8.dp))

            when (val current = state) {
                FamilyGroupUiState.Loading -> LoadingContent()
                is FamilyGroupUiState.Error -> ErrorContent(
                    message = current.message,
                    onRetry = { viewModel.loadFamily() },
                )
                is FamilyGroupUiState.Success -> FamilyContent(
                    family = current.family,
                    onInviteClick = { showInviteDialog = true },
                    onToggleSharing = viewModel::onToggleSharing,
                    onChangeRole = viewModel::onChangeRole,
                )
            }
        }
    }

    if (showInviteDialog) {
        InviteMemberDialog(
            onDismiss = { showInviteDialog = false },
            onConfirm = { email ->
                viewModel.onInviteMember(email)
                showInviteDialog = false
            },
        )
    }
}

@Composable
private fun FamilyContent(
    family: Family,
    onInviteClick: () -> Unit,
    onToggleSharing: (FamilyMember, Boolean) -> Unit,
    onChangeRole: (FamilyMember, FamilyRole) -> Unit,
) {
    Text(family.name, style = MaterialTheme.typography.headlineMedium)
    Spacer(modifier = Modifier.height(8.dp))

    if (family.isLeader) {
        Button(onClick = onInviteClick) { Text("+ Invitar miembro") }
        Spacer(modifier = Modifier.height(8.dp))
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        items(family.members, key = { it.userId }) { member ->
            MemberRow(
                member = member,
                canEdit = family.isLeader,
                onToggleSharing = { onToggleSharing(member, it) },
                onChangeRole = { onChangeRole(member, it) },
            )
        }
    }
}

@Composable
private fun MemberRow(
    member: FamilyMember,
    canEdit: Boolean,
    onToggleSharing: (Boolean) -> Unit,
    onChangeRole: (FamilyRole) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column {
            Text(member.displayName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = "${if (member.role == FamilyRole.LEADER) "Líder" else "Miembro"} · " +
                    "${member.pendingTasksCount} pendientes",
                style = MaterialTheme.typography.bodyMedium,
            )
            if (canEdit) {
                // The server decides whether the change is allowed (403 shows as a message).
                val newRole = if (member.role == FamilyRole.LEADER) FamilyRole.MEMBER else FamilyRole.LEADER
                TextButton(onClick = { onChangeRole(newRole) }) {
                    Text(if (newRole == FamilyRole.LEADER) "Hacer líder" else "Hacer miembro")
                }
            }
        }
        Switch(
            checked = member.isSharingEnabled,
            onCheckedChange = onToggleSharing,
            enabled = canEdit,
        )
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
        Button(onClick = onRetry) { Text("Reintentar") }
    }
}

@Composable
private fun InviteMemberDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var email by rememberSaveable { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Invitar miembro") },
        text = {
            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Correo electrónico") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(email) }, enabled = email.isNotBlank()) {
                Text("Enviar")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

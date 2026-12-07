package com.dailyshare.app.features.family_group.presentation.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.presentation.viewmodels.FamilyGroupUiState
import com.dailyshare.app.features.family_group.presentation.viewmodels.FamilyGroupViewModel
import androidx.compose.foundation.layout.imePadding
import com.dailyshare.app.ui.components.UserAvatar
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.ButtonDefaults

@Composable
fun FamilyGroupScreen(
    onBack: (() -> Unit)? = null,
    onOpenContact: () -> Unit = {},
    onLoggedOut: () -> Unit = {},
    viewModel: FamilyGroupViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    var showInviteDialog by rememberSaveable { mutableStateOf(false) }
    var showLogoutDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 20.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                }
                Text(
                    text = "Grupo familiar",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onOpenContact) {
                    Icon(Icons.Default.SupportAgent, contentDescription = "Contacto")
                }
                IconButton(onClick = { showLogoutDialog = true }) {
                    Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Cerrar sesión")
                }
            }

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

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Se cerrará tu sesión actual en este dispositivo.") },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.logout(onLoggedOut)
                }) {
                    Text("Cerrar sesión")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancelar")
                }
            }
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
    LazyColumn(
        contentPadding = PaddingValues(top = 4.dp, bottom = 24.dp)
    ) {
        item(key = "profile") {
            FamilyProfileHeader(family = family, onInviteClick = onInviteClick)
        }
        item(key = "members_title") {
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "Miembros",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(top = 14.dp, bottom = 4.dp)
            )
        }
        items(family.members, key = { it.userId }) { member ->
            MemberCard(
                member = member,
                canEdit = family.isLeader,
                onToggleSharing = { onToggleSharing(member, it) },
                onChangeRole = { onChangeRole(member, it) },
            )
        }
    }
}

/** Instagram-profile style header: ringed avatar, stats, name and main action. */
@Composable
private fun FamilyProfileHeader(family: Family, onInviteClick: () -> Unit) {
    Column(modifier = Modifier.padding(vertical = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            UserAvatar(name = family.name, size = 82.dp, showRing = true)
            Row(
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                ProfileStat(value = family.members.size, label = "miembros")
                ProfileStat(value = family.members.count { it.role == FamilyRole.LEADER }, label = "líderes")
                ProfileStat(value = family.members.sumOf { it.pendingTasksCount }, label = "pendientes")
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Text(text = family.name, style = MaterialTheme.typography.titleSmall)
        Text(
            text = if (family.isLeader) "Eres líder de esta familia" else "Eres miembro de esta familia",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (family.isLeader) {
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onInviteClick,
                shape = MaterialTheme.shapes.small,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("Invitar miembro", style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
    }
}

@Composable
private fun ProfileStat(value: Int, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(text = label, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun MemberCard(
    member: FamilyMember,
    canEdit: Boolean,
    onToggleSharing: (Boolean) -> Unit,
    onChangeRole: (FamilyRole) -> Unit,
) {
    var showMenu by remember { mutableStateOf(false) }

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.weight(1f)
            ) {
                UserAvatar(name = member.displayName, size = 44.dp)
                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(member.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (member.role == FamilyRole.LEADER) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = if (member.role == FamilyRole.LEADER) "Líder" else "Miembro",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (member.role == FamilyRole.LEADER) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = "${member.pendingTasksCount} pendientes",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                if (canEdit) {
                    Box {
                        IconButton(onClick = { showMenu = true }) {
                            Icon(Icons.Default.MoreVert, contentDescription = "Opciones")
                        }
                        DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                            val newRole = if (member.role == FamilyRole.LEADER) FamilyRole.MEMBER else FamilyRole.LEADER
                            DropdownMenuItem(
                                text = { Text(if (newRole == FamilyRole.LEADER) "Hacer líder" else "Hacer miembro") },
                                onClick = {
                                    showMenu = false
                                    onChangeRole(newRole)
                                }
                            )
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

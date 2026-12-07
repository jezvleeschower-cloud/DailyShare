package com.dailyshare.app.features.entry_editor.presentation.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dailyshare.app.core.hardware.permissions.PermissionSettingsDialog
import com.dailyshare.app.core.hardware.permissions.hasPermission
import com.dailyshare.app.core.hardware.permissions.isPermanentlyDenied
import com.dailyshare.app.core.hardware.permissions.openAppSettings
import com.dailyshare.app.features.entry_editor.domain.entities.EntryType
import com.dailyshare.app.features.entry_editor.presentation.viewmodels.EntryEditorEvent
import com.dailyshare.app.features.entry_editor.presentation.viewmodels.EntryEditorViewModel
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import androidx.compose.foundation.layout.imePadding

@Composable
fun EntryEditorScreen(
    isTaskMode: Boolean,
    shareWithFamily: Boolean = false,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EntryEditorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pendingPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }
    var permissionDialogMessage by rememberSaveable { mutableStateOf<String?>(null) }

    LaunchedEffect(isTaskMode, shareWithFamily) { viewModel.initMode(isTaskMode, shareWithFamily) }
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                EntryEditorEvent.Saved -> onSaved()
                is EntryEditorEvent.Message -> snackbarHostState.showSnackbar(event.text)
            }
        }
    }

    val takePictureLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingPhotoUri
        if (success && uri != null) viewModel.onPhotoCaptured(uri.toString())
    }

    val launchCamera: () -> Unit = {
        val uri = Uri.parse(viewModel.createPhotoOutputUri())
        pendingPhotoUri = uri
        takePictureLauncher.launch(uri)
    }

    val cameraPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.CAMERA] == true) {
            launchCamera()
        } else if (context.isPermanentlyDenied(Manifest.permission.CAMERA)) {
            permissionDialogMessage = "El permiso de cámara fue denegado permanentemente. Habilítalo en Ajustes para capturar fotos."
        } else {
            viewModel.showMessage("Se requiere permiso de cámara para tomar una foto")
        }
    }

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.onToggleRecording()
        } else if (context.isPermanentlyDenied(Manifest.permission.RECORD_AUDIO)) {
            permissionDialogMessage = "El permiso de micrófono fue denegado permanentemente. Habilítalo en Ajustes para grabar notas de voz."
        } else {
            viewModel.showMessage("Se requiere permiso de micrófono para grabar")
        }
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (!granted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            context.isPermanentlyDenied(Manifest.permission.POST_NOTIFICATIONS)
        ) {
            permissionDialogMessage = "El permiso de notificaciones fue denegado permanentemente. Habilítalo en Ajustes para recibir recordatorios."
        }
    }

    val onTriggerCamera: () -> Unit = {
        if (context.hasPermission(Manifest.permission.CAMERA) &&
            context.hasPermission(Manifest.permission.ACCESS_FINE_LOCATION)
        ) {
            launchCamera()
        } else {
            cameraPermissionsLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.ACCESS_FINE_LOCATION)
            )
        }
    }

    val onTriggerRecord: () -> Unit = {
        if (state.isRecording || context.hasPermission(Manifest.permission.RECORD_AUDIO)) {
            viewModel.onToggleRecording()
        } else {
            recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    permissionDialogMessage?.let { dialogMsg ->
        PermissionSettingsDialog(
            title = "Permiso necesario",
            message = dialogMsg,
            onDismiss = { permissionDialogMessage = null },
            onOpenSettings = {
                permissionDialogMessage = null
                context.openAppSettings()
            }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            if (state.mode == EditorMode.ENTRY) {
                EditorBottomDock(
                    selectedType = state.entryType,
                    onSelectCamera = {
                        viewModel.onTypeChange(EntryType.PHOTO)
                        onTriggerCamera()
                    },
                    onSelectText = { viewModel.onTypeChange(EntryType.TEXT) },
                    onSelectAudio = {
                        viewModel.onTypeChange(EntryType.AUDIO)
                        onTriggerRecord()
                    },
                    onSelectReminder = { viewModel.onTypeChange(EntryType.REMINDER) }
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            EditorTopBar(
                isSaving = state.isSaving,
                onBack = onBack,
                onSave = viewModel::onSave
            )

            // Segmented privacy / mode pills
            if (state.familyId != null) {
                VisibilitySegmentedBar(
                    isShared = state.mode == EditorMode.TASK || state.isSharedWithFamily,
                    isTaskMode = state.mode == EditorMode.TASK,
                    onOnlyMe = {
                        viewModel.onModeChange(EditorMode.ENTRY)
                        viewModel.onSharedChange(false)
                    },
                    onFamilyShared = {
                        viewModel.onSharedChange(true)
                    }
                )
                ModeChips(
                    mode = state.mode,
                    onModeChange = viewModel::onModeChange
                )
            }

            when (state.mode) {
                EditorMode.ENTRY -> EntryEditorBody(
                    state = state,
                    onTitleChange = viewModel::onTitleChange,
                    onContentChange = viewModel::onContentChange,
                    onTakePhoto = onTriggerCamera,
                    onRemoveExtraPhoto = viewModel::onRemoveAdditionalPhoto,
                    onToggleRecording = onTriggerRecord,
                    onToggleAudioPreview = viewModel::onToggleAudioPreview,
                    onReminderEnabledChange = { enabled ->
                        viewModel.onReminderEnabledChange(enabled)
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
                        }
                    },
                    onReminderTimeChange = viewModel::onReminderTimeChange
                )
                EditorMode.TASK -> TaskEditorBody(
                    state = state,
                    onTitleChange = viewModel::onTitleChange,
                    onAssigneeChange = viewModel::onAssigneeChange,
                    onDueTimeChange = viewModel::onTaskDueTimeChange
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun EditorTopBar(
    isSaving: Boolean,
    onBack: () -> Unit,
    onSave: () -> Unit
) {
    val spanishLocale = Locale("es", "MX")
    val dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("d MMM, yyyy", spanishLocale))
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.surfaceVariant) {
            IconButton(onClick = onBack, modifier = Modifier.size(40.dp)) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver", modifier = Modifier.size(18.dp))
            }
        }
        Text(text = dateStr, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Medium)
        Button(
            onClick = onSave,
            enabled = !isSaving,
            shape = RoundedCornerShape(20.dp)
        ) {
            if (isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(16.dp),
                    color = MaterialTheme.colorScheme.onPrimary,
                    strokeWidth = 2.dp
                )
            } else {
                Text("Guardar")
            }
        }
    }
}

@Composable
private fun VisibilitySegmentedBar(
    isShared: Boolean,
    isTaskMode: Boolean,
    onOnlyMe: () -> Unit,
    onFamilyShared: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            SegmentPill(
                label = "Solo yo",
                icon = Icons.Default.Lock,
                selected = !isShared && !isTaskMode,
                onClick = onOnlyMe,
                modifier = Modifier.weight(1f)
            )
            SegmentPill(
                label = "Grupo Familiar",
                icon = Icons.Default.People,
                selected = isShared || isTaskMode,
                onClick = onFamilyShared,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun SegmentPill(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(15.dp),
                tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeChips(mode: EditorMode, onModeChange: (EditorMode) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = mode == EditorMode.ENTRY,
            onClick = { onModeChange(EditorMode.ENTRY) },
            label = { Text("Entrada diaria") }
        )
        FilterChip(
            selected = mode == EditorMode.TASK,
            onClick = { onModeChange(EditorMode.TASK) },
            label = { Text("Tarea familiar") }
        )
    }
}

@Composable
private fun EntryEditorBody(
    state: EntryEditorUIState,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onTakePhoto: () -> Unit,
    onRemoveExtraPhoto: (String) -> Unit,
    onToggleRecording: () -> Unit,
    onToggleAudioPreview: () -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (String) -> Unit
) {
    OutlinedTextField(
        value = state.title,
        onValueChange = onTitleChange,
        placeholder = { Text("Título de tu momento...", style = MaterialTheme.typography.headlineSmall) },
        textStyle = MaterialTheme.typography.headlineSmall,
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth()
    )

    OutlinedTextField(
        value = state.content,
        onValueChange = onContentChange,
        placeholder = { Text("Escribe sobre tu día...", style = MaterialTheme.typography.bodyLarge) },
        minLines = 3,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.Transparent,
            unfocusedBorderColor = Color.Transparent,
            focusedContainerColor = Color.Transparent,
            unfocusedContainerColor = Color.Transparent
        ),
        modifier = Modifier.fillMaxWidth()
    )

    if (state.capturedPhotoUri != null) {
        val allPhotos = listOf(state.capturedPhotoUri) + state.additionalPhotoUris
        Row(
            modifier = Modifier.horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            allPhotos.forEachIndexed { idx, uri ->
                Card(
                    shape = RoundedCornerShape(18.dp),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    modifier = Modifier.width(260.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Box {
                            AsyncImage(
                                model = uri,
                                contentDescription = state.title.ifBlank { "Foto ${idx + 1}" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(4f / 3f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            if (idx > 0) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                        .size(28.dp)
                                        .clickable { onRemoveExtraPhoto(uri) }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Quitar",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Foto capturada",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${idx + 1}/${allPhotos.size}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        state.photoLocation?.let { loc ->
                            val place = loc.locationName ?: "%.4f, %.4f".format(loc.latitude, loc.longitude)
                            Text("📍 $place", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }

    if (state.isRecording || state.recording != null || state.entryType == EntryType.AUDIO) {
        Card(
            modifier = Modifier.fillMaxWidth(),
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
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Surface(
                        shape = CircleShape,
                        color = if (state.isRecording) MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                        else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Mic,
                                contentDescription = null,
                                tint = if (state.isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Column {
                        Text(
                            text = when {
                                state.isRecording -> "Grabando..."
                                state.recording != null -> "Nota de voz lista"
                                else -> "Toca grabar para comenzar"
                            },
                            style = MaterialTheme.typography.titleSmall
                        )
                        state.recording?.let {
                            Text(
                                text = "%02d:%02d".format(it.durationSeconds / 60, it.durationSeconds % 60),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (state.recording != null && !state.isRecording) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .size(38.dp)
                                .clickable(onClick = onToggleAudioPreview)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isPlayingPreview) Icons.Default.Stop else Icons.Default.PlayArrow,
                                    contentDescription = "Escuchar",
                                    tint = MaterialTheme.colorScheme.onPrimary
                                )
                            }
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = if (state.isRecording) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .size(38.dp)
                            .clickable(onClick = onToggleRecording)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (state.isRecording) Icons.Default.Stop else Icons.Default.Mic,
                                contentDescription = "Grabar",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }
        }
    }

    if (state.entryType == EntryType.REMINDER) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Default.Notifications, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Text("Recordatorio con notificación", style = MaterialTheme.typography.titleSmall)
                    }
                    Switch(checked = state.isReminderEnabled, onCheckedChange = onReminderEnabledChange)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                OutlinedTextField(
                    value = state.reminderTime,
                    onValueChange = onReminderTimeChange,
                    label = { Text("Hora de alerta (HH:mm)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskEditorBody(
    state: EntryEditorUIState,
    onTitleChange: (String) -> Unit,
    onAssigneeChange: (String) -> Unit,
    onDueTimeChange: (String) -> Unit
) {
    Text("Asignar a", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        state.members.forEach { member ->
            FilterChip(
                selected = state.assigneeId == member.userId,
                onClick = { onAssigneeChange(member.userId) },
                label = { Text(member.displayName) }
            )
        }
    }
    OutlinedTextField(
        value = state.title,
        onValueChange = onTitleChange,
        label = { Text("Tarea") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
    OutlinedTextField(
        value = state.taskDueTime,
        onValueChange = onDueTimeChange,
        label = { Text("Vence hoy a las (HH:mm, opcional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
private fun EditorBottomDock(
    selectedType: EntryType,
    onSelectCamera: () -> Unit,
    onSelectText: () -> Unit,
    onSelectAudio: () -> Unit,
    onSelectReminder: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)),
            shadowElevation = 2.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockIcon(Icons.Default.PhotoCamera, "Foto", selectedType == EntryType.PHOTO, onSelectCamera)
                DockIcon(Icons.Default.EditNote, "Texto", selectedType == EntryType.TEXT, onSelectText)
                DockIcon(Icons.Default.Mic, "Audio", selectedType == EntryType.AUDIO, onSelectAudio)
                DockIcon(Icons.Default.Alarm, "Recordatorio", selectedType == EntryType.REMINDER, onSelectReminder)
            }
        }
    }
}

@Composable
private fun DockIcon(icon: ImageVector, label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = if (selected) MaterialTheme.colorScheme.surfaceVariant else Color.Transparent,
        modifier = Modifier
            .size(42.dp)
            .clickable(onClick = onClick)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.primary
            )
        }
    }
}

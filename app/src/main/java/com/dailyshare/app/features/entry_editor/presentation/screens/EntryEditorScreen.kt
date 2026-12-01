package com.dailyshare.app.features.entry_editor.presentation.screens

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dailyshare.app.features.entry_editor.domain.entities.EntryType
import com.dailyshare.app.features.entry_editor.presentation.viewmodels.EntryEditorEvent
import com.dailyshare.app.features.entry_editor.presentation.viewmodels.EntryEditorViewModel
import java.io.File

@Composable
fun EntryEditorScreen(
    isTaskMode: Boolean,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: EntryEditorViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    var pendingPhotoUri by rememberSaveable { mutableStateOf<Uri?>(null) }

    LaunchedEffect(isTaskMode) { viewModel.initMode(isTaskMode) }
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
        val uri = createPhotoUri(context)
        pendingPhotoUri = uri
        takePictureLauncher.launch(uri)
    }

    // The manifest declares CAMERA, so the permission must be granted before the intent.
    val cameraPermissionsLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        if (grants[Manifest.permission.CAMERA] == true) {
            launchCamera()
        } else {
            viewModel.showMessage("Se requiere permiso de cámara para tomar una foto")
        }
    }

    val recordPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) viewModel.onToggleRecording()
        else viewModel.showMessage("Se requiere permiso de micrófono para grabar")
    }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { }

    Scaffold(snackbarHost = { SnackbarHost(snackbarHostState) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            TextButton(onClick = onBack) { Text("Volver") }
            Text(
                text = if (state.mode == EditorMode.TASK) "Asignar tarea familiar" else "Crear entrada diaria",
                style = MaterialTheme.typography.headlineMedium,
            )
            ModeSelector(
                mode = state.mode,
                taskEnabled = state.familyId != null,
                onModeChange = viewModel::onModeChange,
            )

            when (state.mode) {
                EditorMode.ENTRY -> EntryForm(
                    state = state,
                    onTypeChange = viewModel::onTypeChange,
                    onTitleChange = viewModel::onTitleChange,
                    onContentChange = viewModel::onContentChange,
                    onSharedChange = viewModel::onSharedChange,
                    onTakePhoto = {
                        if (hasPermission(context, Manifest.permission.CAMERA) &&
                            hasPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
                        ) {
                            launchCamera()
                        } else {
                            cameraPermissionsLauncher.launch(
                                arrayOf(
                                    Manifest.permission.CAMERA,
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                )
                            )
                        }
                    },
                    onRemoveExtraPhoto = viewModel::onRemoveAdditionalPhoto,
                    onToggleRecording = {
                        if (state.isRecording || hasPermission(context, Manifest.permission.RECORD_AUDIO)) {
                            viewModel.onToggleRecording()
                        } else {
                            recordPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                        }
                    },
                    onToggleAudioPreview = viewModel::onToggleAudioPreview,
                    onReminderEnabledChange = { enabled ->
                        viewModel.onReminderEnabledChange(enabled)
                        if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            notificationPermissionLauncher.launch("android.permission.POST_NOTIFICATIONS")
                        }
                    },
                    onReminderTimeChange = viewModel::onReminderTimeChange,
                )
                EditorMode.TASK -> TaskForm(
                    state = state,
                    onTitleChange = viewModel::onTitleChange,
                    onAssigneeChange = viewModel::onAssigneeChange,
                    onDueTimeChange = viewModel::onTaskDueTimeChange,
                )
            }

            Button(
                onClick = viewModel::onSave,
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = MaterialTheme.colorScheme.onPrimary,
                        strokeWidth = 2.dp
                    )
                } else {
                    Text("Guardar")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeSelector(
    mode: EditorMode,
    taskEnabled: Boolean,
    onModeChange: (EditorMode) -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        FilterChip(
            selected = mode == EditorMode.ENTRY,
            onClick = { onModeChange(EditorMode.ENTRY) },
            label = { Text("Entrada") },
        )
        FilterChip(
            selected = mode == EditorMode.TASK,
            onClick = { onModeChange(EditorMode.TASK) },
            enabled = taskEnabled,
            label = { Text("Tarea familiar") },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryForm(
    state: EntryEditorUIState,
    onTypeChange: (EntryType) -> Unit,
    onTitleChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onSharedChange: (Boolean) -> Unit,
    onTakePhoto: () -> Unit,
    onRemoveExtraPhoto: (String) -> Unit,
    onToggleRecording: () -> Unit,
    onToggleAudioPreview: () -> Unit,
    onReminderEnabledChange: (Boolean) -> Unit,
    onReminderTimeChange: (String) -> Unit,
) {
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        EntryType.values().forEach { type ->
            FilterChip(
                selected = state.entryType == type,
                onClick = { onTypeChange(type) },
                label = { Text(type.label()) },
            )
        }
    }

    OutlinedTextField(
        value = state.title,
        onValueChange = onTitleChange,
        label = { Text(if (state.entryType == EntryType.PHOTO) "Descripción" else "Título") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )

    when (state.entryType) {
        EntryType.TEXT -> OutlinedTextField(
            value = state.content,
            onValueChange = onContentChange,
            label = { Text("Escribe sobre tu día") },
            minLines = 4,
            modifier = Modifier.fillMaxWidth(),
        )
        EntryType.PHOTO -> {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onTakePhoto) {
                    Text(if (state.capturedPhotoUri == null) "Tomar foto" else "+ Agregar otra foto")
                }
                OutlinedButton(onClick = onToggleRecording) {
                    Text(if (state.isRecording) "Detener voz" else "+ Nota de voz")
                }
            }
            if (state.capturedPhotoUri != null) {
                val allPhotos = listOf(state.capturedPhotoUri) + state.additionalPhotoUris
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allPhotos.forEachIndexed { idx, uri ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            AsyncImage(
                                model = uri,
                                contentDescription = state.title.ifBlank { "Vista previa ${idx + 1}" },
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(width = 180.dp, height = 140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                            if (idx > 0) {
                                TextButton(onClick = { onRemoveExtraPhoto(uri) }) {
                                    Text("Quitar")
                                }
                            }
                        }
                    }
                }
                Text("Fotos listas (${allPhotos.size})", style = MaterialTheme.typography.bodyMedium)
                state.photoLocation?.let { location ->
                    val place = location.locationName
                        ?: "%.4f, %.4f".format(location.latitude, location.longitude)
                    Text("📍 $place", style = MaterialTheme.typography.bodySmall)
                }
            }
            state.recording?.let {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text("Audio adjunto: ${it.durationSeconds}s", style = MaterialTheme.typography.bodyMedium)
                    OutlinedButton(onClick = onToggleAudioPreview) {
                        Text(if (state.isPlayingPreview) "Detener" else "Escuchar")
                    }
                }
            }
        }
        EntryType.AUDIO -> {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onToggleRecording) {
                    Text(if (state.isRecording) "Detener grabación" else "Grabar nota de voz")
                }
                if (state.recording != null) {
                    OutlinedButton(onClick = onToggleAudioPreview) {
                        Text(if (state.isPlayingPreview) "Detener" else "Escuchar")
                    }
                }
            }
            state.recording?.let {
                Text("Grabado ${it.durationSeconds}s", style = MaterialTheme.typography.bodyMedium)
            }
        }
        EntryType.REMINDER -> {
            OutlinedTextField(
                value = state.reminderTime,
                onValueChange = onReminderTimeChange,
                label = { Text("Hora (HH:mm)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("Notificarme")
                Switch(checked = state.isReminderEnabled, onCheckedChange = onReminderEnabledChange)
            }
        }
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text("Compartir con familia")
            Text(
                text = if (state.isSharedWithFamily) "Compartido con familia" else "Solo yo",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Switch(
            checked = state.isSharedWithFamily,
            onCheckedChange = onSharedChange,
            enabled = state.familyId != null,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskForm(
    state: EntryEditorUIState,
    onTitleChange: (String) -> Unit,
    onAssigneeChange: (String) -> Unit,
    onDueTimeChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = state.title,
        onValueChange = onTitleChange,
        label = { Text("Tarea") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
    Text("Asignar a", style = MaterialTheme.typography.titleSmall)
    Row(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        state.members.forEach { member ->
            FilterChip(
                selected = state.assigneeId == member.userId,
                onClick = { onAssigneeChange(member.userId) },
                label = { Text(member.displayName) },
            )
        }
    }
    OutlinedTextField(
        value = state.taskDueTime,
        onValueChange = onDueTimeChange,
        label = { Text("Vence hoy a las (HH:mm, opcional)") },
        singleLine = true,
        modifier = Modifier.fillMaxWidth(),
    )
}

private fun EntryType.label(): String = when (this) {
    EntryType.TEXT -> "Texto"
    EntryType.PHOTO -> "Foto"
    EntryType.AUDIO -> "Voz"
    EntryType.REMINDER -> "Recordatorio"
}

private fun hasPermission(context: Context, permission: String): Boolean =
    ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

// Matches the FileProvider declared in AndroidManifest.xml and res/xml/file_paths.xml.
private fun createPhotoUri(context: Context): Uri {
    val dir = File(context.cacheDir, "photos").apply { mkdirs() }
    val file = File(dir, "IMG_${System.currentTimeMillis()}.jpg")
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
}

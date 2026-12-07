package com.dailyshare.app.features.entry_editor.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.core.hardware.audio.domain.usecases.PlayAudioUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.ReleaseAudioResourcesUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.StartAudioRecordingUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.StopAudioPlaybackUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.StopAudioRecordingUseCase
import com.dailyshare.app.core.hardware.camera.domain.usecases.CapturePhotoWithLocationUseCase
import com.dailyshare.app.core.hardware.camera.domain.usecases.CreatePhotoUriUseCase
import com.dailyshare.app.features.entry_editor.domain.entities.EntryDraft
import com.dailyshare.app.features.entry_editor.domain.entities.EntryType
import com.dailyshare.app.features.entry_editor.domain.entities.EntryVisibility
import com.dailyshare.app.features.entry_editor.domain.entities.MediaAttachment
import com.dailyshare.app.features.entry_editor.domain.entities.MediaKind
import com.dailyshare.app.features.entry_editor.domain.usecases.AssignFamilyTaskUseCase
import com.dailyshare.app.features.entry_editor.domain.usecases.SaveEntryUseCase
import com.dailyshare.app.features.entry_editor.domain.util.IsoDateTime
import com.dailyshare.app.features.entry_editor.presentation.screens.EditorMode
import com.dailyshare.app.features.entry_editor.presentation.screens.EntryEditorUIState
import com.dailyshare.app.features.family_group.domain.usecases.GetActiveFamilyIdUseCase
import com.dailyshare.app.features.family_group.domain.usecases.GetFamilyUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EntryEditorViewModel @Inject constructor(
    private val createPhotoUri: CreatePhotoUriUseCase,
    private val capturePhotoWithLocation: CapturePhotoWithLocationUseCase,
    private val startAudioRecording: StartAudioRecordingUseCase,
    private val stopAudioRecording: StopAudioRecordingUseCase,
    private val playAudio: PlayAudioUseCase,
    private val stopAudioPlayback: StopAudioPlaybackUseCase,
    private val releaseAudioResources: ReleaseAudioResourcesUseCase,
    private val saveEntry: SaveEntryUseCase,
    private val assignFamilyTask: AssignFamilyTaskUseCase,
    private val getActiveFamilyId: GetActiveFamilyIdUseCase,
    private val getFamily: GetFamilyUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryEditorUIState())
    val uiState: StateFlow<EntryEditorUIState> = _uiState.asStateFlow()

    private val _events = Channel<EntryEditorEvent>(Channel.BUFFERED)
    val events: Flow<EntryEditorEvent> = _events.receiveAsFlow()

    private var modeInitialized = false

    init {
        loadFamilyContext()
    }

    /** [shareWithFamily] preselects "Grupo Familiar" when the editor is opened from the Family section. */
    fun initMode(isTaskMode: Boolean, shareWithFamily: Boolean = false) {
        if (modeInitialized) return
        modeInitialized = true
        _uiState.update {
            it.copy(
                mode = if (isTaskMode) EditorMode.TASK else EditorMode.ENTRY,
                isSharedWithFamily = it.isSharedWithFamily || shareWithFamily || isTaskMode,
            )
        }
    }

    fun createPhotoOutputUri(): String = createPhotoUri()

    fun onModeChange(mode: EditorMode) = _uiState.update { it.copy(mode = mode) }
    fun onTypeChange(type: EntryType) = _uiState.update { it.copy(entryType = type) }
    fun onTitleChange(value: String) = _uiState.update { it.copy(title = value) }
    fun onContentChange(value: String) = _uiState.update { it.copy(content = value) }
    fun onSharedChange(shared: Boolean) = _uiState.update { it.copy(isSharedWithFamily = shared) }
    fun onReminderEnabledChange(enabled: Boolean) = _uiState.update { it.copy(isReminderEnabled = enabled) }
    fun onReminderTimeChange(value: String) = _uiState.update { it.copy(reminderTime = value) }
    fun onAssigneeChange(userId: String) = _uiState.update { it.copy(assigneeId = userId) }
    fun onTaskDueTimeChange(value: String) = _uiState.update { it.copy(taskDueTime = value) }

    fun showMessage(text: String) {
        _events.trySend(EntryEditorEvent.Message(text))
    }

    // The screen launches the system camera; CameraRepository creates the URI and attaches GPS.
    fun onPhotoCaptured(uri: String) {
        val currentPrimary = _uiState.value.capturedPhotoUri
        if (currentPrimary == null) {
            _uiState.update {
                it.copy(capturedPhotoUri = uri, photoCapturedAtIso = IsoDateTime.now(), photoLocation = null)
            }
            viewModelScope.launch {
                val capture = capturePhotoWithLocation(uri).getOrNull()
                _uiState.update {
                    if (it.capturedPhotoUri == uri) {
                        it.copy(
                            photoCapturedAtIso = capture?.capturedAtIso ?: it.photoCapturedAtIso,
                            photoLocation = capture?.location
                        )
                    } else it
                }
            }
        } else {
            _uiState.update {
                it.copy(additionalPhotoUris = it.additionalPhotoUris + uri)
            }
        }
    }

    fun onRemoveAdditionalPhoto(uri: String) {
        _uiState.update { it.copy(additionalPhotoUris = it.additionalPhotoUris - uri) }
    }

    fun onToggleAudioPreview() {
        val rec = _uiState.value.recording ?: return
        viewModelScope.launch {
            if (_uiState.value.isPlayingPreview) {
                stopAudioPlayback()
                _uiState.update { it.copy(isPlayingPreview = false) }
            } else {
                _uiState.update { it.copy(isPlayingPreview = true) }
                playAudio(rec.localUri)
                    .onFailure {
                        _uiState.update { s -> s.copy(isPlayingPreview = false) }
                        showMessage(it.message ?: GENERIC_ERROR)
                    }
            }
        }
    }

    fun onToggleRecording() {
        viewModelScope.launch {
            if (_uiState.value.isRecording) {
                stopAudioRecording().fold(
                    onSuccess = { rec -> _uiState.update { it.copy(isRecording = false, recording = rec) } },
                    onFailure = {
                        _uiState.update { s -> s.copy(isRecording = false) }
                        showMessage(it.message ?: GENERIC_ERROR)
                    },
                )
            } else {
                startAudioRecording().fold(
                    onSuccess = { _uiState.update { it.copy(isRecording = true, recording = null) } },
                    onFailure = { showMessage(it.message ?: GENERIC_ERROR) },
                )
            }
        }
    }

    fun onSave() {
        val state = _uiState.value
        if (state.isSaving) return
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            val result = when (state.mode) {
                EditorMode.TASK -> saveTask(state)
                EditorMode.ENTRY -> saveEntryDraft(state).map { }
            }
            _uiState.update { it.copy(isSaving = false) }
            result.fold(
                onSuccess = { _events.trySend(EntryEditorEvent.Saved) },
                onFailure = { showMessage(it.message ?: GENERIC_ERROR) },
            )
        }
    }

    private suspend fun saveTask(state: EntryEditorUIState): Result<Unit> {
        val familyId = state.familyId
            ?: return Result.failure(IllegalStateException("Aún no perteneces a un grupo familiar"))
        val assigneeId = state.assigneeId
            ?: return Result.failure(IllegalArgumentException("Elige a quién asignar la tarea"))
        return assignFamilyTask(familyId, state.title, assigneeId, state.taskDueTime)
    }

    private suspend fun saveEntryDraft(state: EntryEditorUIState): Result<String> {
        val type = effectiveType(state)
        val reminderTime = IsoDateTime.normalizeTime(state.reminderTime)
        val occurredAt = when (type) {
            EntryType.REMINDER -> IsoDateTime.todayAt(state.reminderTime)
            EntryType.PHOTO -> state.photoCapturedAtIso ?: IsoDateTime.now()
            else -> IsoDateTime.now()
        } ?: return Result.failure(IllegalArgumentException("Hora de recordatorio inválida (usa HH:mm)"))

        // Every photo and the voice note travel with the post, whatever type was picked last
        // (before, photos taken for an audio post were silently dropped).
        val photos = if (type == EntryType.REMINDER) emptyList() else photoAttachments(state)
        val audio = if (type == EntryType.REMINDER) null else audioAttachment(state)
        val media = if (type == EntryType.AUDIO) audio else photos.firstOrNull()
        val extraMedia = (photos + listOfNotNull(audio)).filterNot { it === media }

        return saveEntry(
            EntryDraft(
                type = type,
                title = state.title,
                content = state.content.ifBlank { null },
                visibility = if (state.isSharedWithFamily) {
                    EntryVisibility.FAMILY_SHARED
                } else {
                    EntryVisibility.ONLY_ME
                },
                familyId = state.familyId,
                occurredAtIso = occurredAt,
                media = media,
                extraMedia = extraMedia,
                reminderEnabled = state.isReminderEnabled,
                reminderTime = reminderTime,
            ),
        )
    }

    /** Picks the post type from what was actually captured, so media is never lost. */
    private fun effectiveType(state: EntryEditorUIState): EntryType {
        val hasPhoto = state.capturedPhotoUri != null
        val hasAudio = state.recording != null
        return when (state.entryType) {
            EntryType.REMINDER -> EntryType.REMINDER
            EntryType.AUDIO -> when {
                hasAudio -> EntryType.AUDIO
                hasPhoto -> EntryType.PHOTO
                else -> EntryType.AUDIO
            }
            EntryType.PHOTO -> if (!hasPhoto && hasAudio) EntryType.AUDIO else EntryType.PHOTO
            EntryType.TEXT -> when {
                hasPhoto -> EntryType.PHOTO
                hasAudio -> EntryType.AUDIO
                else -> EntryType.TEXT
            }
        }
    }

    private fun photoAttachments(state: EntryEditorUIState): List<MediaAttachment> =
        (listOfNotNull(state.capturedPhotoUri) + state.additionalPhotoUris).map { uri ->
            MediaAttachment(kind = MediaKind.PHOTO, localUri = uri, location = state.photoLocation)
        }

    private fun audioAttachment(state: EntryEditorUIState): MediaAttachment? =
        state.recording?.let {
            MediaAttachment(
                kind = MediaKind.AUDIO,
                localUri = it.localUri,
                durationSeconds = it.durationSeconds,
                waveformData = it.waveformData,
            )
        }

    // Without a family the editor still works, but sharing and tasks are unavailable.
    private fun loadFamilyContext() {
        viewModelScope.launch {
            val familyId = getActiveFamilyId().getOrNull() ?: return@launch
            val members = getFamily(familyId).getOrNull()?.members.orEmpty()
            _uiState.update { it.copy(familyId = familyId, members = members) }
        }
    }

    override fun onCleared() {
        super.onCleared()
        releaseAudioResources()
    }

    private companion object {
        const val GENERIC_ERROR = "Ocurrió un error inesperado"
    }
}

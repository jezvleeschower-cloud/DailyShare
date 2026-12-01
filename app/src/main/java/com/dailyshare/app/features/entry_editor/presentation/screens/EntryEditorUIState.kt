package com.dailyshare.app.features.entry_editor.presentation.screens

import com.dailyshare.app.core.hardware.audio.domain.model.AudioRecordingModel
import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel
import com.dailyshare.app.features.entry_editor.domain.entities.EntryType
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember

enum class EditorMode { ENTRY, TASK }

data class EntryEditorUIState(
    val mode: EditorMode = EditorMode.ENTRY,
    val entryType: EntryType = EntryType.TEXT,
    val title: String = "",
    val content: String = "",
    // Privacy by default: entries start as Only Me.
    val isSharedWithFamily: Boolean = false,
    val capturedPhotoUri: String? = null,
    val additionalPhotoUris: List<String> = emptyList(),
    val photoCapturedAtIso: String? = null,
    val photoLocation: LocationModel? = null,
    val isRecording: Boolean = false,
    val isPlayingPreview: Boolean = false,
    val recording: AudioRecordingModel? = null,
    val isReminderEnabled: Boolean = true,
    val reminderTime: String = "20:00",
    val familyId: String? = null,
    val members: List<FamilyMember> = emptyList(),
    val assigneeId: String? = null,
    val taskDueTime: String = "",
    val isSaving: Boolean = false,
)

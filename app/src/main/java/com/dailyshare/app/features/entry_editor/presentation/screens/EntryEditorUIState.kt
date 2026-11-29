package com.dailyshare.app.features.entry_editor.presentation.screens

import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel

data class EntryEditorUIState(
    val title: String = "",
    val content: String = "",
    val isSharedWithFamily: Boolean = false,
    val capturedPhotoUri: String? = null,
    val photoLocation: LocationModel? = null,
    val isReminderEnabled: Boolean = false
)

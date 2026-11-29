package com.dailyshare.app.features.entry_editor.presentation.viewmodels

import androidx.lifecycle.ViewModel
import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import com.dailyshare.app.core.hardware.camera.domain.CameraRepository
import com.dailyshare.app.features.entry_editor.presentation.screens.EntryEditorUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject

@HiltViewModel
class EntryEditorViewModel @Inject constructor(
    private val cameraRepository: CameraRepository,
    private val audioRepository: AudioRepository
) : ViewModel() {
    private val _uiState = MutableStateFlow(EntryEditorUIState())
    val uiState: StateFlow<EntryEditorUIState> = _uiState.asStateFlow()
}

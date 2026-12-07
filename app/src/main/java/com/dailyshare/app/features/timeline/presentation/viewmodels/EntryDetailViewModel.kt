package com.dailyshare.app.features.timeline.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.core.hardware.audio.domain.usecases.ObserveAudioPlayingUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.PlayAudioUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.ReleaseAudioResourcesUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.StopAudioPlaybackUseCase
import com.dailyshare.app.features.auth.domain.usecases.GetCurrentUserNameUseCase
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.usecases.DeleteEntryUseCase
import com.dailyshare.app.features.timeline.domain.usecases.GetEntryDetailUseCase
import com.dailyshare.app.features.timeline.domain.usecases.UpdateEntryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class EntryDetailUIState(
    val entry: TimelineEntry? = null,
    val authorName: String = "",
    val isLoading: Boolean = false,
    val isPlayingAudio: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class EntryDetailViewModel @Inject constructor(
    private val getEntryDetailUseCase: GetEntryDetailUseCase,
    private val updateEntryUseCase: UpdateEntryUseCase,
    private val deleteEntryUseCase: DeleteEntryUseCase,
    private val observeAudioPlayingUseCase: ObserveAudioPlayingUseCase,
    private val playAudioUseCase: PlayAudioUseCase,
    private val stopAudioPlaybackUseCase: StopAudioPlaybackUseCase,
    private val releaseAudioResourcesUseCase: ReleaseAudioResourcesUseCase,
    getCurrentUserNameUseCase: GetCurrentUserNameUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(EntryDetailUIState(authorName = getCurrentUserNameUseCase()))
    val uiState: StateFlow<EntryDetailUIState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            observeAudioPlayingUseCase().collect { playing ->
                _uiState.update { it.copy(isPlayingAudio = playing) }
            }
        }
    }

    fun load(entryId: String) {
        if (entryId.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            getEntryDetailUseCase(entryId)
                .onSuccess { entry ->
                    _uiState.update { it.copy(isLoading = false, entry = entry) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "No se pudo cargar la publicación."
                        )
                    }
                }
        }
    }

    fun toggleAudioPlayback(customUrl: String? = null) {
        val entry = _uiState.value.entry ?: return
        val url = customUrl ?: entry.mediaItems.firstOrNull { it.mediaType == "audio" }?.url ?: entry.mediaUrl ?: return
        viewModelScope.launch {
            if (_uiState.value.isPlayingAudio) {
                stopAudioPlaybackUseCase()
            } else {
                _uiState.update { it.copy(errorMessage = null) }
                playAudioUseCase(url)
                    .onFailure { err ->
                        _uiState.update {
                            it.copy(errorMessage = err.message ?: "No se pudo reproducir el audio.")
                        }
                    }
            }
        }
    }

    fun updateEntry(entryId: String, title: String, content: String?, visibility: String, onDone: () -> Unit) {
        if (_uiState.value.isLoading) return
        if (title.isBlank()) {
            _uiState.update { it.copy(errorMessage = "El título no puede estar vacío.") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            updateEntryUseCase(entryId, title.trim(), content, visibility)
                .onSuccess {
                    load(entryId)
                    onDone()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    fun deleteEntry(entryId: String, onDone: () -> Unit) {
        if (_uiState.value.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            deleteEntryUseCase(entryId)
                .onSuccess { onDone() }
                .onFailure { error ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = error.message) }
                }
        }
    }

    override fun onCleared() {
        super.onCleared()
        releaseAudioResourcesUseCase()
    }
}

package com.dailyshare.app.features.contact.presentation.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dailyshare.app.features.contact.domain.usecases.SendContactUseCase
import com.dailyshare.app.features.contact.presentation.screens.ContactUIState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ContactViewModel @Inject constructor(
    private val sendContactUseCase: SendContactUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactUIState())
    val uiState: StateFlow<ContactUIState> = _uiState.asStateFlow()

    fun onNameChange(value: String) = _uiState.update { it.copy(name = value, errorMessage = null, isSent = false) }
    fun onEmailChange(value: String) = _uiState.update { it.copy(email = value, errorMessage = null, isSent = false) }
    fun onSubjectChange(value: String) = _uiState.update { it.copy(subject = value, errorMessage = null, isSent = false) }
    fun onMessageChange(value: String) = _uiState.update { it.copy(message = value, errorMessage = null, isSent = false) }

    fun send() {
        val current = _uiState.value
        if (current.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, isSent = false) }
            sendContactUseCase(current.name, current.email, current.subject, current.message)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            isSent = true,
                            subject = "",
                            message = ""
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Could not send message."
                        )
                    }
                }
        }
    }
}

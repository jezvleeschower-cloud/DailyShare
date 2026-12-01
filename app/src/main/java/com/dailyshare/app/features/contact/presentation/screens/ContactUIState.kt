package com.dailyshare.app.features.contact.presentation.screens

data class ContactUIState(
    val name: String = "",
    val email: String = "",
    val subject: String = "",
    val message: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val isSent: Boolean = false
)

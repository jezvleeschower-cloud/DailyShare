package com.dailyshare.app.features.auth.presentation.screens

import com.dailyshare.app.features.auth.domain.entities.UserSession

data class AuthUIState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val acceptedTerms: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val session: UserSession? = null
) {
    val isAuthenticated: Boolean get() = session != null
}

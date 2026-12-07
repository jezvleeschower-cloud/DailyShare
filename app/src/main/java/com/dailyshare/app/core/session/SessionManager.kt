package com.dailyshare.app.core.session

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

interface SessionManager {
    val unauthorizedEvents: SharedFlow<Unit>
    fun saveSession(userId: String, email: String, displayName: String, token: String, role: String = "member")
    fun updateRole(role: String)
    fun getToken(): String?
    fun getUserId(): String?
    fun getDisplayName(): String?
    fun getRole(): String?
    fun isLoggedIn(): Boolean
    fun clearSession()
    fun notifyUnauthorized()
}

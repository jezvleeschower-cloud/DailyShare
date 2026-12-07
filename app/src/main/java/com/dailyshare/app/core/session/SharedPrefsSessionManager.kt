package com.dailyshare.app.core.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SharedPrefsSessionManager @Inject constructor(
    @ApplicationContext context: Context
) : SessionManager {

    private val prefs = context.getSharedPreferences("dailyshare_session", Context.MODE_PRIVATE)
    private val _unauthorizedEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    override val unauthorizedEvents: SharedFlow<Unit> = _unauthorizedEvents.asSharedFlow()

    override fun saveSession(
        userId: String,
        email: String,
        displayName: String,
        token: String,
        role: String
    ) {
        prefs.edit()
            .putString(KEY_USER_ID, userId)
            .putString(KEY_EMAIL, email)
            .putString(KEY_DISPLAY_NAME, displayName)
            .putString(KEY_TOKEN, token)
            .putString(KEY_ROLE, role)
            .apply()
    }

    override fun updateRole(role: String) {
        prefs.edit().putString(KEY_ROLE, role).apply()
    }

    override fun getToken(): String? = prefs.getString(KEY_TOKEN, null)

    override fun getUserId(): String? = prefs.getString(KEY_USER_ID, null)

    override fun getDisplayName(): String? = prefs.getString(KEY_DISPLAY_NAME, null)

    override fun getRole(): String? = prefs.getString(KEY_ROLE, null)

    override fun isLoggedIn(): Boolean = !getToken().isNullOrBlank()

    override fun clearSession() {
        prefs.edit().clear().apply()
    }

    override fun notifyUnauthorized() {
        clearSession()
        _unauthorizedEvents.tryEmit(Unit)
    }

    private companion object {
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_DISPLAY_NAME = "display_name"
        const val KEY_TOKEN = "access_token"
        const val KEY_ROLE = "role"
    }
}

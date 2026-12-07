package com.dailyshare.app.core.hardware.notifications.data

import android.content.Context
import com.dailyshare.app.core.hardware.notifications.domain.FcmTokenRepository
import com.dailyshare.app.core.session.SessionManager
import com.google.firebase.FirebaseApp
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.suspendCancellableCoroutine
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class FcmTokenRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val fcmTokenApi: FcmTokenApi,
    private val sessionManager: SessionManager
) : FcmTokenRepository {

    override suspend fun registerToken(token: String) {
        if (!sessionManager.isLoggedIn() || token.isBlank()) return
        runCatching {
            fcmTokenApi.registerFcmToken(FcmTokenRequestDto(token))
        }
    }

    override suspend fun syncCurrentTokenIfLoggedIn() {
        if (!sessionManager.isLoggedIn()) return
        if (FirebaseApp.getApps(context).isEmpty()) return

        val token = fetchCurrentToken() ?: return
        registerToken(token)
    }

    override suspend fun unregisterCurrentToken() {
        if (!sessionManager.isLoggedIn()) return
        if (FirebaseApp.getApps(context).isEmpty()) return

        val token = fetchCurrentToken() ?: return
        runCatching {
            fcmTokenApi.unregisterFcmToken(token)
        }
    }

    private suspend fun fetchCurrentToken(): String? = suspendCancellableCoroutine { cont ->
        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                if (cont.isActive) cont.resume(token)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }
}

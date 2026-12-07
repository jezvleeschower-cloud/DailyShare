package com.dailyshare.app.core.session

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Remembers each family's invite code on this device. The server returns the code when the
 * family is created; keeping it here lets the leader show it later even if GET /families/{id}
 * doesn't include it. Kept apart from the session prefs so logging out doesn't erase it.
 */
@Singleton
class InviteCodeStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("dailyshare_invite_codes", Context.MODE_PRIVATE)

    fun save(familyId: String, code: String?) {
        if (code.isNullOrBlank()) return
        prefs.edit().putString(familyId, code.trim().uppercase()).apply()
    }

    fun get(familyId: String): String? = prefs.getString(familyId, null)
}

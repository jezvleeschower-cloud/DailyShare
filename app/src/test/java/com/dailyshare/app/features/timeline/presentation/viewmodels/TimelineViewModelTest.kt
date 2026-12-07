package com.dailyshare.app.features.timeline.presentation.viewmodels

import com.dailyshare.app.core.hardware.notifications.domain.FcmTokenRepository
import com.dailyshare.app.core.hardware.notifications.domain.usecases.UnregisterFcmTokenUseCase
import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import com.dailyshare.app.features.auth.domain.usecases.GetCurrentUserNameUseCase
import com.dailyshare.app.features.auth.domain.usecases.LogoutUseCase
import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import com.dailyshare.app.features.timeline.domain.usecases.ClearTimelineCacheUseCase
import com.dailyshare.app.features.timeline.domain.usecases.GetTimelineEntriesUseCase
import com.dailyshare.app.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeTimelineRepoForVm(
    private val shouldFail: Boolean = false
) : TimelineRepository {
    var cacheCleared = false
    var lastRequestedDate: String? = null

    override suspend fun getEntriesByDate(date: String): Result<List<TimelineEntry>> {
        lastRequestedDate = date
        return if (shouldFail) {
            Result.failure(RuntimeException("Sin conexión"))
        } else {
            Result.success(
                listOf(
                    TimelineEntry(
                        id = "e1",
                        type = EntryType.TEXT,
                        title = "Morning Pages",
                        content = "Hola",
                        visibility = VisibilityLevel.ONLY_ME,
                        occurredAt = "${date}T08:00:00Z"
                    )
                )
            )
        }
    }

    override suspend fun getEntryById(entryId: String): Result<TimelineEntry> =
        Result.failure(UnsupportedOperationException())

    override suspend fun updateEntry(entryId: String, title: String, content: String?, visibility: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun deleteEntry(entryId: String): Result<Unit> = Result.success(Unit)

    override suspend fun clearLocalCache() {
        cacheCleared = true
    }
}

private class FakeAuthRepoForTimeline : AuthRepository {
    var loggedOut = false
    override suspend fun signIn(email: String, password: String): Result<UserSession> = Result.failure(UnsupportedOperationException())
    override suspend fun register(email: String, password: String, displayName: String, role: String): Result<UserSession> = Result.failure(UnsupportedOperationException())
    override fun logout() {
        loggedOut = true
    }
}

private class FakeFcmRepoForTimeline : FcmTokenRepository {
    var unregistered = false
    override suspend fun registerToken(token: String) = Unit
    override suspend fun syncCurrentTokenIfLoggedIn() = Unit
    override suspend fun unregisterCurrentToken() {
        unregistered = true
    }
}

class TimelineViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `init loads timeline entries and selectDate reloads`() {
        val repo = FakeTimelineRepoForVm()
        val fcmRepo = FakeFcmRepoForTimeline()
        val authRepo = FakeAuthRepoForTimeline()
        val vm = TimelineViewModel(
            getTimelineEntriesUseCase = GetTimelineEntriesUseCase(repo),
            clearTimelineCacheUseCase = ClearTimelineCacheUseCase(repo),
            logoutUseCase = LogoutUseCase(authRepo, UnregisterFcmTokenUseCase(fcmRepo)),
            getCurrentUserNameUseCase = GetCurrentUserNameUseCase(authRepo)
        )

        assertEquals(1, vm.uiState.value.entries.size)
        assertNull(vm.uiState.value.errorMessage)

        vm.selectDate("2026-11-30")
        assertEquals("2026-11-30", repo.lastRequestedDate)
        assertEquals("2026-11-30", vm.uiState.value.selectedDate)
    }

    @Test
    fun `logout clears cache, unregisters fcm token and clears session`() {
        val repo = FakeTimelineRepoForVm()
        val fcmRepo = FakeFcmRepoForTimeline()
        val authRepo = FakeAuthRepoForTimeline()
        val vm = TimelineViewModel(
            getTimelineEntriesUseCase = GetTimelineEntriesUseCase(repo),
            clearTimelineCacheUseCase = ClearTimelineCacheUseCase(repo),
            logoutUseCase = LogoutUseCase(authRepo, UnregisterFcmTokenUseCase(fcmRepo)),
            getCurrentUserNameUseCase = GetCurrentUserNameUseCase(authRepo)
        )

        var completed = false
        vm.logout { completed = true }

        assertTrue(repo.cacheCleared)
        assertTrue(fcmRepo.unregistered)
        assertTrue(authRepo.loggedOut)
        assertTrue(completed)
    }

    @Test
    fun `failure sets errorMessage in uiState`() {
        val repo = FakeTimelineRepoForVm(shouldFail = true)
        val fcmRepo = FakeFcmRepoForTimeline()
        val authRepo = FakeAuthRepoForTimeline()
        val vm = TimelineViewModel(
            getTimelineEntriesUseCase = GetTimelineEntriesUseCase(repo),
            clearTimelineCacheUseCase = ClearTimelineCacheUseCase(repo),
            logoutUseCase = LogoutUseCase(authRepo, UnregisterFcmTokenUseCase(fcmRepo)),
            getCurrentUserNameUseCase = GetCurrentUserNameUseCase(authRepo)
        )

        assertEquals("Sin conexión", vm.uiState.value.errorMessage)
        assertTrue(vm.uiState.value.entries.isEmpty())
    }
}

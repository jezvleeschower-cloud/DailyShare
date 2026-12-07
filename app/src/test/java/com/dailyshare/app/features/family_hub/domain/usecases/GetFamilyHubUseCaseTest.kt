package com.dailyshare.app.features.family_hub.domain.usecases

import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.entities.HubEntry
import com.dailyshare.app.features.family_hub.domain.entities.HubEntryType
import com.dailyshare.app.features.family_hub.domain.entities.HubUser
import com.dailyshare.app.features.family_hub.domain.entities.HubVisibility
import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class GetFamilyHubUseCaseTest {

    private fun entry(id: String, occurredAt: String?) = HubEntry(
        id = id,
        author = HubUser("u1", "Elena"),
        type = HubEntryType.TEXT,
        title = id,
        visibility = HubVisibility.FAMILY_SHARED,
        occurredAt = occurredAt,
        mediaUrl = null,
        location = null,
        isPrivate = false,
    )

    private class Repo(private val entries: List<HubEntry>) : FamilyHubRepository {
        override suspend fun getHub(familyId: String, date: String, memberId: String?) =
            Result.success(FamilyHub(date, entries.size, false, emptyList(), entries))
        override suspend fun createTask(familyId: String, title: String, assignedToUserId: String, dueAt: String?) =
            Result.success(Unit)
        override suspend fun setTaskCompleted(familyId: String, taskId: String, completed: Boolean) =
            Result.success(Unit)
    }

    @Test
    fun `entries come newest first and undated ones go last`() = runBlocking {
        val repo = Repo(
            listOf(
                entry("morning", "2026-12-06T08:00:00Z"),
                entry("undated", null),
                entry("night", "2026-12-06T21:30:00Z"),
                entry("noon", "2026-12-06T12:15:00"),
                entry("broken", "no-es-fecha"),
            )
        )
        val hub = GetFamilyHubUseCase(repo)("fam", "2026-12-06").getOrThrow()
        assertEquals(listOf("night", "noon", "morning"), hub.entries.take(3).map { it.id })
        assertEquals(setOf("undated", "broken"), hub.entries.drop(3).map { it.id }.toSet())
    }
}

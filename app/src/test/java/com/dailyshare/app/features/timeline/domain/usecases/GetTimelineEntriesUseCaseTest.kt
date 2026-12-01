package com.dailyshare.app.features.timeline.domain.usecases

import com.dailyshare.app.features.timeline.domain.entities.EntryType
import com.dailyshare.app.features.timeline.domain.entities.TimelineEntry
import com.dailyshare.app.features.timeline.domain.entities.VisibilityLevel
import com.dailyshare.app.features.timeline.domain.repositories.TimelineRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeTimelineRepository(
    private val entries: List<TimelineEntry> = emptyList(),
    private val shouldFail: Boolean = false
) : TimelineRepository {
    override suspend fun getEntriesByDate(date: String): Result<List<TimelineEntry>> {
        return if (shouldFail) {
            Result.failure(Exception("Network error"))
        } else {
            Result.success(entries)
        }
    }

    override suspend fun getEntryById(entryId: String): Result<TimelineEntry> =
        Result.success(fakeEntry(id = entryId))

    override suspend fun updateEntry(entryId: String, title: String, content: String?, visibility: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun deleteEntry(entryId: String): Result<Unit> =
        Result.success(Unit)

    override suspend fun clearLocalCache() = Unit
}

private fun fakeEntry(
    id: String = "e1",
    type: EntryType = EntryType.TEXT,
    visibility: VisibilityLevel = VisibilityLevel.ONLY_ME
) = TimelineEntry(
    id = id,
    type = type,
    title = "Test Entry",
    content = "Test content",
    visibility = visibility,
    occurredAt = "2026-11-25T08:15:00-06:00"
)

class GetTimelineEntriesUseCaseTest {
    @Test
    fun `returns entries for given date`() = runBlocking {
        val entries = listOf(fakeEntry("e1"), fakeEntry("e2", EntryType.PHOTO))
        val useCase = GetTimelineEntriesUseCase(FakeTimelineRepository(entries))

        val result = useCase("2026-11-25")

        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        assertEquals("e1", result.getOrNull()?.first()?.id)
    }

    @Test
    fun `returns empty list when no entries exist`() = runBlocking {
        val useCase = GetTimelineEntriesUseCase(FakeTimelineRepository())

        val result = useCase("2026-11-25")

        assertTrue(result.isSuccess)
        assertTrue(result.getOrNull().isNullOrEmpty())
    }

    @Test
    fun `propagates repository failure`() = runBlocking {
        val useCase = GetTimelineEntriesUseCase(FakeTimelineRepository(shouldFail = true))

        val result = useCase("2026-11-25")

        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `returns entries with correct visibility mapping`() = runBlocking {
        val entries = listOf(
            fakeEntry("e1", visibility = VisibilityLevel.ONLY_ME),
            fakeEntry("e2", visibility = VisibilityLevel.FAMILY_SHARED)
        )
        val useCase = GetTimelineEntriesUseCase(FakeTimelineRepository(entries))

        val result = useCase("2026-11-25")

        assertTrue(result.isSuccess)
        assertEquals(VisibilityLevel.ONLY_ME, result.getOrNull()?.get(0)?.visibility)
        assertEquals(VisibilityLevel.FAMILY_SHARED, result.getOrNull()?.get(1)?.visibility)
    }
}

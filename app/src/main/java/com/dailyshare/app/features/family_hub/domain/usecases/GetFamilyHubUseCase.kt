package com.dailyshare.app.features.family_hub.domain.usecases

import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.entities.HubEntry
import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import java.time.Instant
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.ZoneId
import javax.inject.Inject

class GetFamilyHubUseCase @Inject constructor(
    private val repository: FamilyHubRepository,
) {
    suspend operator fun invoke(
        familyId: String,
        date: String,
        memberId: String? = null,
    ): Result<FamilyHub> = repository.getHub(familyId, date, memberId)
        .map { hub -> hub.copy(entries = newestFirst(hub.entries)) }

    // Feed order like Instagram: the most recent post on top; entries without a date go last.
    private fun newestFirst(entries: List<HubEntry>): List<HubEntry> =
        entries.sortedWith(compareByDescending(nullsFirst()) { it.occurredAt?.toInstantOrNull() })

    private fun String.toInstantOrNull(): Instant? =
        runCatching { OffsetDateTime.parse(this).toInstant() }
            .recoverCatching { LocalDateTime.parse(removeSuffix("Z")).atZone(ZoneId.systemDefault()).toInstant() }
            .getOrNull()
}

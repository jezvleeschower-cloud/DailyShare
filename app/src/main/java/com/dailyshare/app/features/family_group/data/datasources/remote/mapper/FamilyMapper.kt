package com.dailyshare.app.features.family_group.data.datasources.remote.mapper

import com.dailyshare.app.features.family_group.data.datasources.remote.models.FamilyDto
import com.dailyshare.app.features.family_group.data.datasources.remote.models.FamilyMemberDto
import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole

fun String.toFamilyRole(): FamilyRole =
    if (equals("leader", ignoreCase = true)) FamilyRole.LEADER else FamilyRole.MEMBER

fun FamilyRole.toApiValue(): String = name.lowercase()

fun FamilyMemberDto.toDomain() = FamilyMember(
    userId = userId,
    displayName = displayName,
    role = role.toFamilyRole(),
    pendingTasksCount = pendingTasksCount,
    isSharingEnabled = isSharingEnabled,
)

fun FamilyDto.toDomain() = Family(
    id = id,
    name = name,
    myRole = myRole.toFamilyRole(),
    members = members.map { it.toDomain() },
    inviteCode = inviteCode?.takeIf { it.isNotBlank() },
)

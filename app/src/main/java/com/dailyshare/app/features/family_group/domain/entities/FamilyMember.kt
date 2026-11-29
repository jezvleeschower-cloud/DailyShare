package com.dailyshare.app.features.family_group.domain.entities

data class FamilyMember(
    val userId: String,
    val displayName: String,
    val role: FamilyRole,
    val pendingTasksCount: Int,
    val isSharingEnabled: Boolean,
)

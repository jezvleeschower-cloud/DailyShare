package com.dailyshare.app.features.family_group.domain.entities

data class Family(
    val id: String,
    val name: String,
    val myRole: FamilyRole,
    val members: List<FamilyMember>,
) {
    val isLeader: Boolean get() = myRole == FamilyRole.LEADER
}

package com.dailyshare.app.features.family_group.domain.entities

data class Family(
    val id: String,
    val name: String,
    val myRole: FamilyRole,
    val members: List<FamilyMember>,
    // Code other people type in "Unirme a una familia". Only leaders share it.
    val inviteCode: String? = null,
) {
    val isLeader: Boolean get() = myRole == FamilyRole.LEADER
}

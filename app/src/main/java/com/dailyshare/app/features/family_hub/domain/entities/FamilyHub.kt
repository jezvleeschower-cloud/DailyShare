package com.dailyshare.app.features.family_hub.domain.entities

data class FamilyHub(
    val date: String,
    val updatesCount: Int,
    val privateHiddenNote: Boolean,
    val tasks: List<HubTask>,
    val entries: List<HubEntry>,
)

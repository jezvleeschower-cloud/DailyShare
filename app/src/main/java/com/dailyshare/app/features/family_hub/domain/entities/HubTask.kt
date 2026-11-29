package com.dailyshare.app.features.family_hub.domain.entities

data class HubTask(
    val id: String,
    val title: String,
    val assignedTo: HubUser,
    val dueAt: String?,
    val isCompleted: Boolean,
)

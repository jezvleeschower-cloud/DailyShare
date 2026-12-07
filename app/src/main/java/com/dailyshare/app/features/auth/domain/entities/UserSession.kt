package com.dailyshare.app.features.auth.domain.entities

data class UserSession(
    val userId: String,
    val email: String,
    val displayName: String,
    val accessToken: String,
    val role: String = "member"
)

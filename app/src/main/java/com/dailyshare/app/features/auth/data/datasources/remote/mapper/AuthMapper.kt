package com.dailyshare.app.features.auth.data.datasources.remote.mapper

import com.dailyshare.app.features.auth.data.datasources.remote.models.AuthResponseDto
import com.dailyshare.app.features.auth.domain.entities.UserSession

fun AuthResponseDto.toDomain(): UserSession = UserSession(
    userId = user.id,
    email = user.email,
    displayName = user.displayName,
    accessToken = accessToken,
    role = user.role ?: "member"
)

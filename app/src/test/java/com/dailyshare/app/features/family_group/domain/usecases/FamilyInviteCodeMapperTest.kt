package com.dailyshare.app.features.family_group.domain.usecases

import com.dailyshare.app.features.family_group.data.datasources.remote.mapper.toDomain
import com.dailyshare.app.features.family_group.data.datasources.remote.models.FamilyDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FamilyInviteCodeMapperTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `invite code from the server reaches the domain`() {
        val dto = json.decodeFromString<FamilyDto>("""{"id":"f1","name":"Rivera","my_role":"leader","invite_code":"AB12CD"}""")
        assertEquals("AB12CD", dto.toDomain().inviteCode)
    }

    @Test
    fun `missing invite code is null`() {
        val dto = json.decodeFromString<FamilyDto>("""{"id":"f1","name":"Rivera","my_role":"leader"}""")
        assertNull(dto.toDomain().inviteCode)
    }
}

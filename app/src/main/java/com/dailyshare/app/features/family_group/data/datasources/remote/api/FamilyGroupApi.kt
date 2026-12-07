package com.dailyshare.app.features.family_group.data.datasources.remote.api

import com.dailyshare.app.features.family_group.data.datasources.remote.models.FamilyDto
import com.dailyshare.app.features.family_group.data.datasources.remote.models.MeDto
import com.dailyshare.app.features.family_group.data.datasources.remote.models.UpdateMemberRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path

interface FamilyGroupApi {

    @GET("users/me")
    suspend fun getMe(): MeDto

    @GET("families/{familyId}")
    suspend fun getFamily(@Path("familyId") familyId: String): FamilyDto

    @PATCH("families/{familyId}/members/{memberUserId}")
    suspend fun updateMember(
        @Path("familyId") familyId: String,
        @Path("memberUserId") memberUserId: String,
        @Body request: UpdateMemberRequest,
    )
}

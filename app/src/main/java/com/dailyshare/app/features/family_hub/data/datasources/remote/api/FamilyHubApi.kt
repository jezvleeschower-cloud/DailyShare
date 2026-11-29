package com.dailyshare.app.features.family_hub.data.datasources.remote.api

import com.dailyshare.app.features.family_hub.data.datasources.remote.models.CreateTaskRequest
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.HubDto
import com.dailyshare.app.features.family_hub.data.datasources.remote.models.UpdateTaskRequest
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FamilyHubApi {

    // A null member_id is omitted by Retrofit, which the server reads as "All".
    @GET("families/{familyId}/hub")
    suspend fun getHub(
        @Path("familyId") familyId: String,
        @Query("date") date: String,
        @Query("member_id") memberId: String?,
    ): HubDto

    @POST("families/{familyId}/tasks")
    suspend fun createTask(
        @Path("familyId") familyId: String,
        @Body request: CreateTaskRequest,
    )

    @PATCH("families/{familyId}/tasks/{taskId}")
    suspend fun updateTask(
        @Path("familyId") familyId: String,
        @Path("taskId") taskId: String,
        @Body request: UpdateTaskRequest,
    )
}

package com.dailyshare.app.features.timeline.data.datasources.remote.api

import com.dailyshare.app.features.timeline.data.datasources.remote.models.EntryDto
import com.dailyshare.app.features.timeline.data.datasources.remote.models.TimelineResponseDto
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.Path
import retrofit2.http.Query

@Serializable
data class UpdateEntryRequestDto(
    val title: String? = null,
    val content: String? = null,
    val visibility: String? = null
)

interface TimelineApi {
    @GET("entries")
    suspend fun getEntries(@Query("date") date: String): TimelineResponseDto

    @GET("entries/{entryId}")
    suspend fun getEntryDetail(@Path("entryId") entryId: String): EntryDto

    @PATCH("entries/{entryId}")
    suspend fun updateEntry(
        @Path("entryId") entryId: String,
        @Body request: UpdateEntryRequestDto
    )

    @DELETE("entries/{entryId}")
    suspend fun deleteEntry(@Path("entryId") entryId: String)
}

package com.dailyshare.app.features.entry_editor.data.datasources.remote.api

import com.dailyshare.app.features.entry_editor.data.datasources.remote.models.CreateEntryRequest
import com.dailyshare.app.features.entry_editor.data.datasources.remote.models.CreateEntryResponseDto
import com.dailyshare.app.features.entry_editor.data.datasources.remote.models.MediaUploadResponseDto
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.http.Body
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

interface EntryEditorApi {

    // Retrofit skips null @Part values, so optional fields are simply not sent.
    // latitude / longitude / location_name follow the team GPS contract and are
    // not in 03_DOCUMENTACION_API.md yet: confirm the field names with the backend.
    @Multipart
    @POST("media/upload")
    suspend fun uploadMedia(
        @Part file: MultipartBody.Part,
        @Part("media_type") mediaType: RequestBody,
        @Part("duration_seconds") durationSeconds: RequestBody?,
        @Part("waveform_data") waveformData: RequestBody?,
        @Part("latitude") latitude: RequestBody?,
        @Part("longitude") longitude: RequestBody?,
        @Part("location_name") locationName: RequestBody?,
    ): MediaUploadResponseDto

    @POST("entries")
    suspend fun createEntry(@Body request: CreateEntryRequest): CreateEntryResponseDto
}

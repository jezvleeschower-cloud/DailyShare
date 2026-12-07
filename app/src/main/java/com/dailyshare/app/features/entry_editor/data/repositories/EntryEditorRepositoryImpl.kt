package com.dailyshare.app.features.entry_editor.data.repositories

import android.content.Context
import android.net.Uri
import com.dailyshare.app.features.entry_editor.data.datasources.remote.api.EntryEditorApi
import com.dailyshare.app.features.entry_editor.data.datasources.remote.mapper.defaultMime
import com.dailyshare.app.features.entry_editor.data.datasources.remote.mapper.toApiValue
import com.dailyshare.app.features.entry_editor.data.datasources.remote.mapper.toRequest
import com.dailyshare.app.features.entry_editor.domain.entities.EntryDraft
import com.dailyshare.app.features.entry_editor.domain.entities.MediaAttachment
import com.dailyshare.app.features.entry_editor.domain.entities.UploadedMedia
import com.dailyshare.app.features.entry_editor.domain.repositories.EntryEditorRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import kotlin.coroutines.cancellation.CancellationException

class EntryEditorRepositoryImpl @Inject constructor(
    private val api: EntryEditorApi,
    @ApplicationContext private val context: Context,
) : EntryEditorRepository {

    override suspend fun uploadMedia(media: MediaAttachment): Result<UploadedMedia> = safeCall {
        val uri = Uri.parse(media.localUri)
        val resolver = context.contentResolver
        val bytes = withContext(Dispatchers.IO) {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        } ?: throw IOException("Cannot read the selected file")

        val mime = resolver.getType(uri) ?: media.kind.defaultMime()
        val filePart = MultipartBody.Part.createFormData(
            "file",
            uri.lastPathSegment ?: "upload",
            bytes.toRequestBody(mime.toMediaType()),
        )

        val response = api.uploadMedia(
            file = filePart,
            mediaType = media.kind.toApiValue().asTextPart(),
            durationSeconds = media.durationSeconds?.toString()?.asTextPart(),
            waveformData = media.waveformData.takeIf { it.isNotEmpty() }
                ?.let { Json.encodeToString(it).asTextPart() },
            latitude = media.location?.latitude?.toString()?.asTextPart(),
            longitude = media.location?.longitude?.toString()?.asTextPart(),
            locationName = media.location?.locationName?.asTextPart(),
        )
        UploadedMedia(
            id = response.id ?: throw IOException("Upload returned no media id"),
            url = response.url,
        )
    }

    override suspend fun createEntry(
        draft: EntryDraft,
        mediaId: String?,
        mediaIds: List<String>
    ): Result<String> = safeCall {
        api.createEntry(draft.toRequest(mediaId, mediaIds)).id ?: UUID.randomUUID().toString()
    }

    private fun String.asTextPart(): RequestBody = toRequestBody("text/plain".toMediaType())

    // runCatching would swallow CancellationException and break coroutine cancellation.
    private inline fun <T> safeCall(block: () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e)
    }
}

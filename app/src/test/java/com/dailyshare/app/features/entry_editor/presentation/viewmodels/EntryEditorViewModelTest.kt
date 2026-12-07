package com.dailyshare.app.features.entry_editor.presentation.viewmodels

import com.dailyshare.app.core.hardware.audio.domain.AudioRepository
import com.dailyshare.app.core.hardware.audio.domain.model.AudioRecordingModel
import com.dailyshare.app.core.hardware.audio.domain.usecases.PlayAudioUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.ReleaseAudioResourcesUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.StartAudioRecordingUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.StopAudioPlaybackUseCase
import com.dailyshare.app.core.hardware.audio.domain.usecases.StopAudioRecordingUseCase
import com.dailyshare.app.core.hardware.camera.domain.CameraRepository
import com.dailyshare.app.core.hardware.camera.domain.model.PhotoCaptureModel
import com.dailyshare.app.core.hardware.camera.domain.usecases.CapturePhotoWithLocationUseCase
import com.dailyshare.app.core.hardware.camera.domain.usecases.CreatePhotoUriUseCase
import com.dailyshare.app.core.hardware.gps.domain.model.LocationModel
import com.dailyshare.app.core.hardware.notifications.domain.NotificationRepository
import com.dailyshare.app.features.entry_editor.domain.entities.EntryDraft
import com.dailyshare.app.features.entry_editor.domain.entities.MediaAttachment
import com.dailyshare.app.features.entry_editor.domain.entities.UploadedMedia
import com.dailyshare.app.features.entry_editor.domain.repositories.EntryEditorRepository
import com.dailyshare.app.features.entry_editor.domain.usecases.AssignFamilyTaskUseCase
import com.dailyshare.app.features.entry_editor.domain.usecases.SaveEntryUseCase
import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import com.dailyshare.app.features.family_group.domain.usecases.GetActiveFamilyIdUseCase
import com.dailyshare.app.features.family_group.domain.usecases.GetFamilyUseCase
import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import com.dailyshare.app.features.family_hub.domain.usecases.CreateFamilyTaskUseCase
import com.dailyshare.app.testing.MainDispatcherRule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeCameraRepo : CameraRepository {
    override fun createPhotoOutputUri(): String = "content://com.dailyshare.app.fileprovider/photos/1.jpg"
    override suspend fun capturePhotoWithLocation(localUri: String): Result<PhotoCaptureModel> =
        Result.success(
            PhotoCaptureModel(
                localUri = localUri,
                capturedAtIso = "2026-12-06T12:00:00Z",
                location = LocationModel(16.75, -93.11, "Tuxtla Gutiérrez")
            )
        )
}

private class FakeAudioRepo : AudioRepository {
    var released = false
    override val isPlaying: StateFlow<Boolean> = MutableStateFlow(false)
    override suspend fun startRecording(): Result<Unit> = Result.success(Unit)
    override suspend fun stopRecording(): Result<AudioRecordingModel> =
        Result.success(AudioRecordingModel("file://voice.m4a", 12, listOf(0.2f, 0.8f)))
    override suspend fun playAudio(uri: String): Result<Unit> = Result.success(Unit)
    override suspend fun stopPlayback(): Result<Unit> = Result.success(Unit)
    override fun stopPlaybackSync() = Unit
    override fun releaseSync() {
        released = true
    }
}

private class FakeEditorRepo : EntryEditorRepository {
    override suspend fun uploadMedia(media: MediaAttachment): Result<UploadedMedia> =
        Result.success(UploadedMedia("m1", "https://cdn/1"))
    override suspend fun createEntry(draft: EntryDraft, mediaId: String?, mediaIds: List<String>): Result<String> =
        Result.success("e1")
}

private class FakeNotifRepo : NotificationRepository {
    override suspend fun scheduleReminder(id: String, title: String, notifyTime: String): Result<Unit> = Result.success(Unit)
    override suspend fun cancelReminder(id: String): Result<Unit> = Result.success(Unit)
}

private class FakeGroupRepoForEditor : FamilyGroupRepository {
    override suspend fun getActiveFamilyId(): Result<String?> = Result.success("fam-1")
    override suspend fun getFamily(familyId: String): Result<Family> =
        Result.success(Family(familyId, "Familia", FamilyRole.LEADER, emptyList()))
    override suspend fun inviteMember(familyId: String, email: String): Result<Unit> = Result.success(Unit)
    override suspend fun updateMember(familyId: String, memberUserId: String, isSharingEnabled: Boolean?, role: FamilyRole?): Result<Unit> = Result.success(Unit)
}

private class FakeHubRepoForEditor : FamilyHubRepository {
    override suspend fun getHub(familyId: String, date: String, memberId: String?): Result<FamilyHub> = Result.failure(UnsupportedOperationException())
    override suspend fun createTask(familyId: String, title: String, assignedToUserId: String, dueAt: String?): Result<Unit> = Result.success(Unit)
    override suspend fun setTaskCompleted(familyId: String, taskId: String, completed: Boolean): Result<Unit> = Result.success(Unit)
}

class EntryEditorViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `photo capture attaches gps location and recording toggles state`() {
        val audioRepo = FakeAudioRepo()
        val cameraRepo = FakeCameraRepo()
        val groupRepo = FakeGroupRepoForEditor()
        val vm = EntryEditorViewModel(
            createPhotoUri = CreatePhotoUriUseCase(cameraRepo),
            capturePhotoWithLocation = CapturePhotoWithLocationUseCase(cameraRepo),
            startAudioRecording = StartAudioRecordingUseCase(audioRepo),
            stopAudioRecording = StopAudioRecordingUseCase(audioRepo),
            playAudio = PlayAudioUseCase(audioRepo),
            stopAudioPlayback = StopAudioPlaybackUseCase(audioRepo),
            releaseAudioResources = ReleaseAudioResourcesUseCase(audioRepo),
            saveEntry = SaveEntryUseCase(FakeEditorRepo(), FakeNotifRepo()),
            assignFamilyTask = AssignFamilyTaskUseCase(CreateFamilyTaskUseCase(FakeHubRepoForEditor())),
            getActiveFamilyId = GetActiveFamilyIdUseCase(groupRepo),
            getFamily = GetFamilyUseCase(groupRepo)
        )

        val uri = vm.createPhotoOutputUri()
        vm.onPhotoCaptured(uri)
        assertEquals("Tuxtla Gutiérrez", vm.uiState.value.photoLocation?.locationName)

        vm.onToggleRecording()
        assertTrue(vm.uiState.value.isRecording)

        vm.onToggleRecording()
        assertFalse(vm.uiState.value.isRecording)
        assertEquals(12, vm.uiState.value.recording?.durationSeconds)

        // Verify ViewModel.onCleared releases audio resources.
        val onClearedMethod = EntryEditorViewModel::class.java.getDeclaredMethod("onCleared")
        onClearedMethod.isAccessible = true
        onClearedMethod.invoke(vm)
        assertTrue(audioRepo.released)
    }
}

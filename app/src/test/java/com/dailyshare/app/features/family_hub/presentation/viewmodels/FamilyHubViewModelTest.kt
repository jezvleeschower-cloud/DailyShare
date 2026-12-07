package com.dailyshare.app.features.family_hub.presentation.viewmodels

import androidx.lifecycle.SavedStateHandle
import com.dailyshare.app.features.family_group.domain.entities.Family
import com.dailyshare.app.features.family_group.domain.entities.FamilyMember
import com.dailyshare.app.features.family_group.domain.entities.FamilyRole
import com.dailyshare.app.features.family_group.domain.repositories.FamilyGroupRepository
import com.dailyshare.app.features.family_group.domain.usecases.GetActiveFamilyIdUseCase
import com.dailyshare.app.features.family_group.domain.usecases.GetFamilyUseCase
import com.dailyshare.app.features.family_hub.domain.entities.FamilyHub
import com.dailyshare.app.features.family_hub.domain.entities.HubTask
import com.dailyshare.app.features.family_hub.domain.entities.HubUser
import com.dailyshare.app.features.family_hub.domain.repositories.FamilyHubRepository
import com.dailyshare.app.features.family_hub.domain.usecases.GetFamilyHubUseCase
import com.dailyshare.app.features.family_hub.domain.usecases.SetTaskCompletedUseCase
import com.dailyshare.app.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeFamilyGroupRepoForHub : FamilyGroupRepository {
    override suspend fun getActiveFamilyId(): Result<String?> = Result.success("fam-1")
    override suspend fun getFamily(familyId: String): Result<Family> = Result.success(
        Family(
            id = familyId,
            name = "Rivera",
            myRole = FamilyRole.LEADER,
            members = listOf(FamilyMember("u1", "Elena", FamilyRole.LEADER, 1, true))
        )
    )
    override suspend fun inviteMember(familyId: String, email: String): Result<Unit> = Result.success(Unit)
    override suspend fun updateMember(familyId: String, memberUserId: String, isSharingEnabled: Boolean?, role: FamilyRole?): Result<Unit> = Result.success(Unit)
}

private class FakeFamilyHubRepo : FamilyHubRepository {
    var lastFilterMemberId: String? = null
    var lastCompletedToggle: Boolean? = null

    override suspend fun getHub(familyId: String, date: String, memberId: String?): Result<FamilyHub> {
        lastFilterMemberId = memberId
        return Result.success(
            FamilyHub(
                date = date,
                updatesCount = 0,
                privateHiddenNote = true,
                tasks = listOf(HubTask("t1", "Comprar fruta", HubUser("u1", "Elena"), "18:00", false)),
                entries = emptyList()
            )
        )
    }

    override suspend fun createTask(familyId: String, title: String, assignedToUserId: String, dueAt: String?): Result<Unit> =
        Result.success(Unit)

    override suspend fun setTaskCompleted(familyId: String, taskId: String, completed: Boolean): Result<Unit> {
        lastCompletedToggle = completed
        return Result.success(Unit)
    }
}

class FamilyHubViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `loads family hub, filters by member and toggles task`() {
        val groupRepo = FakeFamilyGroupRepoForHub()
        val hubRepo = FakeFamilyHubRepo()
        val vm = FamilyHubViewModel(
            savedStateHandle = SavedStateHandle(),
            getActiveFamilyId = GetActiveFamilyIdUseCase(groupRepo),
            getFamilyHub = GetFamilyHubUseCase(hubRepo),
            getFamily = GetFamilyUseCase(groupRepo),
            setTaskCompleted = SetTaskCompletedUseCase(hubRepo)
        )

        val success = vm.uiState.value as? FamilyHubUiState.Success
        assertTrue(success != null)
        assertEquals(1, success?.hub?.tasks?.size)

        vm.onSelectMember("u1")
        assertEquals("u1", hubRepo.lastFilterMemberId)

        val task = success!!.hub.tasks.first()
        vm.onToggleTask(task, true)
        assertEquals(true, hubRepo.lastCompletedToggle)
    }
}

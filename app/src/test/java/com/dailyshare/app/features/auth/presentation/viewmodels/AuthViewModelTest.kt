package com.dailyshare.app.features.auth.presentation.viewmodels

import com.dailyshare.app.core.hardware.notifications.domain.FcmTokenRepository
import com.dailyshare.app.core.hardware.notifications.domain.usecases.SyncFcmTokenUseCase
import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import com.dailyshare.app.features.auth.domain.usecases.RegisterUseCase
import com.dailyshare.app.features.auth.domain.usecases.SignInUseCase
import com.dailyshare.app.testing.MainDispatcherRule
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

private class FakeAuthRepoForVm(
    private val shouldFail: Boolean = false
) : AuthRepository {
    var lastRegisteredRole: String? = null

    override suspend fun signIn(email: String, password: String): Result<UserSession> =
        if (shouldFail) Result.failure(IllegalStateException("Credenciales inválidas"))
        else Result.success(UserSession("u1", email, "Elena", "jwt-token", role = "leader"))

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
        role: String
    ): Result<UserSession> {
        lastRegisteredRole = role
        return Result.success(UserSession("u2", email, displayName, "jwt-token", role = role))
    }

    override fun logout() = Unit
}

private class FakeFcmRepoForAuth : FcmTokenRepository {
    var synced = false
    override suspend fun registerToken(token: String) = Unit
    override suspend fun syncCurrentTokenIfLoggedIn() {
        synced = true
    }
    override suspend fun unregisterCurrentToken() = Unit
}

class AuthViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    @Test
    fun `signIn with valid credentials authenticates and syncs fcm token`() {
        val authRepo = FakeAuthRepoForVm()
        val fcmRepo = FakeFcmRepoForAuth()
        val vm = AuthViewModel(
            signInUseCase = SignInUseCase(authRepo),
            registerUseCase = RegisterUseCase(authRepo),
            syncFcmToken = SyncFcmTokenUseCase(fcmRepo)
        )

        vm.onEmailChange("elena@rivera.family")
        vm.onPasswordChange("Password1")
        vm.signIn()

        assertTrue(vm.uiState.value.isAuthenticated)
        assertEquals("leader", vm.uiState.value.session?.role)
        assertTrue(fcmRepo.synced)
        assertFalse(vm.uiState.value.isLoading)
    }

    @Test
    fun `signIn failure exposes error message and does not sync fcm`() {
        val authRepo = FakeAuthRepoForVm(shouldFail = true)
        val fcmRepo = FakeFcmRepoForAuth()
        val vm = AuthViewModel(
            signInUseCase = SignInUseCase(authRepo),
            registerUseCase = RegisterUseCase(authRepo),
            syncFcmToken = SyncFcmTokenUseCase(fcmRepo)
        )

        vm.onEmailChange("elena@rivera.family")
        vm.onPasswordChange("Password1")
        vm.signIn()

        assertFalse(vm.uiState.value.isAuthenticated)
        assertNotNull(vm.uiState.value.errorMessage)
        assertFalse(fcmRepo.synced)
    }

    @Test
    fun `register maps FAMILY_ADMIN to leader role`() {
        val authRepo = FakeAuthRepoForVm()
        val fcmRepo = FakeFcmRepoForAuth()
        val vm = AuthViewModel(
            signInUseCase = SignInUseCase(authRepo),
            registerUseCase = RegisterUseCase(authRepo),
            syncFcmToken = SyncFcmTokenUseCase(fcmRepo)
        )

        vm.onFullNameChange("Elena Rivera")
        vm.onEmailChange("elena@rivera.family")
        vm.onPasswordChange("Password1")
        vm.toggleAcceptedTerms(true)
        vm.register("FAMILY_ADMIN")

        assertEquals("leader", authRepo.lastRegisteredRole)
        assertTrue(vm.uiState.value.isAuthenticated)
        assertTrue(fcmRepo.synced)
    }
}

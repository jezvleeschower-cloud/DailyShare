package com.dailyshare.app.features.auth.domain.usecases

import com.dailyshare.app.features.auth.domain.entities.UserSession
import com.dailyshare.app.features.auth.domain.repositories.AuthRepository
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeAuthRepository : AuthRepository {
    override suspend fun signIn(email: String, password: String): Result<UserSession> {
        return Result.success(
            UserSession(
                userId = "u1",
                email = email,
                displayName = "Elena",
                accessToken = "token"
            )
        )
    }

    override suspend fun register(
        email: String,
        password: String,
        displayName: String,
        role: String
    ): Result<UserSession> {
        return Result.success(
            UserSession(
                userId = "u2",
                email = email,
                displayName = displayName,
                accessToken = "token",
                role = role
            )
        )
    }

    var loggedOut = false
    override fun logout() {
        loggedOut = true
    }
}

class AuthUseCasesTest {
    private val repository = FakeAuthRepository()
    private val signInUseCase = SignInUseCase(repository)
    private val registerUseCase = RegisterUseCase(repository)

    @Test
    fun `signIn fails with invalid email`() = runBlocking {
        val result = signInUseCase("invalid-email", "Password1")
        assertTrue(result.isFailure)
    }

    @Test
    fun `signIn succeeds with valid credentials`() = runBlocking {
        val result = signInUseCase("elena@rivera.family", "Password1")
        assertTrue(result.isSuccess)
        assertEquals("elena@rivera.family", result.getOrNull()?.email)
    }

    @Test
    fun `register fails when terms are not accepted`() = runBlocking {
        val result = registerUseCase("Elena", "elena@rivera.family", "Password1", acceptedTerms = false)
        assertTrue(result.isFailure)
    }

    @Test
    fun `register fails when password lacks digit or length`() = runBlocking {
        val result = registerUseCase("Elena", "elena@rivera.family", "short", acceptedTerms = true)
        assertTrue(result.isFailure)
    }

    @Test
    fun `register succeeds with valid input`() = runBlocking {
        val result = registerUseCase("Elena Rivera", "elena@rivera.family", "Password1", acceptedTerms = true)
        assertTrue(result.isSuccess)
        assertEquals("Elena Rivera", result.getOrNull()?.displayName)
    }
}

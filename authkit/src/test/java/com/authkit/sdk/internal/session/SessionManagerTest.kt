package com.authkit.sdk.internal.session

import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.AuthUser
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.OtpPurpose
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData
import com.authkit.sdk.api.provider.AuthProvider
import com.authkit.sdk.internal.storage.InMemorySessionStorage
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionManagerTest {

    private class FakeProvider(
        private val refreshResult: AuthResult<AuthTokens>
    ) : AuthProvider {
        var refreshCallCount = 0
        var logoutCallCount = 0

        override suspend fun login(credentials: LoginCredentials): AuthResult<AuthSession> =
            AuthResult.Error("unused")
        override suspend fun signUp(data: SignUpData): AuthResult<AuthSession?> =
            AuthResult.Success(null)
        override suspend fun requestForgotPassword(identifier: String, channel: SelectedChannel): AuthResult<Unit> =
            AuthResult.Success(Unit)
        override suspend fun verifyOtp(identifier: String, otp: String, purpose: OtpPurpose): AuthResult<AuthSession?> =
            AuthResult.Success(null)
        override suspend fun resendOtp(identifier: String, purpose: OtpPurpose): AuthResult<Unit> =
            AuthResult.Success(Unit)
        override suspend fun resetPassword(identifier: String, newPassword: String): AuthResult<Unit> =
            AuthResult.Success(Unit)
        override suspend fun resendLink(identifier: String, purpose: OtpPurpose): AuthResult<Unit> =
            AuthResult.Success(Unit)

        override suspend fun refreshSession(refreshToken: String): AuthResult<AuthTokens> {
            refreshCallCount += 1
            return refreshResult
        }

        override suspend fun logout(accessToken: String?) {
            logoutCallCount += 1
        }
    }

    @Test
    fun `getValidAccessToken returns cached token when not expired`() = runBlocking {
        val storage = InMemorySessionStorage()
        val provider = FakeProvider(AuthResult.Success(AuthTokens("new_token")))
        val manager = SessionManager()
        manager.configure(storage, provider)

        manager.updateSession(
            AuthSession(
                user = AuthUser("1", "demo@authkit.dev"),
                tokens = AuthTokens(
                    accessToken = "current_token",
                    refreshToken = "refresh_1",
                    expiresAtEpochMs = System.currentTimeMillis() + 300_000L
                )
            )
        )

        val token = manager.getValidAccessToken()
        assertEquals("current_token", token)
        assertEquals(0, provider.refreshCallCount)
    }

    @Test
    fun `getValidAccessToken refreshes expired token and persists updated session`() = runBlocking {
        val storage = InMemorySessionStorage()
        val refreshed = AuthTokens(
            accessToken = "refreshed_token",
            refreshToken = "refresh_2",
            expiresAtEpochMs = System.currentTimeMillis() + 300_000L
        )
        val provider = FakeProvider(AuthResult.Success(refreshed))
        val manager = SessionManager()
        manager.configure(storage, provider)

        manager.updateSession(
            AuthSession(
                user = AuthUser("1", "demo@authkit.dev"),
                tokens = AuthTokens(
                    accessToken = "expired_token",
                    refreshToken = "refresh_1",
                    expiresAtEpochMs = System.currentTimeMillis() - 10_000L
                )
            )
        )

        val token = manager.getValidAccessToken()
        assertEquals("refreshed_token", token)
        assertEquals(1, provider.refreshCallCount)
        assertEquals("refreshed_token", storage.loadSession()?.tokens?.accessToken)
    }

    @Test
    fun `logout notifies provider and clears stored session`() = runBlocking {
        val storage = InMemorySessionStorage()
        val provider = FakeProvider(AuthResult.Success(AuthTokens("x")))
        val manager = SessionManager()
        manager.configure(storage, provider)

        manager.updateSession(
            AuthSession(AuthUser("1", "demo@authkit.dev"), AuthTokens("token_1"))
        )
        manager.logout()

        assertEquals(1, provider.logoutCallCount)
        assertNull(manager.session.value)
        assertNull(storage.loadSession())
    }
}

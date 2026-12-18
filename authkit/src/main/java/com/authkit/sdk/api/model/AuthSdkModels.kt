package com.authkit.sdk.api.model

import com.authkit.sdk.api.provider.AuthProvider

/**
 * Authentication tokens managed by AuthKit's [com.authkit.sdk.internal.session.SessionManager].
 *
 * [toString] redacts token values to prevent accidental exposure in logs.
 */
data class AuthTokens(
    val accessToken: String,
    val refreshToken: String? = null,
    val expiresAtEpochMs: Long? = null
) {
    fun isExpired(nowMs: Long = System.currentTimeMillis(), bufferMs: Long = 30_000L): Boolean {
        val expiry = expiresAtEpochMs ?: return false
        return nowMs + bufferMs >= expiry
    }

    override fun toString(): String {
        return "AuthTokens(accessToken='***', hasRefreshToken=${refreshToken != null}, expiresAtEpochMs=$expiresAtEpochMs)"
    }
}

/**
 * Authenticated user profile associated with an [AuthSession].
 */
data class AuthUser(
    val id: String,
    val identifier: String,
    val displayName: String? = null
)

/**
 * Active authenticated session persisted by AuthKit.
 */
data class AuthSession(
    val user: AuthUser,
    val tokens: AuthTokens
)

/**
 * Endpoint paths appended to [AuthKitConfig.baseUrl] when using AuthKit's built-in REST provider.
 */
data class AuthEndpoints(
    val loginPath: String = "/auth/login",
    val signUpPath: String = "/auth/signup",
    val forgotPasswordPath: String = "/auth/forgot-password",
    val verifyOtpPath: String = "/auth/otp/verify",
    val resendOtpPath: String = "/auth/otp/resend",
    val resetPasswordPath: String = "/auth/reset-password",
    val resendLinkPath: String = "/auth/link/resend",
    val refreshTokenPath: String = "/auth/refresh",
    val logoutPath: String = "/auth/logout"
)

/**
 * Global SDK configuration passed to `AuthKit.initialize(context, config)`.
 *
 * Provide either a [provider] (for custom backends or simulated testing) or a [baseUrl]
 * (to use AuthKit's built-in REST provider).
 */
data class AuthKitConfig(
    val baseUrl: String? = null,
    val endpoints: AuthEndpoints = AuthEndpoints(),
    val defaultHeaders: Map<String, String> = emptyMap(),
    val connectTimeoutMs: Int = 15_000,
    val readTimeoutMs: Int = 15_000,
    val enableEncryptedStorage: Boolean = true,
    val provider: AuthProvider? = null
)

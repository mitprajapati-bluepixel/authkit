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
    val displayName: String? = null,
    val role: String? = null,
    val customClaims: Map<String, String> = emptyMap(),
    val totpEnabled: Boolean = false
)

/**
 * Active device session returned by `GET /auth/sessions`.
 */
data class ActiveSessionInfo(
    val id: String,
    val deviceName: String,
    val ipAddress: String? = null,
    val lastActiveAtEpochSec: Long,
    val expiresAtEpochSec: Long
)

/**
 * TOTP enrollment payload returned by `POST /auth/2fa/totp/setup`.
 */
data class TotpSetupInfo(
    val secret: String,
    val otpauthUri: String,
    val backupCodes: List<String>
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
 * Configures dot-path JSON keys used by AuthKit's built-in REST provider to parse responses
 * from custom backend servers (for example, `"data.tokens.access_token"` or `"auth_token"`).
 *
 * Defaults cover common conventions (`accessToken`, `access_token`, `token`, `auth_token`, etc.).
 */
data class AuthResponseMapping(
    val accessTokenPaths: List<String> = listOf(
        "accessToken", "access_token", "token", "auth_token",
        "data.accessToken", "data.access_token", "data.token"
    ),
    val refreshTokenPaths: List<String> = listOf(
        "refreshToken", "refresh_token",
        "data.refreshToken", "data.refresh_token"
    ),
    val expiresAtEpochMsPaths: List<String> = listOf(
        "expiresAtEpochMs", "expires_at", "data.expiresAtEpochMs"
    ),
    val expiresInSecondsPaths: List<String> = listOf(
        "expiresInSeconds", "expires_in", "data.expiresInSeconds", "data.expires_in"
    ),
    val userIdPaths: List<String> = listOf(
        "user.id", "data.user.id", "userId", "user_id", "id"
    ),
    val userIdentifierPaths: List<String> = listOf(
        "user.identifier", "user.email", "data.user.identifier", "data.user.email", "email", "identifier"
    ),
    val userDisplayNamePaths: List<String> = listOf(
        "user.displayName", "user.name", "data.user.displayName", "data.user.name", "name"
    ),
    val errorMessagePaths: List<String> = listOf(
        "message", "error", "error.message", "detail"
    )
)

/**
 * Configures JSON request body keys sent by AuthKit's built-in REST provider to custom servers
 * (for example, setting [identifierKey] = `"email"` when your backend expects `{"email": ...}`).
 */
data class AuthRequestMapping(
    val identifierKey: String = "identifier",
    val passwordKey: String = "password",
    val fullNameKey: String = "fullName",
    val otpKey: String = "otp",
    val refreshTokenKey: String = "refreshToken",
    val newPasswordKey: String = "newPassword"
)

/**
 * Global SDK configuration passed to `AuthKit.initialize(context, config)`.
 *
 * Supports three backend modes:
 * 1. **AuthKit Cloud Mode:** Provide [apiKey] (e.g. `ak_free_...` or `ak_pro_...` from the
 *    AuthKit Web Portal). Uses [DEFAULT_CLOUD_BASE_URL] unless [baseUrl] is overridden (for example,
 *    `http://10.0.2.2:8080` for local backend testing).
 * 2. **Bring-Your-Own REST Server:** Provide [baseUrl] with optional [endpoints],
 *    [requestMapping], and [responseMapping].
 * 3. **Custom Provider Mode:** Provide your own [provider] implementation.
 */
/**
 * Theme mode preference passed by the host mobile application.
 *
 * When `null` (the default), AuthKit uses the default theme configured in the Web UI Studio.
 */
enum class AuthThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

data class AuthKitConfig(
    val apiKey: String? = null,
    val baseUrl: String? = null,
    val endpoints: AuthEndpoints = AuthEndpoints(),
    val requestMapping: AuthRequestMapping = AuthRequestMapping(),
    val responseMapping: AuthResponseMapping = AuthResponseMapping(),
    val defaultHeaders: Map<String, String> = emptyMap(),
    val connectTimeoutMs: Int = 15_000,
    val readTimeoutMs: Int = 15_000,
    val enableEncryptedStorage: Boolean = true,
    val themeMode: AuthThemeMode? = null,
    val requireBiometricLock: Boolean? = null,
    val provider: AuthProvider? = null
) {
    /**
     * Resolves the effective base URL: explicit [baseUrl] if provided, otherwise
     * [DEFAULT_CLOUD_BASE_URL] when [apiKey] is set.
     */
    fun resolvedBaseUrl(): String? {
        return baseUrl?.trimEnd('/')?.takeIf { it.isNotBlank() }
            ?: if (!apiKey.isNullOrBlank()) DEFAULT_CLOUD_BASE_URL else null
    }

    override fun toString(): String {
        return "AuthKitConfig(hasApiKey=${!apiKey.isNullOrBlank()}, baseUrl=$baseUrl, enableEncryptedStorage=$enableEncryptedStorage)"
    }

    companion object {
        const val DEFAULT_CLOUD_BASE_URL = com.authkit.sdk.BuildConfig.AUTHKIT_CLOUD_BASE_URL
        const val HEADER_API_KEY = "X-AuthKit-Key"
    }
}

package com.authkit.sdk.api.provider

import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.OtpPurpose
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData

/**
 * Backend execution contract for AuthKit.
 *
 * Implement this interface to connect AuthKit's UI, [com.authkit.sdk.api.AuthKit.AuthFlow],
 * and [com.authkit.sdk.api.AuthKit.AuthGate] to any authentication backend (REST, GraphQL,
 * Firebase, Supabase, or a custom repository).
 */
interface AuthProvider {
    suspend fun login(credentials: LoginCredentials): AuthResult<AuthSession>

    /**
     * Registers a new account. Return `AuthResult.Success(session)` if registration logs the user
     * in immediately, or `AuthResult.Success(null)` if OTP/link verification is required first.
     */
    suspend fun signUp(data: SignUpData): AuthResult<AuthSession?>

    suspend fun requestForgotPassword(identifier: String, channel: SelectedChannel): AuthResult<Unit>

    /**
     * Verifies an OTP code. For [OtpPurpose.SignUp], returning an [AuthSession] establishes
     * the authenticated session immediately.
     */
    suspend fun verifyOtp(identifier: String, otp: String, purpose: OtpPurpose): AuthResult<AuthSession?>

    suspend fun resendOtp(identifier: String, purpose: OtpPurpose): AuthResult<Unit>

    suspend fun resetPassword(identifier: String, newPassword: String): AuthResult<Unit>

    suspend fun resendLink(identifier: String, purpose: OtpPurpose): AuthResult<Unit>

    suspend fun refreshSession(refreshToken: String): AuthResult<AuthTokens> {
        return AuthResult.Error(message = "Token refresh is not supported by this provider.")
    }

    suspend fun logout(accessToken: String?) {}
}

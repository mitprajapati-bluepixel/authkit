package com.authkit.demo

import android.app.Application
import com.authkit.demo.data.FakeAuthRepository
import com.authkit.demo.data.FakeAuthResult
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.AuthKitConfig
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthTokens
import com.authkit.sdk.api.model.AuthUser
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.OtpPurpose
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData
import com.authkit.sdk.api.provider.AuthProvider
import kotlinx.coroutines.delay

class DemoApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AuthKit.initialize(
            context = this,
            config = AuthKitConfig(
                provider = DemoAuthProvider()
            )
        )
    }
}

private class DemoAuthProvider(
    private val repository: FakeAuthRepository = FakeAuthRepository()
) : AuthProvider {

    override suspend fun login(credentials: LoginCredentials): AuthResult<AuthSession> {
        return when (val res = repository.login(credentials.identifier, credentials.password)) {
            is FakeAuthResult.Success -> AuthResult.Success(
                AuthSession(
                    user = AuthUser(
                        id = "usr_demo",
                        identifier = res.userDisplayName,
                        displayName = "Demo User"
                    ),
                    tokens = AuthTokens(
                        accessToken = "demo_access_${System.currentTimeMillis()}",
                        refreshToken = "demo_refresh_token",
                        expiresAtEpochMs = System.currentTimeMillis() + 3_600_000L
                    )
                )
            )
            is FakeAuthResult.Failure -> AuthResult.Error(
                message = res.generalError,
                identifierError = res.identifierError,
                passwordError = res.passwordError
            )
        }
    }

    override suspend fun signUp(data: SignUpData): AuthResult<AuthSession?> {
        delay(800L)
        return AuthResult.Success(null) // proceeds to OTP verification
    }

    override suspend fun requestForgotPassword(identifier: String, channel: SelectedChannel): AuthResult<Unit> {
        delay(800L)
        return AuthResult.Success(Unit)
    }

    override suspend fun verifyOtp(identifier: String, otp: String, purpose: OtpPurpose): AuthResult<AuthSession?> {
        delay(700L)
        return if (otp == FakeAuthRepository.DEMO_OTP) {
            if (purpose == OtpPurpose.SignUp) {
                AuthResult.Success(
                    AuthSession(
                        user = AuthUser(id = "usr_new", identifier = identifier),
                        tokens = AuthTokens(
                            accessToken = "signup_access_${System.currentTimeMillis()}",
                            refreshToken = "signup_refresh_token",
                            expiresAtEpochMs = System.currentTimeMillis() + 3_600_000L
                        )
                    )
                )
            } else {
                AuthResult.Success(null)
            }
        } else {
            AuthResult.Error(otpError = "Invalid OTP. Use ${FakeAuthRepository.DEMO_OTP}.")
        }
    }

    override suspend fun resendOtp(identifier: String, purpose: OtpPurpose): AuthResult<Unit> {
        delay(400L)
        return AuthResult.Success(Unit)
    }

    override suspend fun resetPassword(identifier: String, newPassword: String): AuthResult<Unit> {
        delay(800L)
        return AuthResult.Success(Unit)
    }

    override suspend fun resendLink(identifier: String, purpose: OtpPurpose): AuthResult<Unit> {
        delay(400L)
        return AuthResult.Success(Unit)
    }

    override suspend fun refreshSession(refreshToken: String): AuthResult<AuthTokens> {
        delay(500L)
        return AuthResult.Success(
            AuthTokens(
                accessToken = "refreshed_access_${System.currentTimeMillis()}",
                refreshToken = refreshToken,
                expiresAtEpochMs = System.currentTimeMillis() + 3_600_000L
            )
        )
    }
}

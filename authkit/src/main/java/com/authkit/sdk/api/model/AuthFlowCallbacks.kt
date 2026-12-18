package com.authkit.sdk.api.model

/**
 * Suspendable action handlers used by `AuthKit.AuthFlow` to execute backend or simulated
 * authentication operations while AuthKit manages loading states, errors, and step transitions.
 */
data class AuthFlowCallbacks(
    val onLogin: suspend (LoginCredentials) -> AuthResult<Unit> = { AuthResult.Success(Unit) },
    val onSignUp: suspend (SignUpData) -> AuthResult<Unit> = { AuthResult.Success(Unit) },
    val onRequestForgotPassword: suspend (identifier: String, channel: SelectedChannel) -> AuthResult<Unit> = { _, _ -> AuthResult.Success(Unit) },
    val onVerifyOtp: suspend (identifier: String, otp: String, purpose: OtpPurpose) -> AuthResult<Unit> = { _, _, _ -> AuthResult.Success(Unit) },
    val onResendOtp: suspend (identifier: String, purpose: OtpPurpose) -> AuthResult<Unit> = { _, _ -> AuthResult.Success(Unit) },
    val onResetPassword: suspend (identifier: String, newPassword: String) -> AuthResult<Unit> = { _, _ -> AuthResult.Success(Unit) },
    val onResendLink: suspend (identifier: String, purpose: OtpPurpose) -> AuthResult<Unit> = { _, _ -> AuthResult.Success(Unit) },
    val onSocialLogin: (SocialProvider) -> Unit = {},
    val onTermsClick: () -> Unit = {},
    val onPrivacyClick: () -> Unit = {}
)

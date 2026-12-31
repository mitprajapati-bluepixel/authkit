package com.authkit.sdk.api.model

/**
 * Verification behavior after a user submits the Sign Up form in `AuthKit.AuthFlow`.
 */
enum class SignUpVerification {
    /** Complete registration immediately without an extra verification step. */
    None,

    /** Navigate to the OTP verification screen after Sign Up. */
    Otp,

    /** Navigate to the Link Sent confirmation screen after Sign Up. */
    Link
}

/**
 * Recovery behavior for the Forgot Password flow in `AuthKit.AuthFlow`.
 */
enum class ForgotPasswordMode {
    /** Send an OTP, verify it on `OtpVerificationScreen`, then transition to `ResetPasswordScreen`. */
    OtpThenReset,

    /** Send a reset link and show `LinkSentScreen`. */
    ResetLink
}

/**
 * Identifies why an OTP verification step is being performed.
 */
enum class OtpPurpose {
    SignUp,
    ForgotPassword,
    TwoFactor
}

/**
 * Supported social / SSO provider buttons for the optional social auth section.
 */
sealed interface SocialProvider {
    data object Google : SocialProvider
    data object Apple : SocialProvider
    data object GitHub : SocialProvider
    data class Custom(val id: String, val label: String) : SocialProvider
}

/**
 * Credentials and profile details submitted from the Sign Up screen.
 */
data class SignUpData(
    val fullName: String? = null,
    val identifier: String,
    val channel: SelectedChannel = SelectedChannel.Email,
    val countryCode: CountryCode? = null,
    val password: String,
    val acceptedTerms: Boolean = true,
    val customFields: Map<String, String> = emptyMap()
) {
    override fun toString(): String {
        return "SignUpData(fullName=$fullName, identifier='$identifier', channel=$channel, countryCode=${countryCode?.dialCode}, password='***', acceptedTerms=$acceptedTerms, customFields=${customFields.keys})"
    }
}

/**
 * Generic external request state for standalone AuthKit screens (`SignUp`, `ForgotPassword`,
 * `OtpVerification`, `ResetPassword`, `LinkSent`).
 */
data class AuthRequestState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val identifierError: String? = null,
    val passwordError: String? = null,
    val confirmPasswordError: String? = null,
    val fullNameError: String? = null,
    val otpError: String? = null
)

/**
 * Outcome returned by host callbacks inside `AuthKit.AuthFlow`.
 */
sealed interface AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>
    data class Error(
        val message: String? = null,
        val identifierError: String? = null,
        val passwordError: String? = null,
        val confirmPasswordError: String? = null,
        val fullNameError: String? = null,
        val otpError: String? = null,
        val requiresVerification: Boolean = false,
        val requiresTwoFactor: Boolean = false
    ) : AuthResult<Nothing>
}

/**
 * Indicates how the user completed `AuthKit.AuthFlow`.
 */
enum class AuthSuccessType {
    Login,
    SignUp
}

/**
 * Delivered to `onAuthSuccess` when `AuthKit.AuthFlow` finishes authentication.
 */
data class AuthSuccessResult(
    val identifier: String,
    val type: AuthSuccessType
)

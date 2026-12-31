package com.authkit.sdk.config

import com.authkit.sdk.api.model.CountryCode
import com.authkit.sdk.api.model.DefaultCountryCodes
import com.authkit.sdk.api.model.ForgotPasswordMode
import com.authkit.sdk.api.model.AuthThemeMode
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.api.model.SignUpVerification
import com.authkit.sdk.api.model.SocialProvider
import com.authkit.sdk.domain.validation.ValidationMode
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.theme.AuthTheme

/**
 * Configuration for the optional Terms & Privacy Policy checkbox on Sign Up.
 */
data class TermsConfig(
    val visible: Boolean = true,
    val required: Boolean = true,
    val prefixText: String? = null,
    val termsText: String? = null,
    val andText: String? = null,
    val privacyText: String? = null,
    val errorText: String? = null
)

/**
 * Configuration for the optional social / SSO provider buttons.
 */
data class SocialAuthConfig(
    val visible: Boolean = false,
    val dividerText: String? = null,
    val providers: List<SocialProvider> = listOf(SocialProvider.Google, SocialProvider.Apple)
)

/**
 * Configuration for the live password strength meter and requirement checklist.
 */
data class PasswordStrengthConfig(
    val visible: Boolean = true,
    val showChecklist: Boolean = true,
    val rules: List<ValidationRule> = listOf(
        ValidationRule.MinLength(8, "At least 8 characters"),
        ValidationRule.ContainsUppercase("One uppercase letter"),
        ValidationRule.ContainsNumber("One number"),
        ValidationRule.ContainsSpecialCharacter("One special character")
    )
)

/**
 * Configuration for `AuthKit.SignUpScreen`.
 */
data class SignUpConfig(
    val theme: AuthTheme? = null,
    val branding: LoginBranding = LoginBranding(),
    val channel: IdentifierChannel = IdentifierChannel.Email,
    val countryCodes: List<CountryCode> = DefaultCountryCodes.all,
    val defaultCountryCode: CountryCode = DefaultCountryCodes.US,
    val showFullNameField: Boolean = true,
    val fullNameField: TextFieldConfig = TextFieldConfig(),
    val identifierField: TextFieldConfig = TextFieldConfig(),
    val passwordField: PasswordFieldConfig = PasswordFieldConfig(),
    val showConfirmPassword: Boolean = true,
    val confirmPasswordField: PasswordFieldConfig = PasswordFieldConfig(),
    val passwordStrength: PasswordStrengthConfig = PasswordStrengthConfig(),
    val terms: TermsConfig = TermsConfig(),
    val social: SocialAuthConfig = SocialAuthConfig(),
    val submitButton: LoginButtonConfig = LoginButtonConfig(),
    val signInAction: ActionTextConfig = ActionTextConfig(visible = true),
    val layout: LoginLayoutConfig = LoginLayoutConfig()
)

/**
 * Configuration for `AuthKit.ForgotPasswordScreen`.
 */
data class ForgotPasswordConfig(
    val theme: AuthTheme? = null,
    val branding: LoginBranding = LoginBranding(),
    val channel: IdentifierChannel = IdentifierChannel.Email,
    val mode: ForgotPasswordMode = ForgotPasswordMode.OtpThenReset,
    val countryCodes: List<CountryCode> = DefaultCountryCodes.all,
    val defaultCountryCode: CountryCode = DefaultCountryCodes.US,
    val identifierField: TextFieldConfig = TextFieldConfig(),
    val submitButton: LoginButtonConfig = LoginButtonConfig(),
    val backToLoginAction: ActionTextConfig = ActionTextConfig(visible = true),
    val layout: LoginLayoutConfig = LoginLayoutConfig()
)

/**
 * Configuration for `AuthKit.OtpVerificationScreen`.
 */
data class OtpConfig(
    val theme: AuthTheme? = null,
    val branding: LoginBranding = LoginBranding(),
    val length: Int = 6,
    val resendTimeoutSeconds: Int = 60,
    val submitButton: LoginButtonConfig = LoginButtonConfig(),
    val resendActionText: String? = null,
    val backAction: ActionTextConfig = ActionTextConfig(visible = true),
    val layout: LoginLayoutConfig = LoginLayoutConfig()
) {
    init {
        require(length in 4..8) { "OTP length must be between 4 and 8 digits" }
        require(resendTimeoutSeconds >= 0) { "resendTimeoutSeconds must be non-negative" }
    }
}

/**
 * Configuration for `AuthKit.ResetPasswordScreen`.
 */
data class ResetPasswordConfig(
    val theme: AuthTheme? = null,
    val branding: LoginBranding = LoginBranding(),
    val passwordField: PasswordFieldConfig = PasswordFieldConfig(),
    val showConfirmPassword: Boolean = true,
    val confirmPasswordField: PasswordFieldConfig = PasswordFieldConfig(),
    val passwordStrength: PasswordStrengthConfig = PasswordStrengthConfig(),
    val submitButton: LoginButtonConfig = LoginButtonConfig(),
    val validationMode: ValidationMode = ValidationMode.OnSubmit,
    val layout: LoginLayoutConfig = LoginLayoutConfig()
)

/**
 * Configuration for `AuthKit.LinkSentScreen`.
 */
data class LinkSentConfig(
    val theme: AuthTheme? = null,
    val branding: LoginBranding = LoginBranding(),
    val resendTimeoutSeconds: Int = 60,
    val primaryButton: LoginButtonConfig = LoginButtonConfig(),
    val resendActionText: String? = null,
    val layout: LoginLayoutConfig = LoginLayoutConfig()
)

/**
 * Top-level configuration for `AuthKit.AuthFlow`.
 *
 * Shared [theme] and [branding] apply across every screen in the flow unless overridden on a
 * specific screen configuration.
 */
data class AuthFlowConfig(
    val theme: AuthTheme? = null,
    val branding: LoginBranding = LoginBranding(),
    val identifierChannel: IdentifierChannel = IdentifierChannel.Email,
    val signUpVerification: SignUpVerification = SignUpVerification.Otp,
    val forgotPasswordMode: ForgotPasswordMode = ForgotPasswordMode.OtpThenReset,
    val countryCodes: List<CountryCode> = DefaultCountryCodes.all,
    val defaultCountryCode: CountryCode = DefaultCountryCodes.US,
    val social: SocialAuthConfig = SocialAuthConfig(),
    val terms: TermsConfig = TermsConfig(),
    val passwordStrength: PasswordStrengthConfig = PasswordStrengthConfig(),
    val otpConfig: OtpConfig = OtpConfig(),
    val loginConfig: LoginConfig? = null,
    val signUpConfig: SignUpConfig? = null,
    val forgotPasswordConfig: ForgotPasswordConfig? = null,
    val resetPasswordConfig: ResetPasswordConfig? = null,
    val linkSentConfig: LinkSentConfig? = null,
    val preferLocalConfig: Boolean = false,
    val themeMode: AuthThemeMode? = null
)

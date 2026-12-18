package com.authkit.sdk.api

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.authkit.sdk.api.model.AuthFlowCallbacks
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.api.model.AuthSuccessResult
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData
import com.authkit.sdk.api.model.SocialProvider
import com.authkit.sdk.config.AuthFlowConfig
import com.authkit.sdk.config.ForgotPasswordConfig
import com.authkit.sdk.config.LinkSentConfig
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.config.OtpConfig
import com.authkit.sdk.config.ResetPasswordConfig
import com.authkit.sdk.config.SignUpConfig
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.presentation.flow.AuthFlowContent
import com.authkit.sdk.presentation.forgot.ForgotPasswordScreenContent
import com.authkit.sdk.presentation.link.LinkSentScreenContent
import com.authkit.sdk.presentation.login.LoginScreenContent
import com.authkit.sdk.presentation.otp.OtpVerificationScreenContent
import com.authkit.sdk.presentation.reset.ResetPasswordScreenContent
import com.authkit.sdk.presentation.signup.SignUpScreenContent

/**
 * Public entry point for the AuthKit SDK.
 *
 * Developers can either:
 * 1. Use [AuthFlow] for a complete, predefined multi-screen authentication flow with internal
 *    navigation and state management, OR
 * 2. Use standalone screens ([LoginScreen], [SignUpScreen], [ForgotPasswordScreen],
 *    [OtpVerificationScreen], [ResetPasswordScreen], [LinkSentScreen]) inside their own navigation graph.
 */
object AuthKit {

    private val defaultStrongPasswordRules: List<ValidationRule> = listOf(
        ValidationRule.Required("Password is required"),
        ValidationRule.MinLength(8, "Password must be at least 8 characters")
    )

    /**
     * Renders a complete, predefined authentication flow (Login, Sign Up, Forgot Password,
     * OTP Verification, Reset Password, and Link Sent confirmation) with built-in back-stack
     * navigation and request state management.
     */
    @Composable
    fun AuthFlow(
        modifier: Modifier = Modifier,
        config: AuthFlowConfig = AuthFlowConfig(),
        callbacks: AuthFlowCallbacks = AuthFlowCallbacks(),
        loginValidation: LoginValidationConfig = LoginValidationConfig(),
        signUpPasswordRules: List<ValidationRule> = defaultStrongPasswordRules,
        onAuthSuccess: (AuthSuccessResult) -> Unit
    ) {
        AuthFlowContent(
            modifier = modifier,
            config = config,
            callbacks = callbacks,
            onAuthSuccess = onAuthSuccess,
            loginValidation = loginValidation,
            signUpPasswordRules = signUpPasswordRules
        )
    }

    /**
     * Renders a customizable login screen.
     */
    @Composable
    fun LoginScreen(
        modifier: Modifier = Modifier,
        config: LoginConfig = LoginConfig(),
        validation: LoginValidationConfig = LoginValidationConfig(),
        requestState: LoginRequestState = LoginRequestState(),
        initialIdentifier: String = "",
        onLogin: (LoginCredentials) -> Unit,
        onForgotPassword: (() -> Unit)? = null,
        onSignUp: (() -> Unit)? = null,
        onSocialLogin: ((SocialProvider) -> Unit)? = null,
        onIdentifierChange: ((String) -> Unit)? = null,
        onPasswordChange: ((String) -> Unit)? = null,
        headerContent: (@Composable () -> Unit)? = null,
        beforeButtonContent: (@Composable () -> Unit)? = null,
        footerContent: (@Composable () -> Unit)? = null
    ) {
        LoginScreenContent(
            modifier = modifier,
            config = config,
            validation = validation,
            requestState = requestState,
            initialIdentifier = initialIdentifier,
            onLogin = onLogin,
            onForgotPassword = onForgotPassword,
            onSignUp = onSignUp,
            onSocialLogin = onSocialLogin,
            onIdentifierChange = onIdentifierChange,
            onPasswordChange = onPasswordChange,
            headerContent = headerContent,
            beforeButtonContent = beforeButtonContent,
            footerContent = footerContent
        )
    }

    /**
     * Renders a customizable Sign Up screen with optional full name, email/phone channel switcher,
     * password strength indicator, confirm password, terms checkbox, and social login buttons.
     */
    @Composable
    fun SignUpScreen(
        modifier: Modifier = Modifier,
        config: SignUpConfig = SignUpConfig(),
        requestState: AuthRequestState = AuthRequestState(),
        identifierRules: List<ValidationRule>? = null,
        passwordRules: List<ValidationRule> = defaultStrongPasswordRules,
        onSignUp: (SignUpData) -> Unit,
        onSignInClick: (() -> Unit)? = null,
        onSocialLogin: ((SocialProvider) -> Unit)? = null,
        onTermsClick: (() -> Unit)? = null,
        onPrivacyClick: (() -> Unit)? = null,
        onFieldEdited: (() -> Unit)? = null
    ) {
        SignUpScreenContent(
            modifier = modifier,
            config = config,
            requestState = requestState,
            identifierRules = identifierRules,
            passwordRules = passwordRules,
            onSignUp = onSignUp,
            onSignInClick = onSignInClick,
            onSocialLogin = onSocialLogin,
            onTermsClick = onTermsClick,
            onPrivacyClick = onPrivacyClick,
            onFieldEdited = onFieldEdited
        )
    }

    /**
     * Renders a customizable Forgot Password screen supporting Email, Phone, or Email/Phone
     * channel switching, for either OTP recovery or Reset Link recovery.
     */
    @Composable
    fun ForgotPasswordScreen(
        modifier: Modifier = Modifier,
        config: ForgotPasswordConfig = ForgotPasswordConfig(),
        requestState: AuthRequestState = AuthRequestState(),
        initialIdentifier: String = "",
        identifierRules: List<ValidationRule>? = null,
        onSubmit: (identifier: String, channel: SelectedChannel) -> Unit,
        onBackToLogin: (() -> Unit)? = null,
        onIdentifierEdited: (() -> Unit)? = null
    ) {
        ForgotPasswordScreenContent(
            modifier = modifier,
            config = config,
            requestState = requestState,
            initialIdentifier = initialIdentifier,
            identifierRules = identifierRules,
            onSubmit = onSubmit,
            onBackToLogin = onBackToLogin,
            onIdentifierEdited = onIdentifierEdited
        )
    }

    /**
     * Renders a customizable OTP Verification screen with a multi-digit code input and automatic
     * resend countdown timer.
     */
    @Composable
    fun OtpVerificationScreen(
        targetIdentifier: String,
        modifier: Modifier = Modifier,
        config: OtpConfig = OtpConfig(),
        requestState: AuthRequestState = AuthRequestState(),
        onVerifyOtp: (String) -> Unit,
        onResendOtp: () -> Unit,
        onBack: (() -> Unit)? = null,
        onOtpEdited: (() -> Unit)? = null
    ) {
        OtpVerificationScreenContent(
            modifier = modifier,
            targetIdentifier = targetIdentifier,
            config = config,
            requestState = requestState,
            onVerifyOtp = onVerifyOtp,
            onResendOtp = onResendOtp,
            onBack = onBack,
            onOtpEdited = onOtpEdited
        )
    }

    /**
     * Renders a customizable Reset Password screen with password strength indicator and confirm password.
     */
    @Composable
    fun ResetPasswordScreen(
        modifier: Modifier = Modifier,
        config: ResetPasswordConfig = ResetPasswordConfig(),
        requestState: AuthRequestState = AuthRequestState(),
        passwordRules: List<ValidationRule> = defaultStrongPasswordRules,
        onResetPassword: (newPassword: String) -> Unit,
        onPasswordEdited: (() -> Unit)? = null
    ) {
        ResetPasswordScreenContent(
            modifier = modifier,
            config = config,
            requestState = requestState,
            passwordRules = passwordRules,
            onResetPassword = onResetPassword,
            onPasswordEdited = onPasswordEdited
        )
    }

    /**
     * Renders a confirmation screen when a verification or password reset link has been sent.
     */
    @Composable
    fun LinkSentScreen(
        targetIdentifier: String,
        modifier: Modifier = Modifier,
        config: LinkSentConfig = LinkSentConfig(),
        requestState: AuthRequestState = AuthRequestState(),
        onResendLink: () -> Unit,
        onBackToLogin: () -> Unit
    ) {
        LinkSentScreenContent(
            modifier = modifier,
            targetIdentifier = targetIdentifier,
            config = config,
            requestState = requestState,
            onResendLink = onResendLink,
            onBackToLogin = onBackToLogin
        )
    }
}

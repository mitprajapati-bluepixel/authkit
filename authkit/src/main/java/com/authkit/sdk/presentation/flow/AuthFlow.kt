package com.authkit.sdk.presentation.flow

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.authkit.sdk.api.model.AuthFlowCallbacks
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSuccessResult
import com.authkit.sdk.api.model.AuthSuccessType
import com.authkit.sdk.api.model.ForgotPasswordMode
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.api.model.OtpPurpose
import com.authkit.sdk.api.model.SignUpVerification
import com.authkit.sdk.config.ActionTextConfig
import com.authkit.sdk.config.AuthFlowConfig
import com.authkit.sdk.config.ForgotPasswordConfig
import com.authkit.sdk.config.LinkSentConfig
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.config.ResetPasswordConfig
import com.authkit.sdk.config.SignUpConfig
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.presentation.forgot.ForgotPasswordScreenContent
import com.authkit.sdk.presentation.link.LinkSentScreenContent
import com.authkit.sdk.presentation.login.LoginScreenContent
import com.authkit.sdk.presentation.otp.OtpVerificationScreenContent
import com.authkit.sdk.presentation.reset.ResetPasswordScreenContent
import com.authkit.sdk.presentation.signup.SignUpScreenContent
import kotlinx.coroutines.launch

internal sealed interface AuthStep {
    data object Login : AuthStep
    data object SignUp : AuthStep
    data class ForgotPassword(val initialIdentifier: String = "") : AuthStep
    data class OtpVerification(val targetIdentifier: String, val purpose: OtpPurpose) : AuthStep
    data class ResetPassword(val targetIdentifier: String) : AuthStep
    data class LinkSent(val targetIdentifier: String, val purpose: OtpPurpose) : AuthStep
}

@Composable
internal fun AuthFlowContent(
    modifier: Modifier = Modifier,
    config: AuthFlowConfig,
    callbacks: AuthFlowCallbacks,
    onAuthSuccess: (AuthSuccessResult) -> Unit,
    loginValidation: LoginValidationConfig,
    signUpPasswordRules: List<ValidationRule>
) {
    val scope = rememberCoroutineScope()
    var backStack by remember { mutableStateOf<List<AuthStep>>(listOf(AuthStep.Login)) }
    var requestState by remember { mutableStateOf(AuthRequestState()) }

    val currentStep = backStack.last()

    fun pushStep(step: AuthStep) {
        requestState = AuthRequestState()
        backStack = backStack + step
    }

    fun popStep() {
        if (backStack.size > 1) {
            requestState = AuthRequestState()
            backStack = backStack.dropLast(1)
        }
    }

    fun resetToLogin() {
        requestState = AuthRequestState()
        backStack = listOf(AuthStep.Login)
    }

    fun applyError(error: AuthResult.Error) {
        requestState = AuthRequestState(
            isLoading = false,
            errorMessage = error.message,
            identifierError = error.identifierError,
            passwordError = error.passwordError,
            confirmPasswordError = error.confirmPasswordError,
            fullNameError = error.fullNameError,
            otpError = error.otpError
        )
    }

    BackHandler(enabled = backStack.size > 1 && !requestState.isLoading) {
        popStep()
    }

    val resolvedLoginConfig = (config.loginConfig ?: LoginConfig()).let { base ->
        base.copy(
            theme = base.theme ?: config.theme,
            branding = if (config.loginConfig == null) config.branding else base.branding,
            channel = if (config.loginConfig == null) config.identifierChannel else base.channel,
            countryCodes = if (config.loginConfig == null) config.countryCodes else base.countryCodes,
            defaultCountryCode = if (config.loginConfig == null) config.defaultCountryCode else base.defaultCountryCode,
            social = if (config.loginConfig == null) config.social else base.social,
            signUpAction = base.signUpAction.copy(visible = true),
            forgotPasswordAction = base.forgotPasswordAction.copy(visible = true)
        )
    }

    val resolvedSignUpConfig = (config.signUpConfig ?: SignUpConfig()).let { base ->
        base.copy(
            theme = base.theme ?: config.theme,
            branding = if (config.signUpConfig == null) config.branding.copy(title = null, subtitle = null) else base.branding,
            channel = if (config.signUpConfig == null) config.identifierChannel else base.channel,
            countryCodes = if (config.signUpConfig == null) config.countryCodes else base.countryCodes,
            defaultCountryCode = if (config.signUpConfig == null) config.defaultCountryCode else base.defaultCountryCode,
            social = if (config.signUpConfig == null) config.social else base.social,
            terms = if (config.signUpConfig == null) config.terms else base.terms,
            passwordStrength = if (config.signUpConfig == null) config.passwordStrength else base.passwordStrength
        )
    }

    val resolvedForgotConfig = (config.forgotPasswordConfig ?: ForgotPasswordConfig()).let { base ->
        base.copy(
            theme = base.theme ?: config.theme,
            branding = if (config.forgotPasswordConfig == null) config.branding.copy(title = null, subtitle = null) else base.branding,
            channel = if (config.forgotPasswordConfig == null) config.identifierChannel else base.channel,
            mode = if (config.forgotPasswordConfig == null) config.forgotPasswordMode else base.mode,
            countryCodes = if (config.forgotPasswordConfig == null) config.countryCodes else base.countryCodes,
            defaultCountryCode = if (config.forgotPasswordConfig == null) config.defaultCountryCode else base.defaultCountryCode
        )
    }

    val resolvedOtpConfig = config.otpConfig.copy(
        theme = config.otpConfig.theme ?: config.theme,
        branding = config.otpConfig.branding.copy(
            logoContent = config.otpConfig.branding.logoContent ?: config.branding.logoContent,
            logoResId = config.otpConfig.branding.logoResId ?: config.branding.logoResId
        )
    )

    val resolvedResetConfig = (config.resetPasswordConfig ?: ResetPasswordConfig()).let { base ->
        base.copy(
            theme = base.theme ?: config.theme,
            branding = if (config.resetPasswordConfig == null) config.branding.copy(title = null, subtitle = null) else base.branding,
            passwordStrength = if (config.resetPasswordConfig == null) config.passwordStrength else base.passwordStrength
        )
    }

    val resolvedLinkSentConfig = (config.linkSentConfig ?: LinkSentConfig()).let { base ->
        base.copy(
            theme = base.theme ?: config.theme
        )
    }

    Crossfade(targetState = currentStep, label = "authkit_flow_step") { step ->
        when (step) {
            AuthStep.Login -> {
                LoginScreenContent(
                    modifier = modifier,
                    config = resolvedLoginConfig,
                    validation = loginValidation,
                    requestState = LoginRequestState(
                        isLoading = requestState.isLoading,
                        errorMessage = requestState.errorMessage,
                        identifierError = requestState.identifierError,
                        passwordError = requestState.passwordError
                    ),
                    initialIdentifier = "",
                    onLogin = { credentials ->
                        if (requestState.isLoading) return@LoginScreenContent
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val result = callbacks.onLogin(credentials)) {
                                is AuthResult.Success -> {
                                    requestState = AuthRequestState()
                                    onAuthSuccess(
                                        AuthSuccessResult(
                                            identifier = credentials.identifier,
                                            type = AuthSuccessType.Login
                                        )
                                    )
                                }
                                is AuthResult.Error -> applyError(result)
                            }
                        }
                    },
                    onForgotPassword = { pushStep(AuthStep.ForgotPassword()) },
                    onSignUp = { pushStep(AuthStep.SignUp) },
                    onSocialLogin = callbacks.onSocialLogin,
                    onIdentifierChange = {
                        if (requestState.identifierError != null || requestState.errorMessage != null) {
                            requestState = requestState.copy(identifierError = null, errorMessage = null)
                        }
                    },
                    onPasswordChange = {
                        if (requestState.passwordError != null || requestState.errorMessage != null) {
                            requestState = requestState.copy(passwordError = null, errorMessage = null)
                        }
                    },
                    headerContent = null,
                    beforeButtonContent = null,
                    footerContent = null
                )
            }

            AuthStep.SignUp -> {
                SignUpScreenContent(
                    modifier = modifier,
                    config = resolvedSignUpConfig,
                    requestState = requestState,
                    identifierRules = null,
                    passwordRules = signUpPasswordRules,
                    onSignUp = { signUpData ->
                        if (requestState.isLoading) return@SignUpScreenContent
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val result = callbacks.onSignUp(signUpData)) {
                                is AuthResult.Success -> {
                                    requestState = AuthRequestState()
                                    when (config.signUpVerification) {
                                        SignUpVerification.None -> onAuthSuccess(
                                            AuthSuccessResult(signUpData.identifier, AuthSuccessType.SignUp)
                                        )
                                        SignUpVerification.Otp -> pushStep(
                                            AuthStep.OtpVerification(signUpData.identifier, OtpPurpose.SignUp)
                                        )
                                        SignUpVerification.Link -> pushStep(
                                            AuthStep.LinkSent(signUpData.identifier, OtpPurpose.SignUp)
                                        )
                                    }
                                }
                                is AuthResult.Error -> applyError(result)
                            }
                        }
                    },
                    onSignInClick = { popStep() },
                    onSocialLogin = callbacks.onSocialLogin,
                    onTermsClick = callbacks.onTermsClick,
                    onPrivacyClick = callbacks.onPrivacyClick,
                    onFieldEdited = {
                        if (requestState.errorMessage != null || requestState.identifierError != null) {
                            requestState = AuthRequestState()
                        }
                    }
                )
            }

            is AuthStep.ForgotPassword -> {
                ForgotPasswordScreenContent(
                    modifier = modifier,
                    config = resolvedForgotConfig,
                    requestState = requestState,
                    initialIdentifier = step.initialIdentifier,
                    identifierRules = null,
                    onSubmit = { identifier, channel ->
                        if (requestState.isLoading) return@ForgotPasswordScreenContent
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val result = callbacks.onRequestForgotPassword(identifier, channel)) {
                                is AuthResult.Success -> {
                                    requestState = AuthRequestState()
                                    when (config.forgotPasswordMode) {
                                        ForgotPasswordMode.OtpThenReset -> pushStep(
                                            AuthStep.OtpVerification(identifier, OtpPurpose.ForgotPassword)
                                        )
                                        ForgotPasswordMode.ResetLink -> pushStep(
                                            AuthStep.LinkSent(identifier, OtpPurpose.ForgotPassword)
                                        )
                                    }
                                }
                                is AuthResult.Error -> applyError(result)
                            }
                        }
                    },
                    onBackToLogin = { popStep() },
                    onIdentifierEdited = {
                        if (requestState.errorMessage != null || requestState.identifierError != null) {
                            requestState = AuthRequestState()
                        }
                    }
                )
            }

            is AuthStep.OtpVerification -> {
                OtpVerificationScreenContent(
                    modifier = modifier,
                    targetIdentifier = step.targetIdentifier,
                    config = resolvedOtpConfig,
                    requestState = requestState,
                    onVerifyOtp = { otp ->
                        if (requestState.isLoading) return@OtpVerificationScreenContent
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val result = callbacks.onVerifyOtp(step.targetIdentifier, otp, step.purpose)) {
                                is AuthResult.Success -> {
                                    requestState = AuthRequestState()
                                    when (step.purpose) {
                                        OtpPurpose.SignUp -> onAuthSuccess(
                                            AuthSuccessResult(step.targetIdentifier, AuthSuccessType.SignUp)
                                        )
                                        OtpPurpose.ForgotPassword -> pushStep(
                                            AuthStep.ResetPassword(step.targetIdentifier)
                                        )
                                    }
                                }
                                is AuthResult.Error -> applyError(result)
                            }
                        }
                    },
                    onResendOtp = {
                        scope.launch {
                            when (val result = callbacks.onResendOtp(step.targetIdentifier, step.purpose)) {
                                is AuthResult.Success -> requestState = AuthRequestState()
                                is AuthResult.Error -> applyError(result)
                            }
                        }
                    },
                    onBack = { resetToLogin() },
                    onOtpEdited = {
                        if (requestState.otpError != null || requestState.errorMessage != null) {
                            requestState = requestState.copy(otpError = null, errorMessage = null)
                        }
                    }
                )
            }

            is AuthStep.ResetPassword -> {
                ResetPasswordScreenContent(
                    modifier = modifier,
                    config = resolvedResetConfig,
                    requestState = requestState,
                    passwordRules = signUpPasswordRules,
                    onResetPassword = { newPassword ->
                        if (requestState.isLoading) return@ResetPasswordScreenContent
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val result = callbacks.onResetPassword(step.targetIdentifier, newPassword)) {
                                is AuthResult.Success -> resetToLogin()
                                is AuthResult.Error -> applyError(result)
                            }
                        }
                    },
                    onPasswordEdited = {
                        if (requestState.passwordError != null || requestState.errorMessage != null) {
                            requestState = AuthRequestState()
                        }
                    }
                )
            }

            is AuthStep.LinkSent -> {
                LinkSentScreenContent(
                    modifier = modifier,
                    targetIdentifier = step.targetIdentifier,
                    config = resolvedLinkSentConfig,
                    requestState = requestState,
                    onResendLink = {
                        scope.launch {
                            when (val result = callbacks.onResendLink(step.targetIdentifier, step.purpose)) {
                                is AuthResult.Success -> requestState = AuthRequestState()
                                is AuthResult.Error -> applyError(result)
                            }
                        }
                    },
                    onBackToLogin = { resetToLogin() }
                )
            }
        }
    }
}

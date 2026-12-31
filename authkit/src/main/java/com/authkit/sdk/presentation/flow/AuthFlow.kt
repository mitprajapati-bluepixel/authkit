package com.authkit.sdk.presentation.flow

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.authkit.sdk.api.AuthKit
import com.authkit.sdk.api.model.AuthFlowCallbacks
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSuccessResult
import com.authkit.sdk.api.model.AuthSuccessType
import com.authkit.sdk.api.model.AuthThemeMode
import com.authkit.sdk.api.model.ForgotPasswordMode
import com.authkit.sdk.api.model.IdentifierChannel
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.api.model.OtpPurpose
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData
import com.authkit.sdk.api.model.SignUpVerification
import com.authkit.sdk.api.model.withThemePalette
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
    val remoteConfig by AuthKit.remoteConfig.collectAsState()
    val sdkThemeMode by AuthKit.themeMode.collectAsState()
    LaunchedEffect(Unit) {
        if (!config.preferLocalConfig && AuthKit.isInitialized) {
            AuthKit.refreshRemoteConfig()
        }
    }

    val activeRemote = if (config.preferLocalConfig) null else remoteConfig
    val activePreset = activeRemote?.uiPreset
    val effectiveThemeMode = config.themeMode ?: sdkThemeMode
    val systemInDark = isSystemInDarkTheme()
    val resolvedIsDark = when (effectiveThemeMode) {
        AuthThemeMode.LIGHT -> false
        AuthThemeMode.DARK -> true
        AuthThemeMode.SYSTEM -> systemInDark
        null -> {
            val tc = activePreset?.themeConfig
            if (tc != null && tc.enabled) {
                when (tc.defaultTheme) {
                    "dark" -> true
                    "light" -> false
                    else -> systemInDark
                }
            } else {
                activePreset?.isDark ?: false
            }
        }
    }

    // Precedence: Explicit Kotlin code overrides > Remote UI Preset > SDK defaults
    val resolvedTheme = config.theme ?: activePreset?.toAuthTheme(isDarkOverride = resolvedIsDark)
    val resolvedBranding = if (activePreset == null) {
        config.branding
    } else {
        config.branding.copy(
            title = config.branding.title ?: activePreset.title.ifBlank { null },
            subtitle = config.branding.subtitle ?: activePreset.subtitle.ifBlank { null },
            showLogo = if (config.branding.showLogo) activePreset.showLogo else false,
            logoContent = config.branding.logoContent
                ?: if (config.branding.logoResId == null) activePreset.buildLogoComposable(config.branding.title) else null,
            logoAlignment = activePreset.resolvedLogoAlignment(),
            textAlignment = activePreset.resolvedTextAlign()
        )
    }

    val signUpScreenEnabled = activePreset?.screens?.get("signup")?.enabled ?: true
    val forgotScreenEnabled = activePreset?.screens?.get("forgot")?.enabled ?: true
    val allowSignUp = signUpScreenEnabled && (activePreset?.flow?.allowSignUp ?: activeRemote?.allowSignUp ?: true)
    val allowForgotPassword = forgotScreenEnabled && (activePreset?.flow?.allowForgotPassword ?: activeRemote?.allowForgotPassword ?: true)
    val redirectUnverifiedToOtp = activePreset?.flow?.redirectUnverifiedLoginToOtp ?: true
    val effectiveSignUpVerification = when (activePreset?.flow?.signUpMode) {
        "link" -> SignUpVerification.Link
        "direct" -> SignUpVerification.None
        "otp" -> SignUpVerification.Otp
        else -> config.signUpVerification
    }
    val effectiveForgotMode = when (activePreset?.flow?.forgotPasswordMode) {
        "reset_link" -> ForgotPasswordMode.ResetLink
        "otp_reset" -> ForgotPasswordMode.OtpThenReset
        else -> config.forgotPasswordMode
    }

    val effectiveSignUpPasswordRules = remember(signUpPasswordRules, activeRemote?.minPasswordLength) {
        val remoteMin = activeRemote?.minPasswordLength
        if (remoteMin == null) {
            signUpPasswordRules
        } else {
            val withoutMin = signUpPasswordRules.filterNot { it is ValidationRule.MinLength }
            listOf(ValidationRule.MinLength(remoteMin, "Password must be at least $remoteMin characters")) + withoutMin
        }
    }

    var backStack by remember { mutableStateOf<List<AuthStep>>(listOf(AuthStep.Login)) }
    var requestState by remember { mutableStateOf(AuthRequestState()) }

    var dynamicIdentifier by remember { mutableStateOf("") }
    var dynamicPassword by remember { mutableStateOf("") }
    var dynamicConfirmPassword by remember { mutableStateOf("") }
    var dynamicFullName by remember { mutableStateOf("") }
    var dynamicPhone by remember { mutableStateOf("") }
    var dynamicCustomFields by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var customFieldErrors by remember { mutableStateOf<Map<String, String>>(emptyMap()) }
    var dynamicOtp by remember { mutableStateOf("") }
    var dynamicTerms by remember { mutableStateOf(true) }
    var dynamicStatusMessage by remember { mutableStateOf<String?>(null) }
    var lastOtpResendMs by remember { mutableStateOf(0L) }

    val currentStep = backStack.last()

    fun clearSensitiveFields() {
        dynamicPassword = ""
        dynamicConfirmPassword = ""
        dynamicOtp = ""
        dynamicStatusMessage = null
    }

    fun pushStep(step: AuthStep) {
        requestState = AuthRequestState()
        clearSensitiveFields()
        backStack = backStack + step
    }

    fun popStep() {
        if (backStack.size > 1) {
            requestState = AuthRequestState()
            clearSensitiveFields()
            backStack = backStack.dropLast(1)
        }
    }

    fun resetToLogin(statusMsg: String? = null) {
        requestState = AuthRequestState()
        clearSensitiveFields()
        dynamicStatusMessage = statusMsg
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
            theme = base.theme ?: resolvedTheme,
            branding = if (config.loginConfig == null) resolvedBranding else base.branding,
            channel = if (config.loginConfig == null) config.identifierChannel else base.channel,
            countryCodes = if (config.loginConfig == null) config.countryCodes else base.countryCodes,
            defaultCountryCode = if (config.loginConfig == null) config.defaultCountryCode else base.defaultCountryCode,
            social = if (config.loginConfig == null) {
                config.social.copy(visible = config.social.visible || (activePreset?.showSocialButtons == true))
            } else {
                base.social
            },
            identifierField = if (config.loginConfig == null && activePreset != null && activePreset.identifierLabel.isNotBlank()) {
                base.identifierField.copy(label = base.identifierField.label ?: activePreset.identifierLabel)
            } else {
                base.identifierField
            },
            loginButton = if (config.loginConfig == null && activePreset != null && activePreset.loginButtonText.isNotBlank()) {
                base.loginButton.copy(text = base.loginButton.text ?: activePreset.loginButtonText)
            } else {
                base.loginButton
            },
            signUpAction = base.signUpAction.copy(visible = allowSignUp),
            forgotPasswordAction = base.forgotPasswordAction.copy(visible = allowForgotPassword)
        )
    }

    val resolvedSignUpConfig = (config.signUpConfig ?: SignUpConfig()).let { base ->
        base.copy(
            theme = base.theme ?: resolvedTheme,
            branding = if (config.signUpConfig == null) resolvedBranding.copy(title = null, subtitle = null) else base.branding,
            channel = if (config.signUpConfig == null) config.identifierChannel else base.channel,
            countryCodes = if (config.signUpConfig == null) config.countryCodes else base.countryCodes,
            defaultCountryCode = if (config.signUpConfig == null) config.defaultCountryCode else base.defaultCountryCode,
            social = if (config.signUpConfig == null) {
                config.social.copy(visible = config.social.visible || (activePreset?.showSocialButtons == true))
            } else {
                base.social
            },
            terms = if (config.signUpConfig == null) {
                config.terms.copy(visible = config.terms.visible && (activePreset?.showTerms ?: true))
            } else {
                base.terms
            },
            passwordStrength = if (config.signUpConfig == null) {
                config.passwordStrength.copy(visible = config.passwordStrength.visible && (activePreset?.showPasswordStrength ?: true))
            } else {
                base.passwordStrength
            },
            submitButton = if (config.signUpConfig == null && activePreset != null && activePreset.signUpButtonText.isNotBlank()) {
                base.submitButton.copy(text = base.submitButton.text ?: activePreset.signUpButtonText)
            } else {
                base.submitButton
            }
        )
    }

    val resolvedForgotConfig = (config.forgotPasswordConfig ?: ForgotPasswordConfig()).let { base ->
        base.copy(
            theme = base.theme ?: resolvedTheme,
            branding = if (config.forgotPasswordConfig == null) resolvedBranding.copy(title = null, subtitle = null) else base.branding,
            channel = if (config.forgotPasswordConfig == null) config.identifierChannel else base.channel,
            mode = if (config.forgotPasswordConfig == null) config.forgotPasswordMode else base.mode,
            countryCodes = if (config.forgotPasswordConfig == null) config.countryCodes else base.countryCodes,
            defaultCountryCode = if (config.forgotPasswordConfig == null) config.defaultCountryCode else base.defaultCountryCode
        )
    }

    val resolvedOtpConfig = config.otpConfig.copy(
        theme = config.otpConfig.theme ?: resolvedTheme,
        branding = config.otpConfig.branding.copy(
            logoContent = config.otpConfig.branding.logoContent ?: resolvedBranding.logoContent,
            logoResId = config.otpConfig.branding.logoResId ?: resolvedBranding.logoResId
        )
    )

    val resolvedResetConfig = (config.resetPasswordConfig ?: ResetPasswordConfig()).let { base ->
        base.copy(
            theme = base.theme ?: resolvedTheme,
            branding = if (config.resetPasswordConfig == null) resolvedBranding.copy(title = null, subtitle = null) else base.branding,
            passwordStrength = if (config.resetPasswordConfig == null) config.passwordStrength else base.passwordStrength
        )
    }

    val resolvedLinkSentConfig = (config.linkSentConfig ?: LinkSentConfig()).let { base ->
        base.copy(
            theme = base.theme ?: resolvedTheme
        )
    }

    Crossfade(targetState = currentStep, label = "authkit_flow_step") { step ->
        val stepKey = when (step) {
            AuthStep.Login -> "login"
            AuthStep.SignUp -> "signup"
            is AuthStep.OtpVerification -> if (step.purpose == OtpPurpose.TwoFactor) "two_factor" else "otp"
            is AuthStep.ForgotPassword -> "forgot"
            is AuthStep.ResetPassword -> "reset"
            else -> ""
        }
        val rawDynamicScreen = (activePreset?.screens?.get(stepKey)
            ?: if (stepKey == "two_factor") activePreset?.screens?.get("otp") else null
            )?.takeIf {
            it.enabled && it.widgets.isNotEmpty()
        }
        val activePalette = activePreset?.resolvedPalette(resolvedIsDark)
        val dynamicScreen = if (rawDynamicScreen != null && activePalette != null) {
            rawDynamicScreen.withThemePalette(activePalette)
        } else {
            rawDynamicScreen
        }

        if (dynamicScreen != null) {
            DynamicCanvasScreen(
                screenKey = stepKey,
                screen = dynamicScreen,
                customBackgrounds = activePreset?.customBackgrounds ?: emptyList(),
                customAssets = activePreset?.customAssets ?: emptyList(),
                primaryColorHex = activePreset?.primaryColor ?: "#0f172a",
                baseUrl = AuthKit.baseUrl,
                identifier = if (step is AuthStep.OtpVerification) step.targetIdentifier else dynamicIdentifier,
                onIdentifierChange = {
                    dynamicIdentifier = it
                    if (requestState.errorMessage != null || requestState.identifierError != null) {
                        requestState = AuthRequestState()
                    }
                },
                password = dynamicPassword,
                onPasswordChange = {
                    dynamicPassword = it
                    if (requestState.errorMessage != null || requestState.passwordError != null) {
                        requestState = AuthRequestState()
                    }
                },
                confirmPassword = dynamicConfirmPassword,
                onConfirmPasswordChange = {
                    dynamicConfirmPassword = it
                    if (requestState.errorMessage != null || requestState.passwordError != null) {
                        requestState = AuthRequestState()
                    }
                },
                fullName = dynamicFullName,
                onFullNameChange = {
                    dynamicFullName = it
                    if (customFieldErrors.isNotEmpty() || requestState.errorMessage != null) {
                        customFieldErrors = emptyMap()
                        requestState = AuthRequestState()
                    }
                },
                phoneValue = dynamicPhone,
                onPhoneChange = {
                    dynamicPhone = it
                    if (customFieldErrors.isNotEmpty() || requestState.errorMessage != null) {
                        customFieldErrors = emptyMap()
                        requestState = AuthRequestState()
                    }
                },
                customFields = dynamicCustomFields,
                onCustomFieldChange = { key, value ->
                    dynamicCustomFields = dynamicCustomFields + (key to value)
                    if (customFieldErrors.containsKey(key) || requestState.errorMessage != null) {
                        customFieldErrors = customFieldErrors - key
                        requestState = AuthRequestState()
                    }
                },
                otp = dynamicOtp,
                onOtpChange = {
                    dynamicOtp = it
                    if (requestState.errorMessage != null) requestState = AuthRequestState()
                },
                termsAccepted = dynamicTerms,
                onTermsChange = { dynamicTerms = it },
                isLoading = requestState.isLoading,
                errorMessage = requestState.errorMessage,
                statusMessage = dynamicStatusMessage,
                identifierError = requestState.identifierError,
                passwordError = requestState.passwordError,
                customFieldErrors = customFieldErrors,
                allowSignUp = allowSignUp,
                allowForgotPassword = allowForgotPassword,
                onPrimaryClick = {
                    if (requestState.isLoading) return@DynamicCanvasScreen
                    val minPwdLen = activeRemote?.minPasswordLength ?: 6
                    fun flattenWidgets(list: List<com.authkit.sdk.api.model.RemoteCanvasWidget>): List<com.authkit.sdk.api.model.RemoteCanvasWidget> =
                        list.flatMap { listOf(it) + flattenWidgets(it.children) }
                    val flatWidgets = flattenWidgets(dynamicScreen.widgets)
                    val hasConfirmPassword =
                        flatWidgets.any { it.fieldRole == "confirm_password" } ||
                        flatWidgets.count { it.type == "password_input" && it.fieldRole.isBlank() } >= 2
                    val hasPhoneOnly =
                        flatWidgets.any { it.fieldRole == "phone" || (it.fieldRole.isBlank() && it.type == "phone_input") } &&
                        flatWidgets.none { it.fieldRole == "identifier" || (it.fieldRole.isBlank() && it.type == "identifier_input") }

                    when (step) {
                        AuthStep.Login -> {
                            val id = dynamicIdentifier.trim()
                            if (id.isEmpty()) {
                                requestState = AuthRequestState(
                                    identifierError = "Please enter your email or phone",
                                    errorMessage = "Please enter your email or phone."
                                )
                                return@DynamicCanvasScreen
                            }
                            if (dynamicPassword.isEmpty()) {
                                requestState = AuthRequestState(
                                    passwordError = "Please enter your password",
                                    errorMessage = "Please enter your password."
                                )
                                return@DynamicCanvasScreen
                            }
                        }
                        AuthStep.SignUp -> {
                            val selectedChannel = if (config.identifierChannel == IdentifierChannel.Phone || hasPhoneOnly) {
                                SelectedChannel.Phone
                            } else {
                                SelectedChannel.Email
                            }
                            val resolvedId = if (selectedChannel == SelectedChannel.Phone && dynamicPhone.isNotBlank()) {
                                dynamicPhone.trim()
                            } else {
                                dynamicIdentifier.trim().ifBlank { dynamicPhone.trim() }
                            }
                            if (resolvedId.isEmpty()) {
                                requestState = AuthRequestState(
                                    identifierError = "Please enter your email or phone",
                                    errorMessage = "Please enter your email or phone."
                                )
                                return@DynamicCanvasScreen
                            }
                            if (dynamicPassword.length < minPwdLen) {
                                requestState = AuthRequestState(
                                    passwordError = "Password must be at least $minPwdLen characters",
                                    errorMessage = "Password must be at least $minPwdLen characters."
                                )
                                return@DynamicCanvasScreen
                            }
                            if (hasConfirmPassword && dynamicConfirmPassword != dynamicPassword) {
                                requestState = AuthRequestState(
                                    passwordError = "Passwords do not match",
                                    errorMessage = "Passwords do not match."
                                )
                                return@DynamicCanvasScreen
                            }
                            val requiredErrors = mutableMapOf<String, String>()
                            flatWidgets.forEach { w ->
                                val isInput = w.type in listOf(
                                    "identifier_input",
                                    "password_input",
                                    "full_name_input",
                                    "phone_input",
                                    "custom_input"
                                )
                                if (!isInput) return@forEach
                                val role = w.fieldRole.ifBlank {
                                    when (w.type) {
                                        "identifier_input" -> "identifier"
                                        "password_input" -> "password"
                                        "full_name_input" -> "full_name"
                                        "phone_input" -> "phone"
                                        else -> "custom"
                                    }
                                }
                                val cKey = w.fieldKey.ifBlank {
                                    w.text.lowercase().replace(Regex("[^a-z0-9_]"), "_").trim('_').ifBlank { w.id }
                                }
                                val fieldVal = when (role) {
                                    "identifier" -> dynamicIdentifier.ifBlank { dynamicPhone }
                                    "password" -> dynamicPassword
                                    "confirm_password" -> dynamicConfirmPassword
                                    "full_name" -> dynamicFullName
                                    "phone" -> dynamicPhone
                                    else -> dynamicCustomFields[cKey].orEmpty()
                                }
                                val label = w.text.ifBlank { w.placeholder.ifBlank { "This field" } }
                                if (w.required && fieldVal.isBlank()) {
                                    val msg = w.requiredErrorMessage.ifBlank { "$label is required." }
                                    requiredErrors[w.id] = msg
                                    if (role == "custom") requiredErrors[cKey] = msg
                                } else if (fieldVal.isNotBlank()) {
                                    val regexErr = validateDynamicField(fieldVal, w, dynamicPassword)
                                    if (!regexErr.isNullOrBlank()) {
                                        requiredErrors[w.id] = regexErr
                                        if (role == "custom") requiredErrors[cKey] = regexErr
                                    }
                                }
                            }
                            if (requiredErrors.isNotEmpty()) {
                                customFieldErrors = requiredErrors
                                requestState = AuthRequestState(errorMessage = requiredErrors.values.first())
                                return@DynamicCanvasScreen
                            }
                            val hasTerms = flatWidgets.any { it.type == "terms_checkbox" }
                            if (hasTerms && !dynamicTerms) {
                                requestState = AuthRequestState(errorMessage = "Please accept Terms & Privacy to continue.")
                                return@DynamicCanvasScreen
                            }
                        }
                        is AuthStep.OtpVerification -> {
                            val code = dynamicOtp.trim()
                            if (code.length < 4) {
                                requestState = AuthRequestState(
                                    otpError = "Enter the verification code",
                                    errorMessage = "Please enter the verification code."
                                )
                                return@DynamicCanvasScreen
                            }
                        }
                        is AuthStep.ForgotPassword -> {
                            if (dynamicIdentifier.trim().isEmpty()) {
                                requestState = AuthRequestState(
                                    identifierError = "Please enter your email or phone",
                                    errorMessage = "Please enter your email or phone."
                                )
                                return@DynamicCanvasScreen
                            }
                        }
                        is AuthStep.ResetPassword -> {
                            if (dynamicPassword.length < minPwdLen) {
                                requestState = AuthRequestState(
                                    passwordError = "Password must be at least $minPwdLen characters",
                                    errorMessage = "Password must be at least $minPwdLen characters."
                                )
                                return@DynamicCanvasScreen
                            }
                            if (hasConfirmPassword && dynamicConfirmPassword != dynamicPassword) {
                                requestState = AuthRequestState(
                                    passwordError = "Passwords do not match",
                                    errorMessage = "Passwords do not match."
                                )
                                return@DynamicCanvasScreen
                            }
                        }
                        else -> {}
                    }

                    scope.launch {
                        requestState = AuthRequestState(isLoading = true)
                        when (step) {
                            AuthStep.Login -> {
                                val creds = LoginCredentials(
                                    identifier = dynamicIdentifier.trim(),
                                    password = dynamicPassword
                                )
                                when (val res = callbacks.onLogin(creds)) {
                                    is AuthResult.Success -> {
                                        requestState = AuthRequestState()
                                        onAuthSuccess(AuthSuccessResult(creds.identifier, AuthSuccessType.Login))
                                    }
                                    is AuthResult.Error -> {
                                        if (res.requiresTwoFactor) {
                                            requestState = AuthRequestState()
                                            dynamicOtp = ""
                                            pushStep(AuthStep.OtpVerification(creds.identifier, OtpPurpose.TwoFactor))
                                        } else if (res.requiresVerification && redirectUnverifiedToOtp) {
                                            requestState = AuthRequestState()
                                            dynamicOtp = ""
                                            pushStep(AuthStep.OtpVerification(creds.identifier, OtpPurpose.SignUp))
                                        } else {
                                            applyError(res)
                                        }
                                    }
                                }
                            }
                            AuthStep.SignUp -> {
                                val hasTerms = flatWidgets.any { it.type == "terms_checkbox" }
                                if (hasTerms && !dynamicTerms) {
                                    requestState = AuthRequestState(errorMessage = "Please accept Terms & Privacy to continue.")
                                    return@launch
                                }
                                val selectedChannel = if (config.identifierChannel == IdentifierChannel.Phone || hasPhoneOnly) {
                                    SelectedChannel.Phone
                                } else {
                                    SelectedChannel.Email
                                }
                                val resolvedIdentifier = if (selectedChannel == SelectedChannel.Phone && dynamicPhone.isNotBlank()) {
                                    dynamicPhone.trim()
                                } else {
                                    dynamicIdentifier.trim().ifBlank { dynamicPhone.trim() }
                                }
                                val data = SignUpData(
                                    fullName = dynamicFullName.trim().ifBlank { null },
                                    identifier = resolvedIdentifier,
                                    password = dynamicPassword,
                                    channel = selectedChannel,
                                    acceptedTerms = dynamicTerms,
                                    customFields = dynamicCustomFields.filterValues { it.isNotBlank() }
                                )
                                when (val res = callbacks.onSignUp(data)) {
                                    is AuthResult.Success -> {
                                        requestState = AuthRequestState()
                                        dynamicOtp = ""
                                        when (effectiveSignUpVerification) {
                                            SignUpVerification.None -> {
                                                if (AuthKit.isInitialized && AuthKit.session.value == null) {
                                                    if (activePreset?.screens?.get("otp")?.enabled != false) {
                                                        pushStep(AuthStep.OtpVerification(data.identifier, OtpPurpose.SignUp))
                                                    } else {
                                                        requestState = AuthRequestState(); dynamicStatusMessage = "Account created. Please sign in."
                                                        backStack = listOf(AuthStep.Login)
                                                    }
                                                } else {
                                                    onAuthSuccess(AuthSuccessResult(data.identifier, AuthSuccessType.SignUp))
                                                }
                                            }
                                            SignUpVerification.Otp -> pushStep(
                                                AuthStep.OtpVerification(data.identifier, OtpPurpose.SignUp)
                                            )
                                            SignUpVerification.Link -> pushStep(
                                                AuthStep.LinkSent(data.identifier, OtpPurpose.SignUp)
                                            )
                                        }
                                    }
                                    is AuthResult.Error -> applyError(res)
                                }
                            }
                            is AuthStep.OtpVerification -> {
                                when (val res = callbacks.onVerifyOtp(step.targetIdentifier, dynamicOtp.trim(), step.purpose)) {
                                    is AuthResult.Success -> {
                                        requestState = AuthRequestState()
                                        when (step.purpose) {
                                            OtpPurpose.ForgotPassword -> pushStep(AuthStep.ResetPassword(step.targetIdentifier))
                                            OtpPurpose.TwoFactor -> onAuthSuccess(AuthSuccessResult(step.targetIdentifier, AuthSuccessType.Login))
                                            OtpPurpose.SignUp -> onAuthSuccess(AuthSuccessResult(step.targetIdentifier, AuthSuccessType.SignUp))
                                        }
                                    }
                                    is AuthResult.Error -> applyError(res)
                                }
                            }
                            is AuthStep.ForgotPassword -> {
                                val target = dynamicIdentifier.trim()
                                val selectedChannel = if (config.identifierChannel == IdentifierChannel.Phone) {
                                    SelectedChannel.Phone
                                } else {
                                    SelectedChannel.Email
                                }
                                when (val res = callbacks.onRequestForgotPassword(target, selectedChannel)) {
                                    is AuthResult.Success -> {
                                        requestState = AuthRequestState()
                                        dynamicOtp = ""
                                        when (effectiveForgotMode) {
                                            ForgotPasswordMode.OtpThenReset -> pushStep(
                                                AuthStep.OtpVerification(target, OtpPurpose.ForgotPassword)
                                            )
                                            ForgotPasswordMode.ResetLink -> pushStep(
                                                AuthStep.LinkSent(target, OtpPurpose.ForgotPassword)
                                            )
                                        }
                                    }
                                    is AuthResult.Error -> applyError(res)
                                }
                            }
                            is AuthStep.ResetPassword -> {
                                when (val res = callbacks.onResetPassword(step.targetIdentifier, dynamicPassword)) {
                                    is AuthResult.Success -> {
                                        requestState = AuthRequestState()
                                        val autoSignIn = activePreset?.flow?.postResetAction == "auto_login" && AuthKit.isLoggedIn
                                        if (autoSignIn) {
                                            onAuthSuccess(AuthSuccessResult(step.targetIdentifier, AuthSuccessType.Login))
                                        } else {
                                            resetToLogin("Password updated. Please sign in.")
                                        }
                                    }
                                    is AuthResult.Error -> applyError(res)
                                }
                            }
                            else -> requestState = AuthRequestState()
                        }
                    }
                },
                onNavigateSignUp = { if (allowSignUp) pushStep(AuthStep.SignUp) },
                onNavigateLogin = { resetToLogin() },
                onForgotClick = { if (allowForgotPassword) pushStep(AuthStep.ForgotPassword()) },
                onResendClick = {
                    if (step is AuthStep.OtpVerification && !requestState.isLoading) {
                        val cooldownSec = activePreset?.flow?.otpResendCooldownSec ?: 30
                        val now = System.currentTimeMillis()
                        val remainingSec = ((lastOtpResendMs + cooldownSec * 1000L - now + 999L) / 1000L).toInt()
                        if (cooldownSec > 0 && lastOtpResendMs > 0L && remainingSec > 0) {
                            requestState = AuthRequestState(
                                errorMessage = "Please wait ${remainingSec}s before requesting another code."
                            )
                            return@DynamicCanvasScreen
                        }
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val res = callbacks.onResendOtp(step.targetIdentifier, step.purpose)) {
                                is AuthResult.Success -> {
                                    lastOtpResendMs = System.currentTimeMillis()
                                    requestState = AuthRequestState()
                                    dynamicStatusMessage = "Verification code resent."
                                }
                                is AuthResult.Error -> applyError(res)
                            }
                        }
                    }
                },
                onBackClick = if (backStack.size > 1) { { popStep() } } else null
            )
            return@Crossfade
        }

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
                                is AuthResult.Error -> {
                                    if (result.requiresTwoFactor) {
                                        requestState = AuthRequestState()
                                        pushStep(
                                            AuthStep.OtpVerification(
                                                targetIdentifier = credentials.identifier,
                                                purpose = OtpPurpose.TwoFactor
                                            )
                                        )
                                    } else if (result.requiresVerification && redirectUnverifiedToOtp) {
                                        requestState = AuthRequestState()
                                        if (effectiveSignUpVerification == SignUpVerification.Link) {
                                            pushStep(
                                                AuthStep.LinkSent(
                                                    targetIdentifier = credentials.identifier,
                                                    purpose = OtpPurpose.SignUp
                                                )
                                            )
                                        } else {
                                            pushStep(
                                                AuthStep.OtpVerification(
                                                    targetIdentifier = credentials.identifier,
                                                    purpose = OtpPurpose.SignUp
                                                )
                                            )
                                        }
                                    } else {
                                        applyError(result)
                                    }
                                }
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
                    passwordRules = effectiveSignUpPasswordRules,
                    onSignUp = { signUpData ->
                        if (requestState.isLoading) return@SignUpScreenContent
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val result = callbacks.onSignUp(signUpData)) {
                                is AuthResult.Success -> {
                                    requestState = AuthRequestState()
                                    when (effectiveSignUpVerification) {
                                        SignUpVerification.None -> {
                                            if (AuthKit.isInitialized && AuthKit.session.value == null) {
                                                if (activePreset?.screens?.get("otp")?.enabled != false) {
                                                    pushStep(AuthStep.OtpVerification(signUpData.identifier, OtpPurpose.SignUp))
                                                } else {
                                                    requestState = AuthRequestState(); dynamicStatusMessage = "Account created. Please sign in."
                                                    backStack = listOf(AuthStep.Login)
                                                }
                                            } else {
                                                onAuthSuccess(AuthSuccessResult(signUpData.identifier, AuthSuccessType.SignUp))
                                            }
                                        }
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
                                    when (effectiveForgotMode) {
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
                                        OtpPurpose.TwoFactor -> onAuthSuccess(
                                            AuthSuccessResult(step.targetIdentifier, AuthSuccessType.Login)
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
                    passwordRules = effectiveSignUpPasswordRules,
                    onResetPassword = { newPassword ->
                        if (requestState.isLoading) return@ResetPasswordScreenContent
                        scope.launch {
                            requestState = AuthRequestState(isLoading = true)
                            when (val result = callbacks.onResetPassword(step.targetIdentifier, newPassword)) {
                                is AuthResult.Success -> {
                                    val autoSignIn = activePreset?.flow?.postResetAction == "auto_login" && AuthKit.isLoggedIn
                                    if (autoSignIn) {
                                        onAuthSuccess(AuthSuccessResult(step.targetIdentifier, AuthSuccessType.Login))
                                    } else {
                                        resetToLogin()
                                    }
                                }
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

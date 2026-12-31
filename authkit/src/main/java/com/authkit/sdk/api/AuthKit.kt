package com.authkit.sdk.api

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.authkit.sdk.api.model.ActiveSessionInfo
import com.authkit.sdk.api.model.TotpSetupInfo
import com.authkit.sdk.internal.utils.BiometricHelper
import com.authkit.sdk.api.model.AuthFlowCallbacks
import com.authkit.sdk.api.model.AuthKitConfig
import com.authkit.sdk.api.model.AuthRequestState
import com.authkit.sdk.api.model.AuthResult
import com.authkit.sdk.api.model.AuthSession
import com.authkit.sdk.api.model.AuthSuccessResult
import com.authkit.sdk.api.model.AuthThemeMode
import com.authkit.sdk.api.model.LoginCredentials
import com.authkit.sdk.api.model.LoginRequestState
import com.authkit.sdk.api.model.RemoteAuthConfig
import com.authkit.sdk.api.model.RemoteConfigMapper
import com.authkit.sdk.api.model.SelectedChannel
import com.authkit.sdk.api.model.SignUpData
import com.authkit.sdk.api.model.SocialProvider
import com.authkit.sdk.api.provider.AuthProvider
import com.authkit.sdk.config.AuthFlowConfig
import com.authkit.sdk.config.ForgotPasswordConfig
import com.authkit.sdk.config.LinkSentConfig
import com.authkit.sdk.config.LoginConfig
import com.authkit.sdk.config.OtpConfig
import com.authkit.sdk.config.ResetPasswordConfig
import com.authkit.sdk.config.SignUpConfig
import com.authkit.sdk.domain.validation.LoginValidationConfig
import com.authkit.sdk.domain.validation.ValidationRule
import com.authkit.sdk.internal.network.RestAuthProvider
import com.authkit.sdk.internal.session.SessionManager
import com.authkit.sdk.internal.storage.InMemorySessionStorage
import com.authkit.sdk.internal.storage.KeystoreSessionStorage
import com.authkit.sdk.presentation.flow.AuthFlowContent
import com.authkit.sdk.presentation.forgot.ForgotPasswordScreenContent
import com.authkit.sdk.presentation.link.LinkSentScreenContent
import com.authkit.sdk.presentation.login.LoginScreenContent
import com.authkit.sdk.presentation.otp.OtpVerificationScreenContent
import com.authkit.sdk.presentation.reset.ResetPasswordScreenContent
import com.authkit.sdk.presentation.signup.SignUpScreenContent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject

/**
 * Public entry point for the AuthKit SDK.
 *
 * AuthKit supports two integration modes:
 * 1. **Managed SDK Mode:** Call [initialize] once in `Application.onCreate()`, then use [AuthGate],
 *    [AuthFlow], [session], [getValidAccessToken], and [logout].
 * 2. **UI-Only / Custom Mode:** Use [AuthFlow] with custom [AuthFlowCallbacks] or individual
 *    screens ([LoginScreen], [SignUpScreen], etc.) without calling [initialize].
 */
object AuthKit {

    private val sessionManager = SessionManager()
    private val _remoteConfig = MutableStateFlow<RemoteAuthConfig?>(null)
    private val _themeMode = MutableStateFlow<AuthThemeMode?>(null)
    private val _biometricLockEnabled = MutableStateFlow<Boolean?>(null)
    private val _biometricUnlocked = MutableStateFlow(false)
    internal var baseUrl: String = ""
        private set
    private var activeProvider: AuthProvider? = null
    private var appContextRef: Context? = null
    private var initialized = false
    private val sdkScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val defaultStrongPasswordRules: List<ValidationRule> = listOf(
        ValidationRule.Required("Password is required"),
        ValidationRule.MinLength(8, "Password must be at least 8 characters")
    )

    /**
     * Initializes the AuthKit SDK with encrypted session storage and an [AuthProvider].
     *
     * Safe to call in `Application.onCreate()`. Retains only `applicationContext`.
     */
    fun initialize(
        context: Context,
        config: AuthKitConfig = AuthKitConfig()
    ) {
        val appContext = context.applicationContext
        appContextRef = appContext
        baseUrl = config.baseUrl?.trimEnd('/') ?: ""
        val provider = config.provider ?: RestAuthProvider(config)
        val storage = if (config.enableEncryptedStorage) {
            KeystoreSessionStorage(appContext)
        } else {
            InMemorySessionStorage()
        }
        activeProvider = provider
        sessionManager.configure(storage = storage, provider = provider)
        initialized = true

        // Load cached remote config immediately, then refresh in background
        val cachedRaw = appContext
            .getSharedPreferences("authkit_remote_cfg", Context.MODE_PRIVATE)
            .getString("config_json", null)
        if (!cachedRaw.isNullOrBlank()) {
            runCatching { RemoteConfigMapper.parse(JSONObject(cachedRaw)) }
                .onSuccess { _remoteConfig.value = it }
        }
        sdkScope.launch {
            refreshRemoteConfig()
        }
    }

    /** Live [StateFlow] of the remote policy & active UI preset fetched from AuthKit Cloud. */
    val remoteConfig: StateFlow<RemoteAuthConfig?>
        get() = _remoteConfig.asStateFlow()

    /** Runtime override for Light / Dark theme mode. */
    val themeMode: StateFlow<AuthThemeMode?>
        get() = _themeMode.asStateFlow()

    /**
     * Updates the active theme mode at runtime (e.g. when the mobile app user switches Light/Dark mode).
     * Pass `null` to fall back to the default theme configured in the AuthKit Web UI Studio.
     */
    fun setThemeMode(mode: AuthThemeMode?) {
        _themeMode.value = mode
    }

    /** Runtime override for Biometric App Lock. */
    val biometricLockEnabled: StateFlow<Boolean?>
        get() = _biometricLockEnabled.asStateFlow()

    fun setBiometricLockEnabled(enabled: Boolean?) {
        _biometricLockEnabled.value = enabled
        if (enabled == false) {
            _biometricUnlocked.value = true
        }
    }

    /**
     * Wraps authenticated app content with a Biometric / Device Credential gate when enabled.
     */
    @Composable
    fun BiometricGate(
        title: String = "Unlock",
        subtitle: String = "Verify your identity to continue",
        content: @Composable () -> Unit
    ) {
        val context = LocalContext.current
        val remoteCfg by remoteConfig.collectAsState()
        val bioOverride by biometricLockEnabled.collectAsState()
        val unlocked by _biometricUnlocked.collectAsState()
        val required = bioOverride ?: (remoteCfg?.uiPreset?.flow?.requireBiometricLock == true)
        var errorMsg by remember { mutableStateOf<String?>(null) }

        if (!required || unlocked || !BiometricHelper.canUseBiometrics(context)) {
            content()
            return
        }

        val triggerPrompt = {
            errorMsg = null
            BiometricHelper.authenticate(
                context = context,
                title = title,
                subtitle = subtitle,
                onSuccess = { _biometricUnlocked.value = true },
                onError = { msg -> errorMsg = msg }
            )
        }

        LaunchedEffect(Unit) {
            triggerPrompt()
        }

        Surface(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.Fingerprint,
                    contentDescription = null,
                    modifier = Modifier.size(56.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMsg ?: subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (errorMsg != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Button(
                    onClick = triggerPrompt,
                    modifier = Modifier.fillMaxWidth(0.7f)
                ) {
                    Text("Unlock")
                }
                Spacer(modifier = Modifier.height(8.dp))
                TextButton(onClick = { sdkScope.launch { logout() } }) {
                    Text("Sign Out")
                }
            }
        }
    }

    suspend fun getActiveSessions(): List<ActiveSessionInfo> {
        val rest = activeProvider as? RestAuthProvider ?: return emptyList()
        val token = getValidAccessToken() ?: return emptyList()
        return rest.getActiveSessions(token)
    }

    suspend fun revokeSession(sessionId: String): Boolean {
        val rest = activeProvider as? RestAuthProvider ?: return false
        val token = getValidAccessToken() ?: return false
        return rest.revokeSession(token, sessionId)
    }

    suspend fun signOutAllDevices(): Boolean {
        val rest = activeProvider as? RestAuthProvider ?: return false
        val token = getValidAccessToken() ?: return false
        val ok = rest.signOutAllDevices(token)
        if (ok) logout()
        return ok
    }

    suspend fun setupTotp(): AuthResult<TotpSetupInfo> {
        val rest = activeProvider as? RestAuthProvider
            ?: return AuthResult.Error("AuthKit is not configured with RestAuthProvider")
        val token = getValidAccessToken() ?: return AuthResult.Error("Not authenticated")
        return rest.setupTotp(token)
    }

    suspend fun verifyTotpSetup(code: String): AuthResult<Boolean> {
        val rest = activeProvider as? RestAuthProvider
            ?: return AuthResult.Error("AuthKit is not configured with RestAuthProvider")
        val token = getValidAccessToken() ?: return AuthResult.Error("Not authenticated")
        return rest.verifyTotpSetup(token, code)
    }

    suspend fun disableTotp(): AuthResult<Boolean> {
        val rest = activeProvider as? RestAuthProvider
            ?: return AuthResult.Error("AuthKit is not configured with RestAuthProvider")
        val token = getValidAccessToken() ?: return AuthResult.Error("Not authenticated")
        return rest.disableTotp(token)
    }

    /**
     * Fetches the latest remote policy and active UI preset from `GET /auth/config`.
     */
    suspend fun refreshRemoteConfig(): RemoteAuthConfig? {
        val rest = activeProvider as? RestAuthProvider ?: return null
        val json = rest.fetchRemoteConfigRaw() ?: return null
        val parsed = runCatching { RemoteConfigMapper.parse(json) }.getOrNull() ?: return null
        _remoteConfig.value = parsed
        appContextRef?.getSharedPreferences("authkit_remote_cfg", Context.MODE_PRIVATE)
            ?.edit()
            ?.putString("config_json", json.toString())
            ?.apply()
        return parsed
    }

    /** Whether [initialize] has been called. */
    val isInitialized: Boolean
        get() = initialized

    /** Live [StateFlow] of the current authenticated [AuthSession], or `null` when signed out. */
    val session: StateFlow<AuthSession?>
        get() = sessionManager.session

    /** Convenience flag indicating whether a session is currently active. */
    val isLoggedIn: Boolean
        get() = sessionManager.session.value != null

    /**
     * Returns a valid access token, automatically refreshing it via the configured [AuthProvider]
     * if expired (or if [forceRefresh] is `true`). Returns `null` if unauthenticated or refresh fails.
     */
    suspend fun getValidAccessToken(forceRefresh: Boolean = false): String? {
        return sessionManager.getValidAccessToken(forceRefresh = forceRefresh)
    }

    /**
     * Signs out the current user, notifies the [AuthProvider], and clears stored tokens.
     */
    suspend fun logout() {
        sessionManager.logout()
    }

    /**
     * Top-level reactive gate composable that automatically switches between unauthenticated
     * ([AuthFlow] by default) and [authenticated] content based on [session].
     */
    @Composable
    fun AuthGate(
        modifier: Modifier = Modifier,
        flowConfig: AuthFlowConfig = AuthFlowConfig(),
        callbacks: AuthFlowCallbacks? = null,
        loginValidation: LoginValidationConfig = LoginValidationConfig(),
        signUpPasswordRules: List<ValidationRule> = defaultStrongPasswordRules,
        onAuthSuccess: (AuthSuccessResult) -> Unit = {},
        unauthenticated: (@Composable () -> Unit)? = null,
        authenticated: @Composable (AuthSession) -> Unit
    ) {
        val currentSession by session.collectAsState()
        val activeSession = currentSession
        if (activeSession == null) {
            if (unauthenticated != null) {
                unauthenticated()
            } else {
                AuthFlow(
                    modifier = modifier,
                    config = flowConfig,
                    callbacks = callbacks,
                    loginValidation = loginValidation,
                    signUpPasswordRules = signUpPasswordRules,
                    onAuthSuccess = onAuthSuccess
                )
            }
        } else {
            authenticated(activeSession)
        }
    }

    /**
     * Renders a complete, predefined authentication flow (Login, Sign Up, Forgot Password,
     * OTP Verification, Reset Password, and Link Sent confirmation) with built-in back-stack
     * navigation and request state management.
     *
     * When [callbacks] is `null` and [initialize] was called, AuthKit automatically wires
     * the flow to the configured [AuthProvider] and [SessionManager].
     */
    @Composable
    fun AuthFlow(
        modifier: Modifier = Modifier,
        config: AuthFlowConfig = AuthFlowConfig(),
        callbacks: AuthFlowCallbacks? = null,
        loginValidation: LoginValidationConfig = LoginValidationConfig(),
        signUpPasswordRules: List<ValidationRule> = defaultStrongPasswordRules,
        onAuthSuccess: (AuthSuccessResult) -> Unit = {}
    ) {
        val resolvedCallbacks = callbacks ?: buildProviderCallbacks()
        AuthFlowContent(
            modifier = modifier,
            config = config,
            callbacks = resolvedCallbacks,
            onAuthSuccess = onAuthSuccess,
            loginValidation = loginValidation,
            signUpPasswordRules = signUpPasswordRules
        )
    }

    private fun buildProviderCallbacks(): AuthFlowCallbacks {
        val provider = activeProvider ?: return AuthFlowCallbacks()
        return AuthFlowCallbacks(
            onLogin = { credentials ->
                when (val res = provider.login(credentials)) {
                    is AuthResult.Success -> {
                        _biometricUnlocked.value = true
                        sessionManager.updateSession(res.data)
                        AuthResult.Success(Unit)
                    }
                    is AuthResult.Error -> res
                }
            },
            onSignUp = { data ->
                when (val res = provider.signUp(data)) {
                    is AuthResult.Success -> {
                        res.data?.let {
                            _biometricUnlocked.value = true
                            sessionManager.updateSession(it)
                        }
                        AuthResult.Success(Unit)
                    }
                    is AuthResult.Error -> res
                }
            },
            onRequestForgotPassword = { identifier, channel ->
                provider.requestForgotPassword(identifier, channel)
            },
            onVerifyOtp = { identifier, otp, purpose ->
                when (val res = provider.verifyOtp(identifier, otp, purpose)) {
                    is AuthResult.Success -> {
                        res.data?.let {
                            _biometricUnlocked.value = true
                            sessionManager.updateSession(it)
                        }
                        AuthResult.Success(Unit)
                    }
                    is AuthResult.Error -> res
                }
            },
            onResendOtp = { identifier, purpose ->
                provider.resendOtp(identifier, purpose)
            },
            onResetPassword = { identifier, newPassword ->
                provider.resetPassword(identifier, newPassword)
            },
            onResendLink = { identifier, purpose ->
                provider.resendLink(identifier, purpose)
            }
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
